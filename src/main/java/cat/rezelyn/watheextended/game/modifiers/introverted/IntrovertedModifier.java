package cat.rezelyn.watheextended.game.modifiers.introverted;

import cat.rezelyn.watheextended.WatheExtendedServerConfig;
import cat.rezelyn.watheextended.component.WatheExtendedWorldComponent;
import cat.rezelyn.watheextended.game.modifiers.WatheExtendedModifiers;
import cat.rezelyn.watheextended.mixin.game.mood.PlayerMoodDirectAccessor;
import dev.doctor4t.wathe.api.Role;
import dev.doctor4t.wathe.cca.GameWorldComponent;
import dev.doctor4t.wathe.cca.PlayerMoodComponent;
import dev.doctor4t.wathe.game.GameConstants;
import dev.doctor4t.wathe.game.GameFunctions;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import org.agmas.harpymodloader.component.WorldModifierComponent;

public final class IntrovertedModifier {

    private IntrovertedModifier() {
    }

    public static void tick(ServerWorld world) {
        try {
            if (!GameWorldComponent.KEY.get(world).isRunning()) return;

            WatheExtendedWorldComponent component = WatheExtendedWorldComponent.KEY.get(world);
            long gameStartWorldTime = component.getGameStartWorldTime();
            if (gameStartWorldTime < 0) {
                component.setGameStartWorldTime(world.getTime());
                return;
            }
            if (world.getTime() - gameStartWorldTime < GameConstants.TIME_TO_FIRST_TASK) return;

            WorldModifierComponent worldComponent = WorldModifierComponent.KEY.get(world);
            for (PlayerEntity player : world.getPlayers()) {
                if (!(player instanceof ServerPlayerEntity sp)) continue;
                if (!GameFunctions.isPlayerAliveAndSurvival(sp)) continue;
                if (!worldComponent.isModifier(sp, WatheExtendedModifiers.INTROVERTED)) continue;

                // Only affect affected by the mood system
                Role role = GameWorldComponent.KEY.get(world).getRole(sp);
                if (role == null
                        || role.getMoodType() == Role.MoodType.NONE
                        || role.getMoodType() == Role.MoodType.FAKE) continue;
                if (role.canUseKiller()) continue;

                PlayerMoodComponent mood = PlayerMoodComponent.KEY.get(sp);
                int nearbyPlayers = countNearbyAliveSurvivalPlayers(world, sp);

                // If Crowd Count exceed: Faster drain
                if (nearbyPlayers >= WatheExtendedServerConfig.INTROVERTED_CROWD_COUNT.serverValue()) {
                    mood.setMood(mood.getMood()
                            - GameConstants.MOOD_DRAIN
                            * WatheExtendedServerConfig.INTROVERTED_CROWD_DRAIN_MULTIPLIER.serverValue());
                // If Crowd Count doesn't exceed: Slower drain
                } else {
                    float newMood = Math.clamp(mood.getMood()
                            + GameConstants.MOOD_DRAIN
                            * WatheExtendedServerConfig.INTROVERTED_ALONE_DRAIN_MULTIPLIER.serverValue(), 0.0f, 1.0f);
                    ((PlayerMoodDirectAccessor) mood).watheextended$setMoodDirect(newMood);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static int countNearbyAliveSurvivalPlayers(ServerWorld world, ServerPlayerEntity self) {
        float range = WatheExtendedServerConfig.INTROVERTED_CROWD_RANGE.serverValue() * WatheExtendedServerConfig.INTROVERTED_CROWD_RANGE.serverValue();
        int count = 0;
        for (PlayerEntity other : world.getPlayers()) {
            if (other == self) continue;
            if (!(other instanceof ServerPlayerEntity sp)) continue;
            if (!GameFunctions.isPlayerAliveAndSurvival(sp)) continue;
            if (other.squaredDistanceTo(self) <= range) count++;
        }

        return count;
    }
}
