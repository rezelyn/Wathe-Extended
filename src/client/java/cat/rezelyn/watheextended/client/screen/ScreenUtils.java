package cat.rezelyn.watheextended.client.screen;

import dev.doctor4t.wathe.cca.MapVariablesWorldComponent;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3i;
import org.jetbrains.annotations.Nullable;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Set;

public final class ScreenUtils {

	private ScreenUtils() {
	}

	public static boolean isDenied(String id, Set<String> denylist) {
		int colon = id.indexOf(':');
		String local = colon >= 0 ? id.substring(colon + 1) : id;

		return denylist.contains(local);
	}

	public static String format(double v) {
		String string = new BigDecimal(Double.toString(v)).setScale(2, RoundingMode.DOWN).toPlainString();
		string = string.replaceAll("0+$", "")
					   .replaceAll("\\.$", "");

		return string;
	}

	public static String format(float v) {
		String string = new BigDecimal(Float.toString(v)).setScale(2, RoundingMode.DOWN).toPlainString();
		string = string.replaceAll("0+$", "")
					   .replaceAll("\\.$", "");

		return string;
	}

	public static String boxToArgs(@Nullable Box box) {
		if (box == null) {
			return "0 0 0 0 0 0";
		}

		return format(box.minX) + " "
				+ format(box.minY) + " "
				+ format(box.minZ) + " "
				+ format(box.maxX) + " "
				+ format(box.maxY) + " "
				+ format(box.maxZ);
	}

	public static String vec3iToArgs(@Nullable Vec3i vec) {
		if (vec == null) {
			return "0 0 0";
		}

		return vec.getX() + " " +
				vec.getY() + " " +
				vec.getZ();
	}

	public static String posToArgs(@Nullable MapVariablesWorldComponent.PosWithOrientation pos) {
		if (pos == null) {
			return "0 0 0 0 0";
		}

		return format(pos.pos.x) + " " +
				format(pos.pos.y) + " " +
				format(pos.pos.z) + " " +
				format(pos.yaw) + " " +
				format(pos.pitch);
	}
}
