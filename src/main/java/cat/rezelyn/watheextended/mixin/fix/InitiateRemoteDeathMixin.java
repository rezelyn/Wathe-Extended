package cat.rezelyn.watheextended.mixin.fix;

import dev.doctor4t.wathe.cca.GameWorldComponent;
import cat.rezelyn.watheextended.game.RoleWelcomeAnnouncement;
import dev.doctor4t.wathe.game.GameFunctions;
import dev.doctor4t.wathe.index.WatheItems;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import org.agmas.harpymodloader.events.ModdedRoleAssigned;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pro.fazeclan.river.stupid_express.constants.SERoles;

import java.util.List;

/**
 * <b>Fix:</b> Ensures the other Initiate converts to an Amnesiac when an Initiate is killed by
 * anyone other than another Initiate <i>(e.g. a non-Initiate killer or natural death)</i>
 *
 * <p>Kills made by an Initiate are still left to Stupid Express to handle. On a self-kill, the
 * victim is converted too
 */
@Mixin(value = GameFunctions.class, priority = 800)
public class InitiateRemoteDeathMixin {

    @Inject(method = "killPlayer(Lnet/minecraft/entity/player/PlayerEntity;ZLnet/minecraft/entity/player/PlayerEntity;Lnet/minecraft/util/Identifier;)V",
            at = @At("HEAD")
    )

    private static void watheextended$convertInitiatePartner(PlayerEntity victim,
                                                             boolean spawnBody,
                                                             @Nullable PlayerEntity killer,
                                                             Identifier deathReason,
                                                             CallbackInfo ci) {
        if (!(victim instanceof ServerPlayerEntity serverVictim)) return;

        ServerWorld world = serverVictim.getServerWorld();
        GameWorldComponent game;
        try {
            game = GameWorldComponent.KEY.get(world);
        } catch (Throwable ignored) {
            return;
        }

        if (!game.isRunning() || !game.isRole(victim, SERoles.INITIATE)) return;

        boolean selfKill = killer == null || killer.getUuid().equals(victim.getUuid());
        // If killed by another Initiate (not self), let Stupid Express handle the conversion
        boolean killedByInitiate = !selfKill && game.isRole(killer, SERoles.INITIATE);
        if (killedByInitiate) return;

        List<ServerPlayerEntity> others = world.getPlayers(
                player -> game.isRole(player, SERoles.INITIATE) && !player.getUuid().equals(victim.getUuid()));
        for (ServerPlayerEntity player : others) {
            convertToAmnesiac(player, game);
        }

        if (selfKill) {
            convertToAmnesiac(serverVictim, game, false);
        }

        game.sync();
    }

    @Unique
    private static void convertToAmnesiac(ServerPlayerEntity player, GameWorldComponent game) {
        convertToAmnesiac(player, game, true);
    }

    @Unique
    private static void convertToAmnesiac(ServerPlayerEntity player, GameWorldComponent game, boolean announce) {
        var inventory = player.getInventory();
        for (int slot = 0; slot < inventory.size(); slot++) {
            if (inventory.getStack(slot).isOf(WatheItems.KNIFE)) {
                inventory.removeStack(slot, 1);
                break;
            }
        }
        game.addRole(player, SERoles.AMNESIAC);
        ModdedRoleAssigned.EVENT.invoker().assignModdedRole(player, SERoles.AMNESIAC);

        if (!announce || !player.isAlive()) return;

        RoleWelcomeAnnouncement.sendForAssignedRole(player, game);
    }
}
