package cat.rezelyn.watheextended.client.mixin.item;

import cat.rezelyn.watheextended.WatheExtendedServerConfig;
import com.llamalad7.mixinextras.sugar.Local;
import dev.doctor4t.wathe.cca.GameWorldComponent;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import org.BsXinQin.kinswathe.KinsWatheItems;
import org.BsXinQin.kinswathe.KinsWatheRoles;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MinecraftClient.class)
public abstract class MedicalKitInputMixin {

    @Shadow
    public ClientPlayerEntity player;
    @Shadow
    public ClientPlayerInteractionManager interactionManager;

    @Inject(method = "doItemUse", at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/item/ItemStack;isItemEnabled(Lnet/minecraft/resource/featuretoggle/FeatureSet;)Z"),
            cancellable = true
    )

    private void watheextended$useKitOnSelf(CallbackInfo ci, @Local Hand hand, @Local ItemStack stack) {
        if (!stack.isOf(KinsWatheItems.MEDICAL_KIT)
                || !player.isSneaking()
                || !WatheExtendedServerConfig.KINSWATHE_PHYSICIAN_SELF_HEAL.clientValue()
                || !GameWorldComponent.KEY.get(player.getWorld()).isRole(player, KinsWatheRoles.PHYSICIAN)) {
            return;
        }

        ci.cancel();

        if (player.isAlive()
                && !player.isSpectator()
                && stack.isItemEnabled(player.getWorld().getEnabledFeatures())
                && !player.getItemCooldownManager().isCoolingDown(stack.getItem())) {
            interactionManager.interactItem(player, hand);
        }
    }
}
