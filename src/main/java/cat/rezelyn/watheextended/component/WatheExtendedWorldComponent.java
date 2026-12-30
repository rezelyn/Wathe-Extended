package cat.rezelyn.watheextended.component;

import cat.rezelyn.watheextended.WatheExtended;
import cat.rezelyn.watheextended.WatheExtendedServerConfig;
import cat.rezelyn.watheextended.game.utils.TeleportationSlot;
import dev.doctor4t.wathe.api.GameMode;
import dev.doctor4t.wathe.api.MapEffect;
import dev.doctor4t.wathe.cca.MapVariablesWorldComponent;
import dev.doctor4t.wathe.game.GameConstants;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.jetbrains.annotations.NotNull;
import org.ladysnake.cca.api.v3.component.ComponentKey;
import org.ladysnake.cca.api.v3.component.ComponentRegistry;
import org.ladysnake.cca.api.v3.component.sync.AutoSyncedComponent;

import java.util.Map;
import java.util.UUID;

public class WatheExtendedWorldComponent implements AutoSyncedComponent {

    private final World world;
    public static final ComponentKey<WatheExtendedWorldComponent> KEY =
            ComponentRegistry.getOrCreate(WatheExtended.id("mapvariables"), WatheExtendedWorldComponent.class);

    private Box lobbyArea = WatheExtendedServerConfig.DEFAULT_LOBBY_AREA;
    private MapVariablesWorldComponent.PosWithOrientation readyAreaSpawnPos =
            WatheExtendedServerConfig.DEFAULT_READY_AREA_SPAWN_POS;

    private final TeleportationSlots teleportationSlots = new TeleportationSlots();
    private final RoundState roundState = new RoundState();
    private final GameModeSelection gameMode = new GameModeSelection();
    private final MapEnvironmentSettings environment = new MapEnvironmentSettings();

    private boolean randomTeleportationEnabled;
    private boolean playerCollisionsEnabled;
    private boolean blockInteractionsProtected;
    private boolean itemBoundsCheckEnabled;
    private boolean forbiddenLoversEnabled;
    private int gameDurationMinutes = WatheExtendedServerConfig.MAP_DURATION.fallback();

    public WatheExtendedWorldComponent(World world) {
        this.world = world;
        this.randomTeleportationEnabled = WatheExtendedServerConfig.RTP_ENABLED.initialValue(world);
        this.playerCollisionsEnabled = WatheExtendedServerConfig.PLAYER_COLLISIONS.initialValue(world);
        this.blockInteractionsProtected = WatheExtendedServerConfig.BLOCK_PROTECTION.initialValue(world);
        this.itemBoundsCheckEnabled = WatheExtendedServerConfig.ITEM_BOUNDS_CHECK.initialValue(world);
        this.forbiddenLoversEnabled = WatheExtendedServerConfig.FORBIDDEN_LOVERS.initialValue(world);
    }

    private static MapVariablesWorldComponent.PosWithOrientation getPosWithOrientationFromNbt(NbtCompound tag, String name) {
        Vec3d pos = new Vec3d(
                tag.getDouble(name + "X"),
                tag.getDouble(name + "Y"),
                tag.getDouble(name + "Z")
        );

        return new MapVariablesWorldComponent.PosWithOrientation(
                pos,
                tag.getFloat(name + "Yaw"),
                tag.getFloat(name + "Pitch")
        );
    }

    private static void writePosWithOrientationToNbt(NbtCompound tag, MapVariablesWorldComponent.PosWithOrientation pos, String name) {
        tag.putDouble(name + "X", pos.pos.getX());
        tag.putDouble(name + "Y", pos.pos.getY());
        tag.putDouble(name + "Z", pos.pos.getZ());
        tag.putFloat(name + "Yaw", pos.yaw);
        tag.putFloat(name + "Pitch", pos.pitch);
    }

    public static void setTrainTime(ServerWorld world, String value) {
        MapEnvironmentSettings.setTrainTime(world, value);
    }

    public void markPlayerKilled(UUID uuid) {
        roundState.markPlayerKilled(uuid);
    }

    public boolean isPlayerKilled(UUID uuid) {
        return roundState.isPlayerKilled(uuid);
    }

    public boolean hasRoundDeathRecord() {
        return roundState.hasRoundDeathRecord();
    }

    public void clearKilledPlayersUUID(UUID uuid) {
        roundState.clearKilledPlayersUUID(uuid);
    }

    public void clearKilledPlayers() {
        roundState.clearKilledPlayers();
    }

    public void blockRevolverPickup(UUID uuid) {
        roundState.blockRevolverPickup(uuid);
    }

    public void unblockRevolverPickup(UUID uuid) {
        roundState.unblockRevolverPickup(uuid);
    }

    public boolean isRevolverPickupBlocked(UUID uuid) {
        return roundState.isRevolverPickupBlocked(uuid);
    }

    public void clearRevolverPickupBlocks() {
        roundState.clearRevolverPickupBlocks();
    }

    public void sync() {
        KEY.sync(this.world);
    }

    public String getGameTimeOfDay() {
        return environment.getGameTimeOfDay();
    }

    public void setGameTimeOfDay(String value) {
        environment.setGameTimeOfDay(value);
        sync();
    }

    public String getLobbyTimeOfDay() {
        return environment.getLobbyTimeOfDay();
    }

    public void setLobbyTimeOfDay(String value) {
        environment.setLobbyTimeOfDay(world, value);
        sync();
    }

    public boolean isGenericMapEffectEnabled() {
        return environment.isGenericMapEffectEnabled();
    }

    public void setGenericMapEffectEnabled(boolean enabled) {
        environment.setGenericMapEffectEnabled(enabled);
        sync();
    }

    public MapEffect getConfiguredGameMapEffect() {
        return environment.getConfiguredGameMapEffect();
    }

    public String getGameModeSelection() {
        return gameMode.getGameModeSelection();
    }

    public void setGameModeSelection(String value) {
        gameMode.setGameModeSelection(value);
        sync();
    }

    public int getGameDurationMinutes() {
        return gameDurationMinutes;
    }

    public void setGameDurationMinutes(int value) {
        gameDurationMinutes = Math.clamp(value, 1, 60);
        sync();
    }

    public int getConfiguredGameDurationTicks() {
        return GameConstants.getInTicks(gameDurationMinutes, 0);
    }

    public void setConfiguredGameMode(String value) {
        gameMode.setConfiguredGameMode(world, value);
        sync();
    }

    public void restoreModdedMurderDefault() {
        gameMode.restoreModdedMurderDefault(world);
        sync();
    }

    public void restoreSecretMurderMode() {
        gameMode.restoreSecretMurderMode(world);
    }

    public GameMode getGameModeForStart() {
        return gameMode.getGameModeForStart(world);
    }

    public boolean isVanilla() {
        return gameMode.isVanilla();
    }

    public MapVariablesWorldComponent.PosWithOrientation getReadyAreaSpawnPos() {
        return readyAreaSpawnPos;
    }

    public void setReadyAreaSpawnPos(MapVariablesWorldComponent.PosWithOrientation pos) {
        this.readyAreaSpawnPos = pos;
        this.sync();
    }

    public boolean isRtpEnabled() {
        return randomTeleportationEnabled;
    }

    public void setRtpEnabled(boolean enabled) {
        this.randomTeleportationEnabled = enabled;
        WatheExtendedServerConfig.RTP_ENABLED.file().save(enabled);
        this.sync();
    }

    public boolean isPlayerCollisionsEnabled() {
        return playerCollisionsEnabled;
    }

    public void setPlayerCollisionsEnabled(boolean enabled) {
        this.playerCollisionsEnabled = enabled;
        WatheExtendedServerConfig.PLAYER_COLLISIONS.file().save(enabled);
        this.sync();
    }

    public boolean isBlockInteractionsProtected() {
        return blockInteractionsProtected;
    }

    public void setBlockInteractionsProtected(boolean enabled) {
        this.blockInteractionsProtected = enabled;
        WatheExtendedServerConfig.BLOCK_PROTECTION.file().save(enabled);
        this.sync();
    }

    public boolean isItemBoundsCheckEnabled() {
        return itemBoundsCheckEnabled;
    }

    public void setItemBoundsCheckEnabled(boolean enabled) {
        this.itemBoundsCheckEnabled = enabled;
        WatheExtendedServerConfig.ITEM_BOUNDS_CHECK.file().save(enabled);
        this.sync();
    }

    public boolean isForbiddenLoversEnabled() {
        return forbiddenLoversEnabled;
    }

    public void setForbiddenLoversEnabled(boolean enabled) {
        this.forbiddenLoversEnabled = enabled;
        WatheExtendedServerConfig.FORBIDDEN_LOVERS.file().save(enabled);
        this.sync();
    }

    public int getStartingInnocents() {
        return roundState.getStartingInnocents();
    }

    public void setStartingInnocents(int count) {
        roundState.setStartingInnocents(count);
    }

    public long getGameStartWorldTime() {
        return roundState.getGameStartWorldTime();
    }

    public void setGameStartWorldTime(long time) {
        roundState.setGameStartWorldTime(time);
    }

    @NotNull
    public Box getLobbyArea() {
        return lobbyArea;
    }

    public void setLobbyArea(@NotNull Box area) {
        this.lobbyArea = area;
        this.sync();
    }

    public Map<Integer, TeleportationSlot> getTeleportationSlots() {
        return teleportationSlots.getTeleportationSlot();
    }

    public void setTeleportationSlots(Map<Integer, TeleportationSlot> slots) {
        teleportationSlots.setTeleportationSlot(slots);
        sync();
    }

    public int addTeleportationSlot(TeleportationSlot slot) {
        int id = teleportationSlots.addTeleportationSlot(slot);
        sync();
        return id;
    }

    public boolean removeTeleportationSlot(int id) {
        if (!teleportationSlots.removeTeleportationSlot(id)) return false;

        sync();
        return true;
    }

    public boolean editTeleportationSlot(int id, TeleportationSlot slot) {
        if (!teleportationSlots.editTeleportationSlot(id, slot)) return false;

        sync();
        return true;
    }

    @Override
    public void readFromNbt(@NotNull NbtCompound tag, RegistryWrapper.@NotNull WrapperLookup registryLookup) {
        if (tag.contains("readyAreaSpawnPosX")) {
            this.readyAreaSpawnPos = getPosWithOrientationFromNbt(tag, "readyAreaSpawnPos");
        } else {
            this.readyAreaSpawnPos = WatheExtendedServerConfig.DEFAULT_READY_AREA_SPAWN_POS;
        }

        this.randomTeleportationEnabled =
                tag.contains("randomTeleportationEnabled")
                        ? tag.getBoolean("randomTeleportationEnabled")
                        : WatheExtendedServerConfig.RTP_ENABLED.initialValue(world);
        this.playerCollisionsEnabled =
                tag.contains("playerCollisionsEnabled")
                        ? tag.getBoolean("playerCollisionsEnabled")
                        : WatheExtendedServerConfig.PLAYER_COLLISIONS.initialValue(world);
        this.blockInteractionsProtected =
                tag.contains("blockInteractionsProtected")
                        ? tag.getBoolean("blockInteractionsProtected")
                        : WatheExtendedServerConfig.BLOCK_PROTECTION.initialValue(world);
        this.itemBoundsCheckEnabled =
                tag.contains("itemBoundsCheckEnabled")
                        ? tag.getBoolean("itemBoundsCheckEnabled")
                        : WatheExtendedServerConfig.ITEM_BOUNDS_CHECK.initialValue(world);
        this.forbiddenLoversEnabled =
                tag.contains("forbiddenLoversEnabled")
                        ? tag.getBoolean("forbiddenLoversEnabled")
                        : WatheExtendedServerConfig.FORBIDDEN_LOVERS.initialValue(world);
        this.gameDurationMinutes =
                Math.clamp(tag.contains("gameDurationMinutes")
                        ? tag.getInt("gameDurationMinutes")
                        : WatheExtendedServerConfig.MAP_DURATION.fallback(), 1, 60);

        if (tag.contains("lobbyAreaMinX")) {
            this.lobbyArea = new Box(
                    tag.getDouble("lobbyAreaMinX"),
                    tag.getDouble("lobbyAreaMinY"),
                    tag.getDouble("lobbyAreaMinZ"),
                    tag.getDouble("lobbyAreaMaxX"),
                    tag.getDouble("lobbyAreaMaxY"),
                    tag.getDouble("lobbyAreaMaxZ"));
        } else {
            this.lobbyArea = WatheExtendedServerConfig.DEFAULT_LOBBY_AREA;
        }

        teleportationSlots.readFromNbt(tag);
        roundState.readFromNbt(tag);
        gameMode.readFromNbt(tag);
        environment.readFromNbt(tag);
    }

    @Override
    public void writeToNbt(@NotNull NbtCompound tag, RegistryWrapper.@NotNull WrapperLookup registryLookup) {
        writePosWithOrientationToNbt(tag, this.readyAreaSpawnPos, "readyAreaSpawnPos");

        tag.putBoolean("randomTeleportationEnabled", this.randomTeleportationEnabled);
        tag.putBoolean("playerCollisionsEnabled", this.playerCollisionsEnabled);
        tag.putBoolean("blockInteractionsProtected", this.blockInteractionsProtected);
        tag.putBoolean("itemBoundsCheckEnabled", this.itemBoundsCheckEnabled);
        tag.putBoolean("forbiddenLoversEnabled", this.forbiddenLoversEnabled);
        tag.putInt("gameDurationMinutes", this.gameDurationMinutes);

        tag.putDouble("lobbyAreaMinX", this.lobbyArea.minX);
        tag.putDouble("lobbyAreaMinY", this.lobbyArea.minY);
        tag.putDouble("lobbyAreaMinZ", this.lobbyArea.minZ);

        tag.putDouble("lobbyAreaMaxX", this.lobbyArea.maxX);
        tag.putDouble("lobbyAreaMaxY", this.lobbyArea.maxY);
        tag.putDouble("lobbyAreaMaxZ", this.lobbyArea.maxZ);

        teleportationSlots.writeToNbt(tag);
        roundState.writeToNbt(tag);
        gameMode.writeToNbt(tag);
        environment.writeToNbt(tag);
    }
}
