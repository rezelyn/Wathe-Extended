package cat.rezelyn.watheextended.game.roles.amnesiac;

import cat.rezelyn.watheextended.WatheExtendedServerConfig;
import dev.doctor4t.wathe.cca.GameWorldComponent;
import dev.doctor4t.wathe.game.GameFunctions;
import net.minecraft.entity.player.PlayerEntity;
import pro.fazeclan.river.stupid_express.constants.SERoles;

import java.util.List;

public final class AmnesiacWinCondition {

    private AmnesiacWinCondition() {
    }

    public static boolean keepsGameGoing(List<? extends PlayerEntity> players, GameWorldComponent game, GameFunctions.WinStatus result) {
        return result == GameFunctions.WinStatus.PASSENGERS
                && WatheExtendedServerConfig.STUPIDEXPRESS_AMNESIAC_KEEPS_GAME_GOING.serverValue()
                && players.stream().anyMatch(player -> GameFunctions.isPlayerAliveAndSurvival(player)
                && game.isRole(player, SERoles.AMNESIAC));
    }
}
