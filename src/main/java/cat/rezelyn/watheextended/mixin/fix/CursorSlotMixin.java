package cat.rezelyn.watheextended.mixin.fix;

import cat.rezelyn.watheextended.WatheExtendedServerConfig;
import cat.rezelyn.watheextended.component.WatheExtendedWorldComponent;
import cat.rezelyn.watheextended.game.utils.ServingType;
import cat.rezelyn.watheextended.index.WatheExtendedItems;
import dev.doctor4t.wathe.cca.GameWorldComponent;
import dev.doctor4t.wathe.index.WatheItems;
import dev.doctor4t.wathe.index.tag.WatheItemTags;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * <b>Fix:</b> Prevents players from picking up multiple guns by standing on a grounded revolver
 * while holding another gun on their inventory cursor
 *
 * <p>Also blocks revolver pickups for players restricted by the {@code PREVENT_PICKUP} punishment
 * mode
 */
@Mixin(ItemEntity.class)
public class CursorSlotMixin {

    @Inject(method = "onPlayerCollision", at = @At("HEAD"), cancellable = true)
    private void watheextended$preventGunPickup(PlayerEntity player, CallbackInfo ci) {
        ItemStack groundStack = ((ItemEntity) (Object) this).getStack();
        ItemStack cursor = player.currentScreenHandler.getCursorStack();

        if (!cursor.isEmpty()
                && cursor.isOf(groundStack.getItem())
                && isManagedItem(groundStack)) {
            ci.cancel();
            return;
        }

        if (player.isCreative()) return;

        if (ServingType.wouldExceedLimit(player, groundStack)) {
            ci.cancel();
            return;
        }
        if (!groundStack.isIn(WatheItemTags.GUNS)) return;

        GameWorldComponent game;
        try {
            game = GameWorldComponent.KEY.get(player.getWorld());
        } catch (Throwable ignored) {
            return;
        }

        if (game == null || !game.isRunning()) return;

        if ("PREVENT_PICKUP".equals(WatheExtendedServerConfig.SHOOT_INNOCENT_PUNISHMENT_MODE.serverValue())
                && groundStack.isOf(WatheItems.REVOLVER)
                && WatheExtendedWorldComponent.KEY
                .get(player.getWorld())
                .isRevolverPickupBlocked(player.getUuid())) {
            ci.cancel();
            return;
        }

        if (!cursor.isEmpty() && cursor.isIn(WatheItemTags.GUNS)) {
            ci.cancel(); // shxnji guessed it
        }
    }

    @Unique
    private static boolean isManagedItem(ItemStack stack) {
        return stack.isOf(WatheExtendedItems.GUIDEBOOK)
                || stack.isOf(WatheExtendedItems.TELEPORT_TO_READY_AREA)
                || stack.isOf(WatheExtendedItems.TELEPORT_TO_SCENERY)
                || stack.isOf(WatheExtendedItems.COPY_POSITION)
                || stack.isOf(WatheExtendedItems.REMOVE_PLAYERS)
                || stack.isOf(WatheExtendedItems.ADD_PLAYERS);
    }
}
