package cat.rezelyn.watheextended.client.mixin.game.roles.thief;

import cat.rezelyn.watheextended.WatheExtendedServerConfig;
import com.bawnorton.mixinsquared.TargetHandler;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import dev.doctor4t.wathe.client.gui.CrosshairRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import pro.fazeclan.river.stupid_express.cca.AbilityCooldownComponent;

@Mixin(value = CrosshairRenderer.class, priority = 1500)
public class ThiefCrosshairMixin {

    @TargetHandler(mixin = "pro.fazeclan.river.stupid_express.client.mixin.role.thief.ThiefCrosshairRendererMixin", name = "onRenderCrosshair")
    @ModifyExpressionValue(method = "@MixinSquared:Handler", at = @At(value = "CONSTANT", args = "floatValue=1800.0"))
    private static float watheextended$progressTicks(float original, @Local AbilityCooldownComponent component) {
        return Math.max(WatheExtendedServerConfig.THIEF_ABILITY_COOLDOWN.clientValue() * 20.0f, component.getCooldown());
    }
}
