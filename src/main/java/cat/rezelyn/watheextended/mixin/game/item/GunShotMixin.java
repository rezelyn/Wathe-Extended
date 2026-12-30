package cat.rezelyn.watheextended.mixin.game.item;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import dev.doctor4t.wathe.game.GameFunctions;
import dev.doctor4t.wathe.index.WatheItems;
import dev.doctor4t.wathe.network.GunShootPayload;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Predicate;

@Mixin(GunShootPayload.Receiver.class)
public abstract class GunShotMixin {

    @Inject(method = "receive(Ldev/doctor4t/wathe/network/GunShootPayload;Lnet/fabricmc/fabric/api/networking/v1/ServerPlayNetworking$Context;)V",
            at = @At("HEAD"),
            cancellable = true
    )

    private void watheextended$ignoreDeadShooter(GunShootPayload payload, ServerPlayNetworking.Context context, CallbackInfo ci) {
        ServerPlayerEntity shooter = context.player();
        if (shooter.isSpectator() || !shooter.isAlive()) ci.cancel();
    }

    @WrapOperation(method = "receive(Ldev/doctor4t/wathe/network/GunShootPayload;Lnet/fabricmc/fabric/api/networking/v1/ServerPlayNetworking$Context;)V", at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/entity/player/PlayerEntity;distanceTo(Lnet/minecraft/entity/Entity;)F")
    )

    private float watheextended$missDeadTarget(PlayerEntity target, Entity shooter, Operation<Float> original) {
        return GameFunctions.isPlayerAliveAndSurvival(target) ? original.call(target, shooter) : Float.MAX_VALUE;
    }

    @WrapOperation(method = "lambda$receive$2", at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/entity/player/PlayerInventory;contains(Ljava/util/function/Predicate;)Z")
    )

    private static boolean watheextended$findRevolver(PlayerInventory inventory,
                                                      Predicate<ItemStack> isGun,
                                                      Operation<Boolean> original,
                                                      @Share("revolver") LocalRef<ItemStack> revolver) {
        for (int slot = 0; slot < inventory.size(); slot++) {
            ItemStack stack = inventory.getStack(slot);
            if (stack.isOf(WatheItems.REVOLVER)) {
                revolver.set(stack.copyWithCount(1));
                return true;
            }
        }
        return false;
    }

    @ModifyExpressionValue(method = "lambda$receive$2", at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/item/Item;getDefaultStack()Lnet/minecraft/item/ItemStack;")
    )

    private static ItemStack watheextended$dropOwnRevolver(ItemStack original, @Share("revolver") LocalRef<ItemStack> revolver) {
        return revolver.get();
    }
}
