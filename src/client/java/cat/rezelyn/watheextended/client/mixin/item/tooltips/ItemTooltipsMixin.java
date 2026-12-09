package cat.rezelyn.watheextended.client.mixin.item.tooltips;

import cat.rezelyn.watheextended.WatheExtendedServerConfig;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.doctor4t.wathe.client.util.WatheItemTooltips;
import dev.doctor4t.wathe.index.WatheItems;
import net.minecraft.item.Item;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.util.ArrayList;
import java.util.List;

@Mixin(WatheItemTooltips.class)
public class ItemTooltipsMixin {

    @WrapOperation(method = "addTooltipForItem", at = @At(
            value = "INVOKE",
            target = "Ldev/doctor4t/ratatouille/util/TextUtils;getTooltipForItem(Lnet/minecraft/item/Item;Lnet/minecraft/text/Style;)Ljava/util/List;")
    )

    private static List<Text> watheextended$itemDescription(Item item, Style style, Operation<List<Text>> original) {
        String tooltipKey = getTooltipKey(item);
        if (tooltipKey == null) return original.call(item, style);

        var description = new ArrayList<Text>();
        for (String line : Text.translatable(tooltipKey).getString().split("\n")) {
            description.add(Text.literal(line).setStyle(style));
        }

        int seconds = getCooldownSeconds(item);
        if (seconds > 0) {
            description.add(Text.empty());
            description.add(Text.translatable("tooltip.watheextended.item.cooldown", formatCooldown(seconds))
                    .formatted(Formatting.DARK_GRAY));
        }

        return description;
    }

    @Unique
    private static String getTooltipKey(Item item) {
        if (item == WatheItems.GRENADE) return "tooltip.watheextended.item.grenade";
        if (item == WatheItems.KNIFE) return "tooltip.watheextended.item.knife";
        if (item == WatheItems.REVOLVER) return "tooltip.watheextended.item.revolver";
        if (item == WatheItems.CROWBAR) return "tooltip.watheextended.item.crowbar";
        if (item == WatheItems.BODY_BAG) return "tooltip.watheextended.item.body_bag";
        if (item == WatheItems.PSYCHO_MODE) return "tooltip.watheextended.item.psycho_mode";
        if (item == WatheItems.LOCKPICK) return "tooltip.watheextended.item.lockpick";
        if (item == WatheItems.BLACKOUT) return "tooltip.watheextended.item.blackout";
        return null;
    }

    @Unique
    private static int getCooldownSeconds(Item item) {
        if (item == WatheItems.GRENADE) return WatheExtendedServerConfig.GRENADE_COOLDOWN.clientValue();
        if (item == WatheItems.KNIFE) return WatheExtendedServerConfig.KNIFE_COOLDOWN.clientValue();
        if (item == WatheItems.REVOLVER) return WatheExtendedServerConfig.REVOLVER_COOLDOWN.clientValue();
        if (item == WatheItems.CROWBAR) return WatheExtendedServerConfig.CROWBAR_COOLDOWN.clientValue();
        if (item == WatheItems.BODY_BAG) return WatheExtendedServerConfig.BODY_BAG_COOLDOWN.clientValue();
        if (item == WatheItems.PSYCHO_MODE) return WatheExtendedServerConfig.PSYCHO_MODE_COOLDOWN.clientValue();
        if (item == WatheItems.LOCKPICK) return WatheExtendedServerConfig.LOCKPICK_COOLDOWN.clientValue();
        if (item == WatheItems.BLACKOUT) return WatheExtendedServerConfig.BLACKOUT_COOLDOWN.clientValue();
        return -1;
    }

    @Unique
    private static String formatCooldown(int time) {
        String second = Text.translatable(time == 1
                        ? "tooltip.watheextended.item.cooldown.second"
                        : "tooltip.watheextended.item.cooldown.seconds")
                .getString();

        if (time < 60) return time + " " + second;
        int minutes = time / 60;

        String minute = Text.translatable(minutes == 1
                        ? "tooltip.watheextended.item.cooldown.minute"
                        : "tooltip.watheextended.item.cooldown.minutes")
                .getString();

        String text = minutes + " " + minute;

        int remaining = time % 60;
        if (remaining == 0) return text;

        String seconds = Text.translatable(remaining == 1
                        ? "tooltip.watheextended.item.cooldown.second"
                        : "tooltip.watheextended.item.cooldown.seconds")
                .getString();

        return text + " " + remaining + " " + seconds;
    }
}
