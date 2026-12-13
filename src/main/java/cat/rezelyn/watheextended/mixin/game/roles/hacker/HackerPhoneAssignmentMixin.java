package cat.rezelyn.watheextended.mixin.game.roles.hacker;

import cat.rezelyn.watheextended.api.AssignedRole;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import org.BsXinQin.kinswathe.KinsWatheItems;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(targets = "org.BsXinQin.kinswathe.KinsWatheRoles", remap = false)
public abstract class HackerPhoneAssignmentMixin {

    @Redirect(method = "lambda$setDefaultEvents$1", at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/server/network/ServerPlayerEntity;giveItemStack(Lnet/minecraft/item/ItemStack;)Z",
            remap = true)
    )

    private static boolean watheextended$avoidDuplicateHackerPhone(ServerPlayerEntity recipient, ItemStack stack) {
        if (stack.isOf(KinsWatheItems.PHONE)) {
            if (AssignedRole.hasRole(recipient, "noellesroles:vulture")) {
                for (int slot = 0; slot < recipient.getInventory().size(); slot++) {
                    if (recipient.getInventory().getStack(slot).isOf(KinsWatheItems.PHONE)) return false;
                }
                return recipient.giveItemStack(stack);
            }

            for (int slot = 0; slot < recipient.getInventory().size(); slot++) {
                if (recipient.getInventory().getStack(slot).isOf(KinsWatheItems.PHONE)) return false;
            }
        }

        return recipient.giveItemStack(stack);
    }
}
