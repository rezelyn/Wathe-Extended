package cat.rezelyn.watheextended.mixin.game.item;

import cat.rezelyn.watheextended.api.SoundPlayer;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.sound.SoundEvent;
import org.BsXinQin.kinswathe.packet.items.HuntingKnifeC2SPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(HuntingKnifeC2SPacket.Receiver.class)
public abstract class HuntingKnifeStabSoundMixin {

    @Redirect(method = "receive(Lorg/BsXinQin/kinswathe/packet/items/HuntingKnifeC2SPacket;Lnet/fabricmc/fabric/api/networking/v1/ServerPlayNetworking$Context;)V", at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/entity/player/PlayerEntity;playSound(Lnet/minecraft/sound/SoundEvent;FF)V"),
            require = 1
    )

    private void watheextended$playStabSound(PlayerEntity target, SoundEvent sound, float volume, float pitch) {
        SoundPlayer.atEntity(target, sound, volume, pitch);
    }
}
