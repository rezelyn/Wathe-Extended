package cat.rezelyn.watheextended.network.config.preset;

import cat.rezelyn.orelib.api.setting.SettingKey;
import cat.rezelyn.orelib.api.setting.Validation;
import cat.rezelyn.watheextended.api.MapVariables;
import cat.rezelyn.watheextended.component.WatheExtendedWorldComponent;
import cat.rezelyn.watheextended.game.utils.TeleportationSlot;
import cat.rezelyn.watheextended.network.config.CommandSettings;
import cat.rezelyn.watheextended.network.config.ConfigSchema;
import com.mojang.serialization.Codec;
import net.minecraft.text.Text;
import net.minecraft.world.World;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * A stable preset binding for the selected slot IDs, including IDs absent from this map
 */
public record PresetSlots(Map<String, String> positions) {

    public static final SettingKey<PresetSlots> KEY = SettingKey.of("map.teleportationSlots", PresetSlots.class);
    public static final Codec<PresetSlots> CODEC = Codec.unboundedMap(Codec.STRING, Codec.STRING).xmap(PresetSlots::new, PresetSlots::positions);

    public static PresetSlots snapshot(World world) {
        var positions = new LinkedHashMap<String, String>();
        WatheExtendedWorldComponent.KEY.get(world).getTeleportationSlots().forEach((id, slot) -> positions.put(id.toString(), slot.toCommandArgs()));

        return new PresetSlots(positions);
    }

    public Validation<PresetSlots> merge(World world) {
        var merged = snapshot(world).positions();
        var bounds = MapVariables.getReadyArea(world);
        try {
            for (var entry : positions.entrySet()) {
                String key = entry.getKey();
                int id = Integer.parseInt(key);
                if (id < 1 || !Integer.toString(id).equals(key)) {
                    throw new IllegalArgumentException("Invalid teleport slot ID: " + key);
                }
                if (entry.getValue().isBlank()) {
                    merged.remove(key);
                    continue;
                }
                var slot = parse(entry.getValue());
                if (bounds != null && !bounds.contains(slot.x, slot.y, slot.z)) {
                    throw new IllegalArgumentException("Teleport slot " + key + " is outside the ready area.");
                }
                merged.put(key, slot.toCommandArgs());
            }
        } catch (IllegalArgumentException ex) {
            return Validation.rejected(Text.literal(ex.getMessage()));
        }
        return Validation.accepted(new PresetSlots(merged));
    }

    public void apply(World world) {
        var slots = new LinkedHashMap<Integer, TeleportationSlot>();
        positions.forEach((key, raw) -> slots.put(Integer.parseInt(key), parse(raw)));
        WatheExtendedWorldComponent.KEY.get(world).setTeleportationSlots(slots);
        ConfigSchema.refreshCommands(CommandSettings.snapshot(world).keySet());
    }

    public static TeleportationSlot parse(String raw) {
        String[] parts = raw.strip().split("\\s+");
        if (parts.length != 5) throw new IllegalArgumentException("Expected X Y Z yaw pitch.");

        double x = Double.parseDouble(parts[0]);
        double y = Double.parseDouble(parts[1]);
        double z = Double.parseDouble(parts[2]);
        float yaw = Float.parseFloat(parts[3]);
        float pitch = Float.parseFloat(parts[4]);

        if (!Double.isFinite(x) || !Double.isFinite(y) || !Double.isFinite(z)
                || !Float.isFinite(yaw) || !Float.isFinite(pitch)) {
            throw new IllegalArgumentException("Teleport slot coordinates and rotation must be finite.");
        }

        return new TeleportationSlot(x, y, z, yaw, pitch);
    }
}
