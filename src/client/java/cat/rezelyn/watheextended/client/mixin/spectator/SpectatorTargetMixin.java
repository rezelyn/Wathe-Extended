package cat.rezelyn.watheextended.client.mixin.spectator;

import cat.rezelyn.watheextended.client.api.SpectatorClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.ProjectileUtil;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.function.Predicate;

@Mixin(ProjectileUtil.class)
public class SpectatorTargetMixin {

    @ModifyVariable(
            method = "getCollision(Lnet/minecraft/entity/Entity;Ljava/util/function/Predicate;D)Lnet/minecraft/util/hit/HitResult;",
            at = @At("HEAD"),
            argsOnly = true
    )

    private static Predicate<Entity> watheextended$skipHiddenSpectators(Predicate<Entity> predicate, Entity viewer) {
        if (!(viewer instanceof ClientPlayerEntity)) return predicate;
        return predicate.and(entity -> !SpectatorClient.isHidden(entity));
    }
}
