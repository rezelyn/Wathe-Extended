package cat.rezelyn.watheextended.client.mixin.hud;

import cat.rezelyn.watheextended.client.api.BatClient;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import dev.doctor4t.wathe.client.gui.CrosshairRenderer;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.hit.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(CrosshairRenderer.class)
public class BatCrosshairMixin {

    @ModifyExpressionValue(method = "renderCrosshair", at = @At(
            value = "FIELD",
            target = "Lnet/minecraft/client/MinecraftClient;crosshairTarget:Lnet/minecraft/util/hit/HitResult;")
    )

    private static HitResult watheextended$useBatTarget(HitResult original, @Local(argsOnly = true) ClientPlayerEntity player) {
        return BatClient.getTarget(player);
    }
}
