package cat.rezelyn.watheextended.game;

import dev.doctor4t.wathe.game.GameFunctions;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.server.network.ServerPlayerEntity;

/**
 * Server checks shared by the melee weapons that send their hits with a payload
 */
public final class MeleeHit {

    private static final double RANGE = 1.0;
    public static final long COOLDOWN = 250L;

    private MeleeHit() {
    }

    public static boolean isValid(Entity attacker, PlayerEntity target, Item weapon) {
        return attacker instanceof ServerPlayerEntity player
                && player != target
                && player.isAlive()
                && !player.isSpectator()
                && player.isHolding(weapon)
                && GameFunctions.isPlayerAliveAndSurvival(target)
                && player.canInteractWithEntityIn(target.getBoundingBox(), RANGE);
    }
}
