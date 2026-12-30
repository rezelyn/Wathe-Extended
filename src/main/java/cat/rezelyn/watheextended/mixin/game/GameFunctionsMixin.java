package cat.rezelyn.watheextended.mixin.game;

import cat.rezelyn.watheextended.WatheExtendedServerConfig;
import cat.rezelyn.watheextended.component.ForbiddenLoversRound;
import cat.rezelyn.watheextended.component.WatheExtendedWorldComponent;
import dev.doctor4t.wathe.cca.GameWorldComponent;
import dev.doctor4t.wathe.game.GameFunctions;
import net.minecraft.server.world.ServerWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameFunctions.class)
public class GameFunctionsMixin {

    @Inject(method = "initializeGame", at = @At("HEAD"))
    private static void watheExtended$applyConfiguredGameTime(ServerWorld world, CallbackInfo ci) {
        ForbiddenLoversRound.KEY.get(world).clear(world);
        try {
            WatheExtendedWorldComponent component = WatheExtendedWorldComponent.KEY.get(world);
            GameWorldComponent.KEY.get(world).setMapEffect(component.getConfiguredGameMapEffect());
        } catch (Throwable ignored) {
        }
    }

    @Inject(method = "initializeGame", at = @At("TAIL"))
    private static void watheExtended$restoreConfiguredTrainTime(ServerWorld world, CallbackInfo ci) {
        try {
            if (!WatheExtendedServerConfig.MAP_GENERIC.value(world)) {
                WatheExtendedWorldComponent.setTrainTime(world, WatheExtendedServerConfig.MAP_GAME_TIME.value(world));
            }
        } catch (Throwable ignored) {
        }
    }

    @Inject(method = "finalizeGame", at = @At("RETURN"))
    private static void watheExtended$applyConfiguredLobbyTime(ServerWorld world, CallbackInfo ci) {
        try {
            WatheExtendedWorldComponent.setTrainTime(world, WatheExtendedServerConfig.MAP_LOBBY_TIME.value(world));
        } catch (Throwable ignored) {
        }
    }
}
