package cat.rezelyn.watheextended.client.mixin.item.model;

import cat.rezelyn.watheextended.WatheExtendedServerConfig;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.doctor4t.wathe.cca.GameWorldComponent;
import dev.doctor4t.wathe.index.WatheItems;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.feature.HeldItemFeatureRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import org.agmas.noellesroles.ModItems;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = HeldItemFeatureRenderer.class, priority = 1100)
public abstract class MasterKeyVisibilityMixin {

    @WrapOperation(method = "render", at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/entity/LivingEntity;getMainHandStack()Lnet/minecraft/item/ItemStack;")
    )

    private ItemStack watheextended$disguiseMasterKey(LivingEntity entity,
                                                       Operation<ItemStack> original,
                                                       MatrixStack matrices,
                                                       VertexConsumerProvider vertexConsumers,
                                                       int light,
                                                       LivingEntity renderedEntity,
                                                       float limbAngle,
                                                       float limbDistance,
                                                       float tickDelta) {
        ItemStack stack = original.call(entity);
        if (!stack.isOf(ModItems.MASTER_KEY)) return stack;

        var game = GameWorldComponent.KEY.get(entity.getWorld());
        int roundPlayers = game.getRoles().size();
        if (roundPlayers < WatheExtendedServerConfig.NOELLESROLES_PLAYER_COUNT_TO_MAKE_CONDUCTER_KEY_VISIBLE.get()) {
            return WatheItems.LOCKPICK.getDefaultStack();
        }

        return stack;
    }
}
