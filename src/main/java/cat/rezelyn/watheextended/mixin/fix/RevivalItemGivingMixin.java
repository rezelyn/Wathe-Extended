package cat.rezelyn.watheextended.mixin.fix;

import cat.rezelyn.watheextended.component.WatheExtendedWorldComponent;
import dev.doctor4t.wathe.api.Role;
import dev.doctor4t.wathe.cca.GameWorldComponent;
import dev.doctor4t.wathe.entity.PlayerBodyEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.world.World;
import org.agmas.harpymodloader.events.ModdedRoleAssigned;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pro.fazeclan.river.stupid_express.role.necromancer.RevivalSelectionHandler;

/**
 * <b>Fix:</b> Players revived by the Necromancer not receiving their role-specific items
 *
 * <p>Fires {@link ModdedRoleAssigned} for the revived player after a successful revival so their
 * role starting items are given
 */
@Mixin(value = RevivalSelectionHandler.class, remap = false)
public class RevivalItemGivingMixin {

    @Inject(method = "lambda$init$0", at = @At("RETURN"), remap = false)
    private static void watheextended$giveRevivalRoleItems(PlayerEntity player,
                                                           World level,
                                                           Hand interactionHand,
                                                           Entity entity,
                                                           EntityHitResult entityHitResult,
                                                           CallbackInfoReturnable<ActionResult> cir) {
        if (cir.getReturnValue() != ActionResult.CONSUME) return;
        if (!(entity instanceof PlayerBodyEntity body)) return;
        if (!(level instanceof ServerWorld serverWorld)) return;

        PlayerEntity revivedPlayer = serverWorld.getPlayerByUuid(body.getPlayerUuid());
        if (revivedPlayer == null) return;
        WatheExtendedWorldComponent.KEY.get(serverWorld).clearKilledPlayersUUID(revivedPlayer.getUuid());

        GameWorldComponent role = GameWorldComponent.KEY.get(level);
        Role assignedRole = role.getRole(revivedPlayer);
        if (assignedRole == null) return;

        ModdedRoleAssigned.EVENT.invoker().assignModdedRole(revivedPlayer, assignedRole);
    }
}
