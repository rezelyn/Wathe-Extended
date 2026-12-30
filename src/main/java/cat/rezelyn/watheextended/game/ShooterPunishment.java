package cat.rezelyn.watheextended.game;

import cat.rezelyn.watheextended.component.WatheExtendedWorldComponent;
import cat.rezelyn.watheextended.game.roles.cook.CookPan;
import cat.rezelyn.watheextended.network.ServerNetworking.isLoaded;
import dev.doctor4t.wathe.cca.PlayerMoodComponent;
import dev.doctor4t.wathe.cca.PlayerVariablesComponent;
import dev.doctor4t.wathe.game.GameConstants;
import dev.doctor4t.wathe.game.GameFunctions;
import dev.doctor4t.wathe.index.WatheItems;
import dev.doctor4t.wathe.network.GunDropPayload;
import dev.doctor4t.wathe.util.Scheduler;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import org.agmas.noellesroles.bartender.BartenderPlayerComponent;

public final class ShooterPunishment {

    private ShooterPunishment() {
    }

    private static void dropAndBlockRevolver(ServerPlayerEntity shooter, boolean permanentBlock) {
        ItemStack revolverStack = ItemStack.EMPTY;
        for (int slot = 0; slot < shooter.getInventory().size(); slot++) {
            ItemStack stack = shooter.getInventory().getStack(slot);
            if (stack.isOf(WatheItems.REVOLVER)) {
                revolverStack = stack.copy();
                shooter.getInventory().removeOne(stack);
                break;
            }
        }

        if (!revolverStack.isEmpty()) {
            shooter.dropItem(revolverStack, false, true);
        }

        ServerPlayNetworking.send(shooter, new GunDropPayload());
        PlayerMoodComponent.KEY.get(shooter).setMood(0);

        WatheExtendedWorldComponent component = WatheExtendedWorldComponent.KEY.get(shooter.getWorld());
        component.blockRevolverPickup(shooter.getUuid());
        if (!permanentBlock) {
            Scheduler.schedule(() -> component.unblockRevolverPickup(shooter.getUuid()), 200);
        }
    }

    public static boolean shouldBlock(PlayerEntity target) {
        return CookPan.canBlockShot(target) || (isLoaded.NoellesRoles && BartenderPlayerComponent.KEY.get(target).armor > 0);
    }

    public static void punish(ServerPlayerEntity shooter, boolean permanentBlock) {
        dropAndBlockRevolver(shooter, permanentBlock);
        if (!permanentBlock) {
            GameFunctions.killPlayer(shooter, true, shooter, GameConstants.DeathReasons.GUN);
            PlayerVariablesComponent.KEY.get(shooter).setInnocentKills(0);
        }
    }
}
