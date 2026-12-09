package cat.rezelyn.watheextended.game.modifiers.feather;

import cat.rezelyn.watheextended.network.ServerNetworking.isLoaded;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import org.agmas.harpymodloader.component.WorldModifierComponent;
import org.agmas.harpymodloader.modifiers.Modifier;
import org.agmas.noellesroles.Noellesroles;

public final class SlowFallingFix {

    private SlowFallingFix() {
    }

    public static void applyOnGameStart(ServerWorld world) {
        if (!isLoaded.NoellesRoles) return;

        try {
            WorldModifierComponent component = WorldModifierComponent.KEY.get(world);
            if (component == null) return;

            Modifier modifier = Noellesroles.FEATHER;
            if (modifier == null) return;

            for (PlayerEntity player : world.getPlayers()) {
                if (!(player instanceof ServerPlayerEntity p)) continue;

                try {
                    if (component.isModifier(p, modifier)) {
                        p.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOW_FALLING, -1, 0, false, false));
                    }
                } catch (Throwable ignored) {
                }
            }
        } catch (Throwable ignored) {
        }
    }
}
