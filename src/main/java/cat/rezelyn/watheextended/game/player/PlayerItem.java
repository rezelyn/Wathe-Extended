package cat.rezelyn.watheextended.game.player;

import cat.rezelyn.watheextended.api.GameStatus;
import cat.rezelyn.watheextended.api.MapVariables;
import cat.rezelyn.watheextended.index.WatheExtendedItems;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Box;

import java.util.Set;

public final class PlayerItem {
    private static final Set<Item> OPERATOR_ITEMS = Set.of(WatheExtendedItems.COPY_POSITION,
            WatheExtendedItems.TELEPORT_TO_SCENERY, WatheExtendedItems.ADD_PLAYERS, WatheExtendedItems.REMOVE_PLAYERS);

    private PlayerItem() {
    }

    private static void giveItem(Item item, int hotbarSlot, ServerPlayerEntity player) {
        for (int i = 0; i < player.getInventory().size(); i++) {
            if (player.getInventory().getStack(i).isOf(item)) return;
        }

        ItemStack cursor = player.currentScreenHandler.getCursorStack();
        if (cursor.isOf(item)) return;

        var inventory = player.getInventory();
        ItemStack displaced = inventory.getStack(hotbarSlot);
        inventory.setStack(hotbarSlot, new ItemStack(item));
        if (displaced.isEmpty()) return;

        int emptySlot = -1;
        for (int i = 0; i < inventory.main.size(); i++) {
            var stack = inventory.getStack(i);
            if (stack.isEmpty()) {
                if (emptySlot < 0) emptySlot = i;
            } else if (ItemStack.areItemsAndComponentsEqual(stack, displaced)) {
                int space = inventory.getMaxCount(stack) - stack.getCount();
                if (space <= 0) continue;
                int moved = Math.min(space, displaced.getCount());
                stack.increment(moved);
                displaced.decrement(moved);
                if (displaced.isEmpty()) return;
            }
        }
        if (emptySlot >= 0) inventory.setStack(emptySlot, displaced);
        else player.dropItem(displaced, true);
    }

    public static void removeItem(Item item, ServerPlayerEntity player) {
        for (int i = 0; i < player.getInventory().size(); i++) {
            if (player.getInventory().getStack(i).isOf(item)) {
                player.getInventory().setStack(i, ItemStack.EMPTY);
            }
        }
    }

    public static void applyItemState(ServerPlayerEntity player, ServerWorld world) {
        boolean gameRunning = GameStatus.State(world);
        boolean isCreativeOp = !gameRunning && player.isCreative() && player.hasPermissionLevel(2);
        Box readyArea = gameRunning ? null : MapVariables.getReadyArea(world);
        boolean needsReadyItem = !gameRunning && (readyArea == null || !readyArea.contains(player.getPos()));
        var inventory = player.getInventory();
        if (!isCreativeOp || !needsReadyItem) {
            for (int i = 0; i < inventory.size(); i++) {
                Item item = inventory.getStack(i).getItem();
                if ((!isCreativeOp && OPERATOR_ITEMS.contains(item))
                        || (!needsReadyItem && item == WatheExtendedItems.TELEPORT_TO_READY_AREA)) {
                    inventory.setStack(i, ItemStack.EMPTY);
                }
            }
        }

        giveItem(WatheExtendedItems.GUIDEBOOK, 0, player);
        if (isCreativeOp) {
            giveItem(WatheExtendedItems.ADD_PLAYERS, 5, player);
            giveItem(WatheExtendedItems.REMOVE_PLAYERS, 6, player);
            giveItem(WatheExtendedItems.COPY_POSITION, 7, player);
            giveItem(WatheExtendedItems.TELEPORT_TO_SCENERY, 8, player);
        }
        if (needsReadyItem) giveItem(WatheExtendedItems.TELEPORT_TO_READY_AREA, 1, player);
    }

    public static void tick(ServerWorld world) {
        for (PlayerEntity player : world.getPlayers()) {
            if (player instanceof ServerPlayerEntity serverPlayer) {
                applyItemState(serverPlayer, world);
            }
        }
    }
}
