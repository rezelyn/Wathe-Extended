package cat.rezelyn.watheextended.client.render.hud;

import cat.rezelyn.watheextended.network.ServerNetworking.isLoaded;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public final class AddonItemTooltips {
    private AddonItemTooltips() {}

    public static boolean hasDescription(Identifier id) {
        return descriptionKey(id) != null;
    }

    public static @Nullable List<Text> description(Item item, Style style) {
        String key = descriptionKey(Registries.ITEM.getId(item));
        if (key == null) return null;
        var lines = new ArrayList<Text>();
        for (String line : Text.translatable(key).getString().split("\n")) {
            lines.add(Text.literal(line).setStyle(style));
        }
        return lines;
    }

    private static String descriptionKey(Identifier id) {
        return switch (id.getNamespace()) {

            case "kinswathe" -> {
                if (!isLoaded.KinsWathe) yield null;
                yield switch (id.getPath()) {
                    case "sulfuric_acid_barrel" -> "tooltip.watheextended.item.sulfuric_acid_barrel";
                    case "hunting_knife" -> "tooltip.watheextended.item.hunting_knife";
                    case "medical_kit" -> "tooltip.watheextended.item.medical_kit";
                    case "pan" -> "tooltip.watheextended.item.pan";
                    case "poison_injector" -> "tooltip.watheextended.item.poison_injector";
                    case "pill" -> "tooltip.watheextended.item.pill";
                    case "blowgun" -> "tooltip.watheextended.item.blowgun";
                    case "knockout_drug" -> "tooltip.watheextended.item.knockout_drug";
                    case "capture_device" -> "tooltip.watheextended.item.capture_device";
                    case "wrench" -> "tooltip.watheextended.item.wrench";
                    case "icon_power_restoration" -> "tooltip.watheextended.item.icon_power_restoration";
                    case "icon_weapon_cooldown_refresh" -> "tooltip.watheextended.item.icon_weapon_cooldown_refresh";
                    case "icon_ability_cooldown_refresh" -> "tooltip.watheextended.item.icon_ability_cooldown_refresh";
                    case "icon_potion_effect_refresh" -> "tooltip.watheextended.item.icon_potion_effect_refresh";
                    default -> null;
                };
            }

            case "stupid_express" -> {
                if (!isLoaded.StupidExpress) yield null;
                yield switch (id.getPath()) {
                    case "jerry_can" -> "tooltip.watheextended.item.jerry_can";
                    case "lighter" -> "tooltip.watheextended.item.lighter";
                    default -> null;
                };
            }

            case "starexpress" -> {
                if (!isLoaded.StarExpress) yield null;
                yield "tape".equals(id.getPath()) ? "tooltip.watheextended.item.tape" : null;
            }

            default -> null;
        };
    }
}
