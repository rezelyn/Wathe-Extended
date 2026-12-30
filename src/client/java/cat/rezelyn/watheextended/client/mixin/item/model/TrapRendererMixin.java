package cat.rezelyn.watheextended.client.mixin.item.model;

import cat.rezelyn.watheextended.WatheExtendedServerConfig;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = {
        "org.agmas.noellesroles.client.renderer.RoleMineEntityRenderer",
        "org.BsXinQin.kinswathe.client.roles.technician.CaptureDeviceEntityRenderer"
}, remap = false)
public abstract class TrapRendererMixin {

    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void watheextended$hidePlacedTrap(CallbackInfo ci) {
        if (!WatheExtendedServerConfig.PLACED_TRAPS_VISIBLE.clientValue()) ci.cancel();
    }

    @ModifyExpressionValue(method = "render", at = @At(
            value = "INVOKE",
            target = "Ldev/doctor4t/wathe/client/WatheClient;isPlayerSpectatingOrCreative()Z")
    )

    private boolean watheextended$showPlacedTrap(boolean spectatingOrCreative) {
        return true;
    }
}
