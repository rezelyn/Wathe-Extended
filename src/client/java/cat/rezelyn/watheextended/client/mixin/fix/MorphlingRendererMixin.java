package cat.rezelyn.watheextended.client.mixin.fix;

import com.bawnorton.mixinsquared.TargetHandler;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

import java.util.UUID;

@Pseudo
@Mixin(value = PlayerEntityRenderer.class, priority = 1100)
abstract class MorphlingRendererMixin {

    @TargetHandler(mixin = "org.agmas.noellesroles.client.mixin.morphling.MorphlingRendererMixin", name = "applyModels")
    @WrapOperation(method = "@MixinSquared:Handler", at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/World;getPlayerByUuid(Ljava/util/UUID;)Lnet/minecraft/entity/player/PlayerEntity;")
    )

    private PlayerEntity watheextended$useRenderedModel(World world,
                                                         UUID disguiseId,
                                                         Operation<PlayerEntity> original,
                                                         @Local(argsOnly = true) AbstractClientPlayerEntity renderedPlayer) {
        PlayerEntity disguise = original.call(world, disguiseId);
        return disguise != null ? disguise : renderedPlayer;
    }

    @TargetHandler(mixin = "org.agmas.noellesroles.client.mixin.morphling.MorphlingRendererMixin", name = "renderMorphlingSkin")
    @WrapOperation(method = "@MixinSquared:Handler", at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/World;getPlayerByUuid(Ljava/util/UUID;)Lnet/minecraft/entity/player/PlayerEntity;")
    )

    private PlayerEntity watheextended$useRenderedSkin(World world,
                                                          UUID disguiseId,
                                                          Operation<PlayerEntity> original,
                                                          @Local(argsOnly = true) AbstractClientPlayerEntity renderedPlayer) {
        PlayerEntity disguise = original.call(world, disguiseId);
        return disguise != null ? disguise : renderedPlayer;
    }
}
