package cat.rezelyn.watheextended.mixin.fix;

import dev.doctor4t.wathe.cca.PlayerPsychoComponent;
import dev.doctor4t.wathe.cca.PlayerShopComponent;
import dev.doctor4t.wathe.game.GameConstants;
import dev.doctor4t.wathe.index.WatheItems;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerShopComponent.class)
public class PsychoModePurchaseMixin {

    @Inject(method = "usePsychoMode", at = @At("HEAD"), cancellable = true)
    private static void watheextended$cooldownAfterActivation(PlayerEntity player, CallbackInfoReturnable<Boolean> cir) {
        boolean activated = PlayerPsychoComponent.KEY.get(player).startPsycho();
        if (activated) {
            player.getItemCooldownManager().set(WatheItems.PSYCHO_MODE,
                    GameConstants.ITEM_COOLDOWNS.getOrDefault(WatheItems.PSYCHO_MODE, 0));
        }

        cir.setReturnValue(activated);
    }
}
