package cat.rezelyn.watheextended.game.modifiers.guesser;

import dev.doctor4t.wathe.api.Role;
import dev.doctor4t.wathe.api.WatheRoles;

public final class GuesserRoles {

    private GuesserRoles() {
    }

    public static boolean excluded(Role role) {
        return role == WatheRoles.DISCOVERY_CIVILIAN
                || role == WatheRoles.LOOSE_END
                || role == WatheRoles.SECRET_KILLER;
    }
}
