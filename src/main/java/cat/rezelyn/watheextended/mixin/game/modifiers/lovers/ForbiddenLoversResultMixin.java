package cat.rezelyn.watheextended.mixin.game.modifiers.lovers;

import cat.rezelyn.watheextended.component.ForbiddenLoversRound;
import dev.doctor4t.wathe.cca.GameRoundEndComponent;
import dev.doctor4t.wathe.game.GameFunctions;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pro.fazeclan.river.stupid_express.cca.CustomWinnerComponent;
import pro.fazeclan.river.stupid_express.constants.SEModifiers;

import java.util.List;
import java.util.UUID;

@Mixin(value = GameRoundEndComponent.class, priority = 1100)
abstract class ForbiddenLoversResultMixin {

    @Shadow
    @Final
    private World world;

    @Inject(method = "setRoundEndData", at = @At("HEAD"))
    private void watheExtended$recordLoversResult(List<ServerPlayerEntity> players, GameFunctions.WinStatus status, CallbackInfo ci) {
        var pair = ForbiddenLoversRound.KEY.get(world);
        if (!pair.hasPair()) {
            return;
        }

        var winners = CustomWinnerComponent.KEY.get(world);
        boolean loversVictory = SEModifiers.LOVERS.identifier().getPath().equals(winners.getWinningTextId());
        var survivors = players.stream().filter(GameFunctions::isPlayerAliveAndSurvival).toList();

        pair.finish(world, loversVictory && survivors.size() == 2 && survivors.stream().allMatch(player -> pair.contains(player.getUuid())));
    }

    @Inject(method = "didWin", at = @At("HEAD"), cancellable = true)
    private void watheExtended$checkLoversResult(UUID player, CallbackInfoReturnable<Boolean> cir) {
        Boolean result = ForbiddenLoversRound.KEY.get(world).resultFor(player);
        if (result != null) {
            cir.setReturnValue(result);
        }
    }
}
