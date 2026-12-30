package cat.rezelyn.watheextended.client.screen;


import cat.rezelyn.orelib.api.setting.Validation;
import cat.rezelyn.watheextended.client.render.icon.IconRenderer;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Set;

public final class ScreenUtils {

    private ScreenUtils() {
    }

    public static MutableText text(String key, Object... args) {
        return Text.translatable("gui.watheextended.config." + key, args);
    }

    public static Text onOff(boolean value) {
        return IconRenderer.Bool(value);
    }

    public static Text percent(float value) {
        return Text.literal(Math.round(value * 100f) + "%");
    }

    public static <T extends Number> Validation<T> range(T value, double min, double max) {
        double number = value.doubleValue();
        return Double.isFinite(number) && number >= min && number <= max
                ? Validation.accepted(value)
                : Validation.rejected(Text.literal("Value is outside the allowed range."));
    }

    public static <T> Validation<T> choice(T value, List<T> choices) {
        return choices.contains(value)
                ? Validation.accepted(value)
                : Validation.rejected(Text.literal("Select a supported value."));
    }

    public static boolean isDenied(String id, Set<String> denylist) {
        int colon = id.indexOf(':');
        String local = colon >= 0 ? id.substring(colon + 1) : id;

        return denylist.contains(local);
    }

    public static String format(double v) {
        String string = new BigDecimal(Double.toString(v)).setScale(2, RoundingMode.DOWN).toPlainString();
        string = string
                .replaceAll("0+$", "")
                .replaceAll("\\.$", "");

        return string;
    }

    public static String format(float v) {
        String string = new BigDecimal(Float.toString(v)).setScale(2, RoundingMode.DOWN).toPlainString();
        string = string
                .replaceAll("0+$", "")
                .replaceAll("\\.$", "");

        return string;
    }
}
