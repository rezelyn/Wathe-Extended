package cat.rezelyn.watheextended.mixin.game.item;

import cat.rezelyn.watheextended.WatheExtendedServerConfig;
import net.minecraft.entity.player.ItemCooldownManager;
import net.minecraft.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import pro.fazeclan.river.stupid_express.role.arsonist.OilDousingHandler;

@Mixin(value = OilDousingHandler.class, remap = false)
public class ArsonistItemsUseMixin {

    @Redirect(method = "lambda$init$1", at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/entity/player/ItemCooldownManager;set(Lnet/minecraft/item/Item;I)V",
            ordinal = 0),
            require = 0
    )

    private static void watheextended$jerryCanCooldown(ItemCooldownManager manager, Item item, int ticks) {
        int configured = WatheExtendedServerConfig.STUPIDEXPRESS_JERRY_CAN_COOLDOWN.serverValue();
        manager.set(item, configured > 0 ? configured * 20 : ticks);
    }

    @Redirect(method = "lambda$init$1", at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/entity/player/ItemCooldownManager;set(Lnet/minecraft/item/Item;I)V",
            ordinal = 1),
            require = 0
    )

    private static void watheextended$lighterCooldown(ItemCooldownManager manager, Item item, int ticks) {
        int lighterCooldown = WatheExtendedServerConfig.STUPIDEXPRESS_LIGHTER_COOLDOWN.serverValue();
        int jerryCanCooldown = WatheExtendedServerConfig.STUPIDEXPRESS_JERRY_CAN_COOLDOWN.serverValue();

        // If Lighter cooldown is 0, fallback to Jerry Can configured value or becomes dynamic if also 0
        if (lighterCooldown > 0) {
            manager.set(item, lighterCooldown * 20);
        } else if (jerryCanCooldown > 0) {
            manager.set(item, jerryCanCooldown * 20);
        } else {
            manager.set(item, ticks);
        }
    }
}
