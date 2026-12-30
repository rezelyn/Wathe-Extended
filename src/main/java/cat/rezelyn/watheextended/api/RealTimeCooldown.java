package cat.rezelyn.watheextended.api;

import net.minecraft.item.Item;
import net.minecraft.server.network.ServerPlayerEntity;

public interface RealTimeCooldown {

    boolean watheextended$isCoolingDown(Item item, long leeway);

    static boolean isCoolingDown(ServerPlayerEntity player, Item item, long leeway) {
        return ((RealTimeCooldown) player.getItemCooldownManager()).watheextended$isCoolingDown(item, leeway);
    }
}
