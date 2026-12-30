package cat.rezelyn.watheextended.mixin.fix;

import dev.doctor4t.wathe.cca.PlayerPsychoComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerPsychoComponent.class)
public abstract class PsychoModeStopSyncMixin {

    @Shadow
    public abstract void sync();

    @Inject(method = "stopPsycho", at = @At("TAIL"))
    private void watheextended$syncStoppedPsycho(CallbackInfo ci) {
        this.sync();
    }
}
