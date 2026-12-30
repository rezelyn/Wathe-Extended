package cat.rezelyn.watheextended.game.roles.awesomebinglus;

import dev.doctor4t.wathe.cca.GameWorldComponent;
import dev.doctor4t.wathe.index.WatheItems;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.World;

import java.util.UUID;

public final class AwesomeBinglusNote {

    private AwesomeBinglusNote() {
    }

    public static void applyOnGameStart(World world, GameWorldComponent gameWorldComponent) {
        if (!(world instanceof ServerWorld server)) return;

        try {
            for (UUID uuid : gameWorldComponent.getAllWithRole(org.agmas.noellesroles.Noellesroles.AWESOME_BINGLUS)) {
                PlayerEntity player = server.getPlayerByUuid(uuid);
                if (!(player instanceof ServerPlayerEntity p)) continue;

                for (int item = 0; item < p.getInventory().size(); item++) {
                    if (p.getInventory().getStack(item).isOf(WatheItems.NOTE)) {
                        p.getInventory().setStack(item, ItemStack.EMPTY);
                    }
                }
                p.getInventory().insertStack(new ItemStack(WatheItems.NOTE, 4));
            }
        } catch (Throwable ignored) {
        }
    }
}
