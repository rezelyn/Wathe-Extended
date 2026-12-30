package cat.rezelyn.watheextended.game.utils;

import cat.rezelyn.watheextended.api.GameStatus;
import cat.rezelyn.watheextended.mixin.game.player.PlayerPoisonAccessor;
import cat.rezelyn.watheextended.network.ServerNetworking.isLoaded;
import dev.doctor4t.wathe.cca.PlayerPoisonComponent;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.world.World;
import org.agmas.noellesroles.infected.InfectedPlayerComponent;

public final class EffectCleaner {
    private EffectCleaner() {
    }

    public static void clear(World world, ServerPlayerEntity player) {
        if (player == null || !GameStatus.isStopping(world)) return;

        if (!player.getStatusEffects().isEmpty()) player.clearStatusEffects();
        PlayerPoisonComponent poison = PlayerPoisonComponent.KEY.get(player);
        if (isLoaded.NoellesRoles && clearInfection(player, poison)) return;

        var timers = (PlayerPoisonAccessor) poison;
        if (poison.poisoner != null || poison.poisonTicks != -1 || timers.watheextended$getInitialPoisonTicks() != 0
                || timers.watheextended$getPoisonPulseCooldown() != 0 || poison.pulsing || poison.pulseProgress != 0f) {
            poison.poisoner = null;
            poison.reset();
        }
    }

    private static boolean clearInfection(ServerPlayerEntity player, PlayerPoisonComponent poison) {
        var infection = InfectedPlayerComponent.KEY.get(player);
        if (infection.infector == null && infection.infectedTicks == 0) return false;

        poison.poisoner = null;
        infection.reset();
        return true;
    }
}
