package cat.rezelyn.watheextended.mixin.game.item;

import cat.rezelyn.watheextended.game.MeleeHit;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import org.BsXinQin.kinswathe.KinsWatheItems;
import org.BsXinQin.kinswathe.packet.items.HuntingKnifeC2SPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Same as {@link KnifeStabMixin} for the <i>Hunting Knife</i>, without cooldown check
 */
@Mixin(HuntingKnifeC2SPacket.Receiver.class)
public abstract class HuntingKnifeStabMixin {

    @WrapOperation(method = "receive(Lorg/BsXinQin/kinswathe/packet/items/HuntingKnifeC2SPacket;Lnet/fabricmc/fabric/api/networking/v1/ServerPlayNetworking$Context;)V", at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/entity/player/PlayerEntity;distanceTo(Lnet/minecraft/entity/Entity;)F")
    )

    private float watheextended$checkStab(PlayerEntity target, Entity attacker, Operation<Float> original) {
        return MeleeHit.isValid(attacker, target, KinsWatheItems.HUNTING_KNIFE) ? 0f : Float.MAX_VALUE;
    }
}
