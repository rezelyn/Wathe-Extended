package cat.rezelyn.watheextended.mixin.game.modifiers.lovers;

import cat.rezelyn.watheextended.game.modifiers.lovers.ForbiddenLovers;
import net.minecraft.entity.player.PlayerEntity;
import org.agmas.harpymodloader.modifiers.Modifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pro.fazeclan.river.stupid_express.constants.SEModifiers;

@Mixin(value = SEModifiers.class, remap = false)
public class LoversPartnerMixin {

    @Inject(method = "lambda$assignModifierComponents$0", at = @At("HEAD"), cancellable = true)
    private static void watheExtended$useChosenPartner(PlayerEntity first,
                                                       Modifier modifier,
                                                       CallbackInfo ci) {
        if (modifier == SEModifiers.LOVERS && ForbiddenLovers.hasChosenPartner(first)) ci.cancel();
    }
}
