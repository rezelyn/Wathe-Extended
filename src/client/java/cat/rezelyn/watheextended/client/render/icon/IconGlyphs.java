package cat.rezelyn.watheextended.client.render.icon;

import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;

import java.util.HashMap;
import java.util.Map;

final class IconGlyphs {
    private IconGlyphs() {
    }

    private static final Map<String, String> ICONS;
    private static final Style STYLE = Style.EMPTY
            .withFont(Identifier.of("minecraft", "default"))
            .withColor(Formatting.WHITE)
            .withBold(false)
            .withItalic(false)
            .withUnderline(false)
            .withStrikethrough(false)
            .withObfuscated(false);

    static {
        Map<String, String> map = new HashMap<>();
        // Guidebook and HUD symbols
        map.put("civilian", "\uE200");
        map.put("coin", "\uE201");
        map.put("killer", "\uE202");
        map.put("mood", "\uE203");
        map.put("neutral", "\uE204");

        // Abilities
        map.put("adrenaline", "\uE500");
        map.put("athletic", "\uE501");
        map.put("autopsy", "\uE502");
        map.put("avarice", "\uE503");
        map.put("cannibal", "\uE504");
        map.put("clean", "\uE505");
        map.put("imprint", "\uE506");
        map.put("infection", "\uE507");
        map.put("instinct", "\uE508");
        map.put("invisibility", "\uE509");
        map.put("judgement", "\uE510");
        map.put("last_words", "\uE511");
        map.put("morph", "\uE512");
        map.put("nemesis", "\uE513");
        map.put("psychosis", "\uE514");
        map.put("question", "\uE515");
        map.put("recall", "\uE516");
        map.put("revive", "\uE517");
        map.put("sense", "\uE518");
        map.put("starstruck", "\uE519");
        map.put("swap", "\uE520");
        map.put("time", "\uE521");
        map.put("undercover", "\uE522");
        map.put("voodoo", "\uE523");

        ICONS = Map.copyOf(map);
    }

    static Text get(String name) {
        String icon = ICONS.get(name);
        if (icon == null) {
            return Text.empty();
        }

        return Text.literal(icon).setStyle(STYLE);
    }
}
