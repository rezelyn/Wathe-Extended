package cat.rezelyn.watheextended.mixin.game.modifiers.lovers;

import cat.rezelyn.watheextended.component.ForbiddenLoversRound;
import com.bawnorton.mixinsquared.TargetHandler;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import dev.doctor4t.wathe.game.gamemode.MurderGameMode;
import net.minecraft.server.world.ServerWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = MurderGameMode.class, priority = 1100)
abstract class ForbiddenLoversWinMixin {

    @TargetHandler(mixin = "pro.fazeclan.river.stupid_express.mixin.modifier.lovers.LoversLoopMixin", name = "loversWinCheck")
    @ModifyExpressionValue(method = "@MixinSquared:Handler", at = {
            @At(value = "FIELD", target = "Lpro/fazeclan/river/stupid_express/StupidExpressConfig$ModifiersSection$LoversSection;loversWinWithKillers:Z"),
            @At(value = "FIELD", target = "Lpro/fazeclan/river/stupid_express/StupidExpressConfig$ModifiersSection$LoversSection;loversWinWithCivilians:Z")},
            remap = false, require = 2
    )

    private boolean watheExtended$allowTeamWin(boolean configured, @Local(argsOnly = true) ServerWorld world) {
        return configured && !ForbiddenLoversRound.KEY.get(world).hasPair();
    }
}
