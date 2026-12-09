package cat.rezelyn.watheextended.client.mixin.keybinds;

import cat.rezelyn.watheextended.client.api.InstinctClient;
import dev.doctor4t.wathe.client.WatheClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = WatheClient.class, priority = 2000)
public class InstinctKeyMixin {

    @Inject(method = "isInstinctEnabled()Z", at = @At("HEAD"), order = 1050, cancellable = true, require = 1)
    private static void watheextended$instinctMode(CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(InstinctClient.isActive());
    }
}
