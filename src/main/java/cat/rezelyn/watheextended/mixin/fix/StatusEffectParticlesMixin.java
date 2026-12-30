package cat.rezelyn.watheextended.mixin.fix;

import net.minecraft.entity.effect.StatusEffectInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(StatusEffectInstance.class)
public class StatusEffectParticlesMixin {

    @Inject(method = "shouldShowParticles", at = @At("HEAD"), cancellable = true)
    private void watheextended$hideParticles(CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(false);
    }
}
