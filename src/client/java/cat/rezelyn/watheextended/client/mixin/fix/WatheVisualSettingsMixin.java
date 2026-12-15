package cat.rezelyn.watheextended.client.mixin.fix;

import cat.rezelyn.watheextended.client.WatheExtendedClientConfig;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.doctor4t.wathe.cca.TrainWorldComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(TrainWorldComponent.class)
public abstract class WatheVisualSettingsMixin {

    @ModifyReturnValue(method = "hasHud", at = @At("RETURN"))
    private boolean watheextended$applyHudPreference(boolean original) {
        return WatheExtendedClientConfig.SHOW_WATHE_HUD.get();
    }

    @ModifyReturnValue(method = "isSnowing", at = @At("RETURN"))
    private boolean watheextended$applySnowflakePreference(boolean original) {
        return original && WatheExtendedClientConfig.SHOW_SNOWFLAKES.get();
    }

    @ModifyReturnValue(method = "isFoggy", at = @At("RETURN"))
    private boolean watheextended$applyFogPreference(boolean original) {
        return WatheExtendedClientConfig.SHOW_FOG.get();
    }
}
