package cat.rezelyn.watheextended.client.mixin.item;

import dev.doctor4t.wathe.index.WatheItems;
import dev.doctor4t.wathe.network.GunDropPayload;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import java.util.function.Predicate;

@Mixin(GunDropPayload.Receiver.class)
public abstract class GunDropMixin {

    @ModifyArg(method = "receive(Ldev/doctor4t/wathe/network/GunDropPayload;Lnet/fabricmc/fabric/api/client/networking/v1/ClientPlayNetworking$Context;)V", at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/entity/player/PlayerInventory;remove(Ljava/util/function/Predicate;ILnet/minecraft/inventory/Inventory;)I"),
            index = 0
    )

    private Predicate<ItemStack> watheextended$onlyRemoveRevolver(Predicate<ItemStack> isGun) {
        return stack -> stack.isOf(WatheItems.REVOLVER);
    }
}
