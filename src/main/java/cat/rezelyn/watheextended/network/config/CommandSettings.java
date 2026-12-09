package cat.rezelyn.watheextended.network.config;

import cat.rezelyn.watheextended.WatheExtendedServerConfig;
import cat.rezelyn.watheextended.component.WatheExtendedWorldComponent;
import cat.rezelyn.watheextended.network.config.preset.PresetSlots;
import dev.doctor4t.wathe.cca.MapVariablesWorldComponent;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.World;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;

public final class CommandSettings {
    private CommandSettings() {
    }

    public static Map<String, String> snapshot(World world) {
        var values = new LinkedHashMap<String, String>();
        WatheExtendedServerConfig.COMMAND_OPTIONS.forEach((key, option) -> values.put(key, option.value(world).toString()));
        WatheExtendedWorldComponent.KEY
                .get(world)
                .getTeleportationSlots()
                .forEach((id, slot) -> values.put(WatheExtendedServerConfig.RTP_PREFIX + id, slot.toCommandArgs()));

        return values;
    }

    public static String read(World world, String key) {
        if (!key.startsWith(WatheExtendedServerConfig.RTP_PREFIX)) return WatheExtendedServerConfig.COMMAND_OPTIONS.get(key).value(world).toString();
        var slot = WatheExtendedWorldComponent.KEY
                .get(world)
                .getTeleportationSlots()
                .get(Integer.valueOf(key.substring(WatheExtendedServerConfig.RTP_PREFIX.length())));

        return slot == null ? "" : slot.toCommandArgs();
    }

    private static String number(double number) {
        return BigDecimal.valueOf(number)
                .setScale(2, RoundingMode.DOWN)
                .stripTrailingZeros()
                .toPlainString();
    }

    public static String box(Box box) {
        return box == null
                ? "0 0 0 0 0 0"
                : number(box.minX)
                + " "
                + number(box.minY)
                + " "
                + number(box.minZ)
                + " "
                + number(box.maxX)
                + " "
                + number(box.maxY)
                + " "
                + number(box.maxZ);
    }

    public static String vec(Vec3i vec) {
        return vec == null
                ? "0 0 0"
                : vec.getX()
                + " "
                + vec.getY()
                + " "
                + vec.getZ();
    }

    public static String pos(MapVariablesWorldComponent.PosWithOrientation pos) {
        return pos == null
                ? "0 0 0 0 0"
                : number(pos.pos.x)
                + " "
                + number(pos.pos.y)
                + " "
                + number(pos.pos.z)
                + " "
                + number(Double.parseDouble(Float.toString(pos.yaw)))
                + " "
                + number(Double.parseDouble(Float.toString(pos.pitch)));
    }

    public static String normalize(String key, String raw) {
        if (key.startsWith(WatheExtendedServerConfig.RTP_PREFIX)) {
            return raw.isBlank() ? "" : PresetSlots.parse(raw).toCommandArgs();
        }
        String[] parts = raw.strip().split("\\s+");

        int area = key.endsWith("Area")
                ? 6 : key.endsWith("Offset")
                ? 3 : key.endsWith("Position")
                ? 5 : 1;

        if (parts.length != area) throw new IllegalArgumentException("Wrong number of coordinates");
        if (area == 1 || area == 3) {
            for (int i = 0; i < parts.length; i++)
                parts[i] = Integer.toString(Integer.parseInt(parts[i]));
            return String.join(" ", parts);
        }

        double[] values = Arrays.stream(parts).mapToDouble(Double::parseDouble).toArray();
        if (area == 6) return box(new Box(values[0], values[1], values[2], values[3], values[4], values[5]));

        return Arrays.stream(values)
                .mapToObj(CommandSettings::number)
                .collect(java.util.stream.Collectors.joining(" "));
    }

    public static String command(String key, String desired) {
        var option = WatheExtendedServerConfig.COMMAND_OPTIONS.get(key);
        String prefix;
        if (option != null) {
            prefix = option.commandPrefix();
        } else {
            if (!key.startsWith(WatheExtendedServerConfig.RTP_PREFIX)) throw new IllegalArgumentException("Unknown command setting");

            String slot = key.substring(WatheExtendedServerConfig.RTP_PREFIX.length());
            if (!slot.matches("[0-9]+")) throw new IllegalArgumentException("Invalid RTP slot");

            if (desired.isBlank()) return "wathe:gameSettings rtp slot remove " + slot;
            prefix = "wathe:gameSettings rtp slot edit " + slot + " ";
        }

        if (option == WatheExtendedServerConfig.COMMAND_BACKFIRE) return prefix + (Integer.parseInt(desired) / 100f);

        // Vec3 arguments otherwise center bare integer X/Z coordinates within their blocks
        if (desired.indexOf(' ') >= 0) {
            String[] parts = desired.split(" ");
            int coords = parts.length == 5 ? 3 : parts.length;
            for (int i = 0; i < coords; i++) {
                if (!parts[i].contains(".")) parts[i] += ".0";
            }
            return prefix + String.join(" ", parts);
        }
        return prefix + desired;
    }
}
