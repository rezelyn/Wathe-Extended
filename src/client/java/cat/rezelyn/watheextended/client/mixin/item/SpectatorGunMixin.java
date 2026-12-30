package cat.rezelyn.watheextended.client.mixin.item;

import dev.doctor4t.wathe.item.DerringerItem;
import dev.doctor4t.wathe.item.PistolItem;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({PistolItem.class, DerringerItem.class})
public abstract class SpectatorGunMixin {

    @Inject(method = "triggerAttackUseClient", at = @At("HEAD"), cancellable = true)
    private void watheextended$blockSpectatorShot(PlayerEntity player, CallbackInfo ci) {
        if (player.isSpectator()) ci.cancel();
    }
}
