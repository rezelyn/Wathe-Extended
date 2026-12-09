package cat.rezelyn.watheextended.client.mixin.item.model;

import cat.rezelyn.watheextended.WatheExtendedServerConfig;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.doctor4t.wathe.index.WatheItems;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.feature.HeldItemFeatureRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import org.BsXinQin.kinswathe.KinsWatheItems;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(HeldItemFeatureRenderer.class)
public abstract class MedicalKitVisibilityMixin {

    @WrapOperation(method = "render", at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/entity/LivingEntity;getMainHandStack()Lnet/minecraft/item/ItemStack;")
    )

    private ItemStack watheextended$disguiseMedicalKit(LivingEntity entity,
                                                       Operation<ItemStack> original,
                                                       MatrixStack matrices,
                                                       VertexConsumerProvider vertexConsumers,
                                                       int light,
                                                       LivingEntity renderedEntity,
                                                       float limbAngle,
                                                       float limbDistance,
                                                       float tickDelta) {
        ItemStack stack = original.call(entity);
        if (!stack.isOf(KinsWatheItems.MEDICAL_KIT)) return stack;

        long livingPlayers = entity
                .getWorld()
                .getPlayers()
                .stream()
                .filter(PlayerEntity::isAlive)
                .filter(player -> !player.isSpectator())
                .count();
        if (livingPlayers < WatheExtendedServerConfig.MEDICAL_KIT_VISIBLE_PLAYER_COUNT.clientValue()) {
            return WatheItems.LOCKPICK.getDefaultStack();
        }

        return stack;
    }
}
