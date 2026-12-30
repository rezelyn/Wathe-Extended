package cat.rezelyn.watheextended.mixin.game.item;

import cat.rezelyn.watheextended.api.RealTimeCooldown;
import cat.rezelyn.watheextended.game.MeleeHit;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.doctor4t.wathe.index.WatheItems;
import dev.doctor4t.wathe.network.KnifeStabPayload;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(KnifeStabPayload.Receiver.class)
public abstract class KnifeStabMixin {

    @WrapOperation(method = "receive(Ldev/doctor4t/wathe/network/KnifeStabPayload;Lnet/fabricmc/fabric/api/networking/v1/ServerPlayNetworking$Context;)V", at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/entity/player/PlayerEntity;distanceTo(Lnet/minecraft/entity/Entity;)F")
    )

    private float watheextended$checkStab(PlayerEntity target, Entity attacker, Operation<Float> original) {
        boolean valid = MeleeHit.isValid(attacker, target, WatheItems.KNIFE)
                && !RealTimeCooldown.isCoolingDown((ServerPlayerEntity) attacker, WatheItems.KNIFE, MeleeHit.COOLDOWN);

        // over 3 blocks = ignored
        return valid ? 0f : Float.MAX_VALUE;
    }
}
