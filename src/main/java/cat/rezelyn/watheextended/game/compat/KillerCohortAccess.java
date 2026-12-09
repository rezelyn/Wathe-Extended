package cat.rezelyn.watheextended.game.compat;

import dev.doctor4t.wathe.cca.GameWorldComponent;
import dev.doctor4t.wathe.game.GameFunctions;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Identifier;

import java.util.Set;

/**
 * Shared killer-sided visibility rules used by the Killer Cohort overlay
 */
public final class KillerCohortAccess {

    /**
     * Roles that are allowed to see the overlay
     */
    private static final Set<Identifier> ALLOWED = Set.of(
            Identifier.of("kinswathe", "hacker"),
            Identifier.of("noellesroles", "executioner"),
            Identifier.of("noellesroles", "jester"),
            Identifier.of("noellesroles", "mimic"),
            Identifier.of("noellesroles", "vulture"));

    /**
     * Roles that are not allowed to see the overlay
     */
    private static final Set<Identifier> DENYLIST = Set.of(
            Identifier.of("kinswathe", "dreamer"),
            Identifier.of("kinswathe", "licensed_villain"),
            Identifier.of("stupid_express", "arsonist"),
            Identifier.of("stupid_express", "thief"),
            Identifier.of("noellesroles", "executioner"),
            Identifier.of("noellesroles", "mimic"),
            Identifier.of("noellesroles", "awesome_binglus"),
            Identifier.of("noellesroles", "jester"));

    /**
     * Roles that are not considered cohorts
     */
    private static final Set<Identifier> EXCLUDED = Set.of(
            Identifier.of("noellesroles", "awesome_binglus"));

    private KillerCohortAccess() {
    }

    public static boolean isKillerCohort(GameWorldComponent game, PlayerEntity player) {
        if (player == null || game == null || isExcluded(game, player)) {
            return false;
        }

        var role = game.getRole(player);
        return game.canUseKillerFeatures(player) || (role != null && ALLOWED.contains(role.identifier()));
    }

    public static boolean canSeeCohorts(GameWorldComponent game, PlayerEntity player) {
        if (game == null || player == null || isCohortVisibilityDenied(game, player)) {
            return false;
        }

        return isKillerCohort(game, player) || InstinctAccess.canUse(player);
    }

    private static boolean isCohortVisibilityDenied(GameWorldComponent game, PlayerEntity player) {
        if (!GameFunctions.isPlayerAliveAndSurvival(player)) {
            return false;
        }

        var role = game.getRole(player);
        return role != null && DENYLIST.contains(role.identifier());
    }

    private static boolean isExcluded(GameWorldComponent game, PlayerEntity player) {
        if (!GameFunctions.isPlayerAliveAndSurvival(player)) {
            return false;
        }

        var role = game.getRole(player);
        return role != null && EXCLUDED.contains(role.identifier());
    }

}
