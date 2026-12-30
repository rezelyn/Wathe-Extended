package cat.rezelyn.watheextended.network.config.preset;

import cat.rezelyn.orelib.api.preset.PresetFileAdapter;
import cat.rezelyn.orelib.api.preset.StoredPreset;
import cat.rezelyn.watheextended.WatheExtendedServerConfig;
import com.google.gson.JsonObject;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Set;
import java.util.UUID;

public record PresetAdapter(UUID author, Set<String> roles, Set<String> modifiers) implements PresetFileAdapter {

    private static final DateTimeFormatter LEGACY_DATE = DateTimeFormatter.ofPattern("MM/dd/yyyy-HH:mm:ss");

    @Override
    public void read(JsonObject document) {
        convertDate(document, "createdAt");
        convertDate(document, "updatedAt");
        if (!document.has("config")) return;

        var values = new JsonObject();
        var slots = new JsonObject();
        document.getAsJsonObject("config").asMap().forEach((key, value) -> {
            if (value.isJsonNull()) return;

            String raw = value.getAsString();
            if (key.startsWith(WatheExtendedServerConfig.RTP_PREFIX))
                slots.addProperty(key.substring(WatheExtendedServerConfig.RTP_PREFIX.length()), raw);

            else if (key.equals(WatheExtendedServerConfig.HML_DISABLED_ROLES.key().id()))
                expand(values, WatheExtendedServerConfig.ROLE_ENABLED_PREFIX, roles, raw);

            else if (key.equals(WatheExtendedServerConfig.HML_DISABLED_MODIFIERS.key().id()))
                expand(values, WatheExtendedServerConfig.MODIFIER_ENABLED_PREFIX, modifiers, raw);

            else if (WatheExtendedServerConfig.isMembershipKey(key) && (raw.equals("true") || raw.equals("false")))
                values.addProperty(key, Boolean.parseBoolean(raw));

            else values.addProperty(key, raw);
        });

        if (!slots.isEmpty()) values.add(PresetSlots.KEY.id(), slots);
        document.add("config", values);
    }

    @Override
    public void write(JsonObject document, StoredPreset previous, StoredPreset preset) {
        if (previous == null && document.has("author")) document.getAsJsonObject("author").addProperty("uuid", author.toString());

        var values = new JsonObject();
        var selected = preset.values();
        selected.forEach((key, value) -> {
            if (!key.equals(PresetSlots.KEY.id())) values.addProperty(key, value.getAsString());
        });

        if (previous != null && selected.containsKey(PresetSlots.KEY.id())
                && selected.keySet().stream().noneMatch(key -> key.startsWith(WatheExtendedServerConfig.RTP_PREFIX))) {
            var oldSlots = previous.values().get(PresetSlots.KEY.id());
            if (oldSlots != null) {
                var live = selected.get(PresetSlots.KEY.id()).getAsJsonObject();
                oldSlots.getAsJsonObject().asMap().forEach((id, old) -> values.addProperty(
                        WatheExtendedServerConfig.RTP_PREFIX + id, (live.has(id) ? live.get(id) : old).getAsString()));
            }
        }

        document.add("config", values);
    }

    private static void expand(JsonObject values, String prefix, Set<String> known, String csv) {
        for (String id : known) values.addProperty(prefix + id, true);
        for (String id : csv.split(",")) {
            if (!id.isEmpty()) values.addProperty(prefix + id, false);
        }
    }

    private static void convertDate(JsonObject document, String name) {
        if (!document.has(name) || document.get(name).isJsonNull()) return;
        try {
            Instant date = LocalDateTime.parse(document.get(name).getAsString(), LEGACY_DATE).atZone(ZoneId.systemDefault()).toInstant();
            document.addProperty(name, date.toString());
        } catch (DateTimeParseException ignored) {
        }
    }
}
