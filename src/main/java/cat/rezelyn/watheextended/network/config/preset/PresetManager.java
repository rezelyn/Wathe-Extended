package cat.rezelyn.watheextended.network.config.preset;

import cat.rezelyn.orelib.api.preset.FilePresetStorage;
import cat.rezelyn.orelib.api.preset.PresetInfo;
import cat.rezelyn.orelib.api.preset.StoredPreset;
import cat.rezelyn.watheextended.WatheExtended;
import cat.rezelyn.watheextended.WatheExtendedServerConfig;
import com.google.gson.*;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.function.BiConsumer;
import java.util.function.UnaryOperator;
import java.util.regex.Pattern;

/**
 * Adapts Wathe's existing one-file-per-preset schema to OreLib's live preset store.
 */
public final class PresetManager implements FilePresetStorage {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("MM/dd/yyyy-HH:mm:ss");
    private static final Pattern PRESET_ID = Pattern.compile("[a-z0-9_-]+");
    private static final JsonPrimitive ENABLED = new JsonPrimitive(true);
    private static final JsonPrimitive DISABLED = new JsonPrimitive(false);
    private final Path directory;
    private final String authorName;
    private final UUID authorUuid;
    private final Set<String> roles;
    private final Set<String> modifiers;

    public PresetManager(Path directory, String authorName, UUID authorUuid, Set<String> roles, Set<String> modifiers) {
        this.directory = directory.toAbsolutePath().normalize();
        this.authorName = authorName;
        this.authorUuid = authorUuid;
        this.roles = Set.copyOf(roles);
        this.modifiers = Set.copyOf(modifiers);
    }

    private record FilePreset(JsonObject document, StoredPreset preset) {
    }

    @Override
    public Path path() {
        return directory;
    }

    @Override
    public List<StoredPreset> list() {
        var presets = new ArrayList<StoredPreset>();
        readFiles((document, preset) -> presets.add(preset));
        return List.copyOf(presets);
    }

    @Override
    public void update(UnaryOperator<List<StoredPreset>> operation) {
        var existing = new LinkedHashMap<String, FilePreset>();
        readFiles((document, preset) -> existing.put(preset.id(), new FilePreset(document, preset)));
        var updated = new LinkedHashMap<String, StoredPreset>();
        for (var preset : operation.apply(existing.values().stream().map(FilePreset::preset).toList())) {
            if (updated.putIfAbsent(preset.id(), preset) != null)
                throw new IllegalArgumentException("Duplicate preset ID: " + preset.id());
        }

        var changed = new LinkedHashSet<>(existing.keySet());
        changed.addAll(updated.keySet());
        changed.removeIf(id -> existing.containsKey(id) && existing.get(id).preset().equals(updated.get(id)));
        if (changed.isEmpty()) return;
        if (changed.size() != 1) throw new IllegalArgumentException("Expected a single preset mutation");

        String id = changed.iterator().next();
        try {
            var target = resolvePresetPath(id);
            if (!updated.containsKey(id)) {
                Files.delete(target);
                return;
            }

            if (!existing.containsKey(id) && Files.exists(target)) throw new IOException("Cannot replace unreadable preset: " + id);
            write(target, existing.get(id), updated.get(id));
        } catch (IOException exception) {
            throw new UncheckedIOException(exception);
        }
    }

    private void readFiles(BiConsumer<JsonObject, StoredPreset> accept) {
        if (Files.notExists(directory)) return;
        try (var files = Files.list(directory)) {
            for (Path path : files.filter(path -> path.getFileName().toString().endsWith(".json")).sorted().toList()) {
                try (var reader = Files.newBufferedReader(path)) {
                    JsonObject file = JsonParser.parseReader(reader).getAsJsonObject();
                    if (file.get("schemaVersion").getAsInt() != 1) throw new IllegalArgumentException("Unsupported preset version");

                    String id = file.get("id").getAsString();
                    if (!resolvePresetPath(id).equals(path)) throw new IllegalArgumentException("Preset filename and ID disagree");

                    JsonObject author = file.getAsJsonObject("author");
                    var info = new PresetInfo(author == null ? "Unknown" : text(author, "name"), iso(text(file, "createdAt")), iso(text(file, "updatedAt")));

                    var values = new LinkedHashMap<String, JsonElement>();
                    var config = file.getAsJsonObject("config");
                    var slots = new JsonObject();
                    if (config != null) {
                        config.asMap().forEach((key, value) -> {
                            if (value.isJsonNull()) return;

                            String raw = value.getAsString();
                            if (key.startsWith(WatheExtendedServerConfig.RTP_PREFIX))
                                slots.addProperty(key.substring(WatheExtendedServerConfig.RTP_PREFIX.length()), raw);

                            else if (key.equals(WatheExtendedServerConfig.HML_DISABLED_ROLES.key().id()))
                                expand(values, WatheExtendedServerConfig.ROLE_ENABLED_PREFIX, roles, raw);

                            else if (key.equals(WatheExtendedServerConfig.HML_DISABLED_MODIFIERS.key().id()))
                                expand(values, WatheExtendedServerConfig.MODIFIER_ENABLED_PREFIX, modifiers, raw);

                            else if (WatheExtendedServerConfig.isMembershipKey(key)
                                    && (raw.equals("true")
                                    || raw.equals("false"))) values.put(key, Boolean.parseBoolean(raw) ? ENABLED : DISABLED);

                            else values.put(key, value.isJsonPrimitive() && value.getAsJsonPrimitive().isString() ? value : new JsonPrimitive(raw));
                        });
                    }
                    if (!slots.isEmpty()) values.put(PresetSlots.KEY.id(), slots);
                    var preset = new StoredPreset(id, file.get("name").getAsString(), text(file, "description"), values, info);
                    file.remove("config");
                    accept.accept(file, preset);
                } catch (RuntimeException | IOException exception) {
                    WatheExtended.LOGGER.warn("Ignoring invalid configuration preset {}", path, exception);
                }
            }
        } catch (IOException exception) {
            throw new UncheckedIOException(exception);
        }
    }

    private static void expand(Map<String, JsonElement> values, String prefix, Set<String> known, String csv) {
        for (String id : known) values.put(prefix + id, ENABLED);
        for (String id : csv.split(",")) {
            if (!id.isEmpty()) values.put(prefix + id, DISABLED);
        }
    }

    private static String text(JsonObject object, String name) {
        return object.has(name) ? object.get(name).getAsString() : "";
    }

    private static String iso(String original) {
        try {
            return Instant.parse(original).toString();
        } catch (DateTimeParseException exception) {
            try {
                return LocalDateTime.parse(original, DATE_FORMAT).atZone(ZoneId.systemDefault()).toInstant().toString();
            } catch (DateTimeParseException unknownFormat) {
                return "";
            }
        }
    }

    private Path resolvePresetPath(String id) throws IOException {
        if (id == null || !PRESET_ID.matcher(id).matches()) throw new IOException("Invalid preset id");

        Path path = directory.resolve(id + ".json").normalize();
        if (!directory.equals(path.getParent())) throw new IOException("Invalid preset path");
        return path;
    }

    private void write(Path path, FilePreset existing, StoredPreset replacement) throws IOException {
        JsonObject doc = existing == null ? new JsonObject() : existing.document();
        doc.addProperty("id", replacement.id());
        doc.addProperty("schemaVersion", 1);
        doc.addProperty("name", replacement.name());
        doc.addProperty("description", replacement.description());

        if (existing == null) {
            var author = new JsonObject();
            author.addProperty("name", authorName);
            author.addProperty("uuid", authorUuid.toString());
            doc.add("author", author);
            doc.addProperty("createdAt", replacement.metadata().createdAt());
        }

        doc.addProperty("updatedAt", replacement.metadata().updatedAt());
        var values = new JsonObject();
        var selected = replacement.values();
        selected.forEach((key, value) -> {
            if (!key.equals(PresetSlots.KEY.id())) values.addProperty(key, value.getAsString());
        });
        if (existing != null && selected.containsKey(PresetSlots.KEY.id())
                && selected.keySet().stream().noneMatch(key -> key.startsWith(WatheExtendedServerConfig.RTP_PREFIX))) {
            var oldSlots = existing.preset().values().get(PresetSlots.KEY.id());
            if (oldSlots != null) {
                var live = selected.get(PresetSlots.KEY.id()).getAsJsonObject();
                oldSlots.getAsJsonObject().asMap().forEach((id, old) -> values.addProperty(
                        WatheExtendedServerConfig.RTP_PREFIX + id, (live.has(id) ? live.get(id) : old).getAsString()));
            }
        }
        doc.add("config", values);
        Files.createDirectories(directory);
        Path temporary = Files.createTempFile(directory, ".preset-", ".tmp");
        try {
            try (var writer = Files.newBufferedWriter(temporary, StandardCharsets.UTF_8)) {
                GSON.toJson(doc, writer);
            }
            try {
                Files.move(temporary, path, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException | FileAlreadyExistsException unsupported) {
                Files.move(temporary, path, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temporary);
        }
    }
}
