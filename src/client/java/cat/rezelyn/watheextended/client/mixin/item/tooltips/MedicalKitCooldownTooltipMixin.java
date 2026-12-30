package cat.rezelyn.watheextended.client.mixin.item.tooltips;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.entity.player.ItemCooldownManager;
import net.minecraft.item.Item;
import org.BsXinQin.kinswathe.KinsWatheItems;
import org.BsXinQin.kinswathe.client.items.ItemToolTip;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ItemToolTip.class)
public abstract class MedicalKitCooldownTooltipMixin {

    @ModifyExpressionValue(method = "addCooldowntip", at = @At(
            value = "INVOKE",
            target = "Lorg/BsXinQin/kinswathe/client/items/ItemToolTip;getItemCooldownTicks(Lnet/minecraft/item/Item;)I")
    )

    private static int watheextended$activeMedicalKitDuration(int presetTicks,
                                                              @Local(argsOnly = true) Item item,
                                                              @Local ItemCooldownManager cooldowns) {
        if (item != KinsWatheItems.MEDICAL_KIT) {
            return presetTicks;
        }

        var entry = ((ItemCooldownManagerAccessor) cooldowns).watheextended$getCooldownEntries().get(item);
        return entry == null ? presetTicks : entry.watheextended$getEndTick() - entry.watheextended$getStartTick();
    }
}
