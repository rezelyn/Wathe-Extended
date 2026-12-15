package cat.rezelyn.watheextended.component;

import cat.rezelyn.watheextended.game.utils.TeleportationSlot;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public final class TeleportationSlots {

    private final Map<Integer, TeleportationSlot> teleportationSlots = new LinkedHashMap<>();
    private int nextSlotId = 1;

    Map<Integer, TeleportationSlot> getTeleportationSlot() {
        return Collections.unmodifiableMap(teleportationSlots);
    }

    void setTeleportationSlot(Map<Integer, TeleportationSlot> slots) {
        this.teleportationSlots.clear();
        this.teleportationSlots.putAll(slots);
        updateNextSlotId();
    }

    int addTeleportationSlot(TeleportationSlot slot) {
        while (teleportationSlots.containsKey(nextSlotId)) nextSlotId = successor(nextSlotId);
        int id = nextSlotId;
        nextSlotId = successor(id);
        this.teleportationSlots.put(id, slot);
        return id;
    }

    boolean removeTeleportationSlot(int id) {
        if (!teleportationSlots.containsKey(id)) return false;

        teleportationSlots.remove(id);
        return true;
    }

    boolean editTeleportationSlot(int id, TeleportationSlot slot) {
        if (!teleportationSlots.containsKey(id)) return false;

        teleportationSlots.put(id, slot);
        return true;
    }

    private void updateNextSlotId() {
        nextSlotId = teleportationSlots.isEmpty() ? 1 : successor(Collections.max(teleportationSlots.keySet()));
    }

    private static int successor(int id) {
        return id == Integer.MAX_VALUE ? 1 : id + 1;
    }

    void readFromNbt(NbtCompound tag) {
        this.teleportationSlots.clear();

        if (tag.contains("teleportationSlots")) {
            NbtList list = tag.getList("teleportationSlots", NbtCompound.COMPOUND_TYPE);
            for (int i = 0; i < list.size(); i++) {
                NbtCompound entry = list.getCompound(i);
                if (!entry.contains("id")) continue;
                int id = entry.getInt("id");

                this.teleportationSlots.put(id, TeleportationSlot.fromNbt(entry));
            }
        }

        updateNextSlotId();
    }

    void writeToNbt(NbtCompound tag) {
        NbtList list = new NbtList();
        for (Map.Entry<Integer, TeleportationSlot> entry : this.teleportationSlots.entrySet()) {
            NbtCompound slotTag = entry.getValue().toNbt();
            slotTag.putInt("id", entry.getKey());
            list.add(slotTag);
        }

        tag.put("teleportationSlots", list);
    }
}
