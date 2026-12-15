package cat.rezelyn.watheextended.component;

import cat.rezelyn.watheextended.WatheExtendedServerConfig;
import dev.doctor4t.wathe.api.MapEffect;
import dev.doctor4t.wathe.api.WatheMapEffects;
import dev.doctor4t.wathe.cca.GameWorldComponent;
import dev.doctor4t.wathe.cca.TrainWorldComponent;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.World;

import java.util.Locale;

public final class MapEnvironmentSettings {

    private String gameTimeOfDay = WatheExtendedServerConfig.MAP_GAME_TIME.fallback();
    private String lobbyTimeOfDay = WatheExtendedServerConfig.MAP_LOBBY_TIME.fallback();
    private boolean genericMapEffectEnabled = WatheExtendedServerConfig.MAP_GENERIC.fallback();

    static void setTrainTime(ServerWorld world, String value) {
        try {
            TrainWorldComponent.TimeOfDay time = TrainWorldComponent.TimeOfDay.valueOf(normalizeTime(value, "DAY"));
            TrainWorldComponent.KEY.get(world).setTimeOfDay(time);
        } catch (Throwable ignored) {
        }
    }

    private static String normalizeTime(String value, String fallback) {
        try {
            return TrainWorldComponent.TimeOfDay.valueOf(value.toUpperCase(Locale.ROOT)).name();
        } catch (Throwable ignored) {
            return fallback;
        }
    }

    private static MapEffect mapEffectFor(String value) {
        return switch (normalizeTime(value, "NIGHT")) {
            case "DAY" -> WatheMapEffects.HARPY_EXPRESS_DAY;
            case "SUNDOWN" -> WatheMapEffects.HARPY_EXPRESS_SUNDOWN;

            default -> WatheMapEffects.HARPY_EXPRESS_NIGHT;
        };
    }

    String getGameTimeOfDay() {
        return gameTimeOfDay;
    }

    void setGameTimeOfDay(String value) {
        gameTimeOfDay = normalizeTime(value, "NIGHT");
    }

    String getLobbyTimeOfDay() {
        return lobbyTimeOfDay;
    }

    void setLobbyTimeOfDay(World world, String value) {
        lobbyTimeOfDay = normalizeTime(value, "DAY");
        if (world instanceof ServerWorld serverWorld
                && !GameWorldComponent.KEY.get(world).isRunning()) {
            setTrainTime(serverWorld, lobbyTimeOfDay);
        }
    }

    boolean isGenericMapEffectEnabled() {
        return genericMapEffectEnabled;
    }

    void setGenericMapEffectEnabled(boolean enabled) {
        genericMapEffectEnabled = enabled;
    }

    MapEffect getConfiguredGameMapEffect() {
        return genericMapEffectEnabled ? WatheMapEffects.GENERIC : mapEffectFor(gameTimeOfDay);
    }

    void readFromNbt(NbtCompound tag) {
        this.gameTimeOfDay = tag.contains("gameTimeOfDay") ? tag.getString("gameTimeOfDay") : WatheExtendedServerConfig.MAP_GAME_TIME.fallback();
        this.lobbyTimeOfDay = tag.contains("lobbyTimeOfDay") ? tag.getString("lobbyTimeOfDay") : WatheExtendedServerConfig.MAP_LOBBY_TIME.fallback();
        this.genericMapEffectEnabled =
                tag.contains("genericMapEffectEnabled") && tag.getBoolean("genericMapEffectEnabled");
    }

    void writeToNbt(NbtCompound tag) {
        tag.putString("gameTimeOfDay", this.gameTimeOfDay);
        tag.putString("lobbyTimeOfDay", this.lobbyTimeOfDay);
        tag.putBoolean("genericMapEffectEnabled", this.genericMapEffectEnabled);
    }
}
