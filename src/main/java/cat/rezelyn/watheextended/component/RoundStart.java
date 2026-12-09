package cat.rezelyn.watheextended.component;

import dev.doctor4t.wathe.api.GameMode;
import dev.doctor4t.wathe.api.MapEffect;
import dev.doctor4t.wathe.game.GameFunctions;
import net.minecraft.server.world.ServerWorld;
import org.agmas.harpymodloader.Harpymodloader;

import java.util.function.Consumer;

public final class RoundStart {

    private RoundStart() {
    }

    public static void start(ServerWorld world, GameMode fallbackMode, MapEffect fallbackEffect, int fallbackDuration) {
        start(world, fallbackMode, fallbackEffect, fallbackDuration,
                arguments -> GameFunctions.startGame(world, arguments.mode(), arguments.effect(), arguments.duration()));
    }

    public static void start(ServerWorld world, GameMode fallbackMode, MapEffect fallbackEffect, int fallbackDuration, Consumer<Arguments> startGame) {
        Arguments arguments;
        try {
            WatheExtendedWorldComponent game = WatheExtendedWorldComponent.KEY.get(world);
            arguments = new Arguments(
                    game.getGameModeForStart(),
                    game.getConfiguredGameMapEffect(),
                    game.getConfiguredGameDurationTicks());
            Harpymodloader.wantsToStartVannila = game.isVanilla();
        } catch (Throwable ignored) {
            arguments = new Arguments(fallbackMode, fallbackEffect, fallbackDuration);
        }

        startGame.accept(arguments);
    }

    public record Arguments(GameMode mode, MapEffect effect, int duration) {
    }
}
