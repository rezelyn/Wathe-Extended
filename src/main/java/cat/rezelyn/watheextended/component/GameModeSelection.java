package cat.rezelyn.watheextended.component;

import cat.rezelyn.watheextended.WatheExtendedServerConfig;
import dev.doctor4t.wathe.api.GameMode;
import dev.doctor4t.wathe.api.WatheGameModes;
import dev.doctor4t.wathe.cca.GameWorldComponent;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.World;
import org.agmas.harpymodloader.Harpymodloader;

import java.util.Locale;

public final class GameModeSelection {

    private String gameModeSelection = WatheExtendedServerConfig.MAP_GAME_MODE.fallback();

    private static GameMode gameModeForSelection(String selection) {
        return switch (selection) {
            case "MODDED_MURDER" -> Harpymodloader.MODDED_GAMEMODE;
            case "MODDED_SECRET_MURDER" -> Harpymodloader.SECRET_MODDED_GAMEMODE;
            case "LOOSE_ENDS" -> WatheGameModes.LOOSE_ENDS;
            case "SECRET_MURDER" -> WatheGameModes.SECRET_MURDER;
            case "DISCOVERY" -> WatheGameModes.DISCOVERY;

            default -> WatheGameModes.MURDER;
        };
    }

    String getGameModeSelection() {
        return gameModeSelection;
    }

    void setGameModeSelection(String value) {
        gameModeSelection = value == null ? WatheExtendedServerConfig.MAP_GAME_MODE.fallback() : value.toUpperCase(Locale.ROOT);
    }

    void setConfiguredGameMode(World world, String value) {
        String selection = value == null ? WatheExtendedServerConfig.MAP_GAME_MODE.fallback() : value.toUpperCase(Locale.ROOT);
        GameMode mode = gameModeForSelection(selection);

        if (!GameWorldComponent.KEY.get(world).isRunning()) {
            GameWorldComponent.KEY.get(world).setGameMode(mode);
            Harpymodloader.wantsToStartVannila = "MURDER".equals(selection);
        }

        gameModeSelection = selection;
    }

    /**
     * Restores the persistent default after a secret murder round
     */
    void restoreModdedMurderDefault(World world) {
        gameModeSelection = WatheExtendedServerConfig.MAP_GAME_MODE.fallback();
        GameWorldComponent game = GameWorldComponent.KEY.get(world);
        game.setGameMode(Harpymodloader.MODDED_GAMEMODE);
        game.sync();
    }

    @Deprecated
    void restoreSecretMurderMode(World world) {
        GameWorldComponent game = GameWorldComponent.KEY.get(world);
        if (game.getGameStatus() == GameWorldComponent.GameStatus.INACTIVE
                && "MODDED_MURDER".equals(gameModeSelection)
                && (game.getGameMode() == WatheGameModes.SECRET_MURDER
                || game.getGameMode() == Harpymodloader.SECRET_MODDED_GAMEMODE)) {
            game.setGameMode(Harpymodloader.MODDED_GAMEMODE);
            game.sync();
        }
    }

    GameMode getGameModeForStart(World world) {
        boolean isModdedMurder = "MODDED_MURDER".equals(gameModeSelection);
        float chance = Math.clamp(GameWorldComponent.KEY.get(world).getSecretMurderRoundChance(), 0.0f, 1.0f);

        if (isModdedMurder && world.getRandom().nextFloat() < chance) {
            return Harpymodloader.SECRET_MODDED_GAMEMODE;
        }

        return gameModeForSelection(gameModeSelection);
    }

    boolean isVanilla() {
        return !gameModeSelection.startsWith("MODDED_");
    }

    void readFromNbt(NbtCompound tag) {
        this.gameModeSelection = tag.contains("gameModeSelection") ? tag.getString("gameModeSelection") : WatheExtendedServerConfig.MAP_GAME_MODE.fallback();
    }

    void writeToNbt(NbtCompound tag) {
        tag.putString("gameModeSelection", this.gameModeSelection);
    }
}
