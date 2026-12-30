package cat.rezelyn.watheextended.client.mixin.keybinds;

import cat.rezelyn.watheextended.client.api.AbilityClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyBinding.class)
public abstract class AbilityKeyMixin {

    @Inject(method = "onKeyPressed", at = @At("HEAD"))
    private static void watheextended$pickpocket(InputUtil.Key key, CallbackInfo ci) {
        AbilityClient.onPress(key);
    }
}
