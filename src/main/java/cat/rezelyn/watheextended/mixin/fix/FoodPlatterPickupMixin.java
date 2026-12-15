package cat.rezelyn.watheextended.mixin.fix;

import cat.rezelyn.watheextended.game.utils.ServingType;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import dev.doctor4t.wathe.block.FoodPlatterBlock;
import dev.doctor4t.wathe.block_entity.BeveragePlateBlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(FoodPlatterBlock.class)
public class FoodPlatterPickupMixin {

    @ModifyExpressionValue(method = "onUse", at = @At(
            value = "INVOKE",
            target = "Ljava/util/List;isEmpty()Z",
            remap = false)
    )

    private boolean watheExtended$checkServingLimit(boolean empty,
                                                    @Local(argsOnly = true) PlayerEntity player,
                                                    @Local BeveragePlateBlockEntity plate) {
        return empty || ServingType.forPlate(plate.isDrink()).isCarriedBy(player);
    }

    @ModifyExpressionValue(method = "onUse", at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/item/ItemStack;copy()Lnet/minecraft/item/ItemStack;")
    )

    private ItemStack watheExtended$markServing(ItemStack serving, @Local BeveragePlateBlockEntity plate) {
        ServingType.forPlate(plate.isDrink()).mark(serving);
        return serving;
    }
}
