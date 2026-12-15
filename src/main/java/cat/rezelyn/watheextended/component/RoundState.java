package cat.rezelyn.watheextended.component;

import net.minecraft.nbt.*;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public final class RoundState {

    private int startingInnocents;
    private boolean hasRoundDeathRecord = true;
    private final Set<UUID> killedPlayers = new HashSet<>();
    private final Set<UUID> revolverPickupBlockedPlayers = new HashSet<>();
    private long gameStartWorldTime = -1L;

    void markPlayerKilled(UUID uuid) {
        killedPlayers.add(uuid);
    }

    boolean isPlayerKilled(UUID uuid) {
        return killedPlayers.contains(uuid);
    }

    boolean hasRoundDeathRecord() {
        return hasRoundDeathRecord;
    }

    void clearKilledPlayersUUID(UUID uuid) {
        killedPlayers.remove(uuid);
    }

    void clearKilledPlayers() {
        killedPlayers.clear();
        hasRoundDeathRecord = true;
    }

    void blockRevolverPickup(UUID uuid) {
        revolverPickupBlockedPlayers.add(uuid);
    }

    void unblockRevolverPickup(UUID uuid) {
        revolverPickupBlockedPlayers.remove(uuid);
    }

    boolean isRevolverPickupBlocked(UUID uuid) {
        return revolverPickupBlockedPlayers.contains(uuid);
    }

    void clearRevolverPickupBlocks() {
        revolverPickupBlockedPlayers.clear();
    }

    int getStartingInnocents() {
        return startingInnocents;
    }

    void setStartingInnocents(int count) {
        startingInnocents = count;
    }

    long getGameStartWorldTime() {
        return gameStartWorldTime;
    }

    void setGameStartWorldTime(long time) {
        this.gameStartWorldTime = time;
    }

    void readFromNbt(NbtCompound tag) {
        gameStartWorldTime = tag.contains("gameStartWorldTime", NbtElement.LONG_TYPE)
                ? tag.getLong("gameStartWorldTime") : -1L;
        startingInnocents = tag.getInt("startingInnocents");
        killedPlayers.clear();
        hasRoundDeathRecord = tag.contains("killedPlayers", NbtElement.LIST_TYPE);

        for (var uuid : tag.getList("killedPlayers", NbtElement.INT_ARRAY_TYPE)) {
            killedPlayers.add(NbtHelper.toUuid(uuid));
        }

        this.revolverPickupBlockedPlayers.clear();
        if (tag.contains("revolverPickupBlockedPlayers")) {
            NbtList list = tag.getList("revolverPickupBlockedPlayers", NbtElement.STRING_TYPE);
            for (int i = 0; i < list.size(); i++) {
                try {
                    this.revolverPickupBlockedPlayers.add(UUID.fromString(list.getString(i)));
                } catch (IllegalArgumentException ignored) {
                }
            }
        }
    }

    void writeToNbt(NbtCompound tag) {
        tag.putLong("gameStartWorldTime", gameStartWorldTime);
        tag.putInt("startingInnocents", startingInnocents);
        if (hasRoundDeathRecord) {
            NbtList deaths = new NbtList();
            for (UUID uuid : killedPlayers) deaths.add(NbtHelper.fromUuid(uuid));
            tag.put("killedPlayers", deaths);
        }

        NbtList blockedPlayers = new NbtList();
        for (UUID uuid : this.revolverPickupBlockedPlayers) {
            blockedPlayers.add(NbtString.of(uuid.toString()));
        }

        tag.put("revolverPickupBlockedPlayers", blockedPlayers);
    }
}
