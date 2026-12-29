package cat.rezelyn.watheextended.mixin.game.item;

import cat.rezelyn.watheextended.api.SoundPlayer;
import dev.doctor4t.wathe.network.KnifeStabPayload;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.sound.SoundEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(KnifeStabPayload.Receiver.class)
public abstract class KnifeStabSoundMixin {

    @Redirect(method = "receive(Ldev/doctor4t/wathe/network/KnifeStabPayload;Lnet/fabricmc/fabric/api/networking/v1/ServerPlayNetworking$Context;)V", at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/entity/player/PlayerEntity;playSound(Lnet/minecraft/sound/SoundEvent;FF)V")
    )

    private void watheextended$playStabSound(PlayerEntity target, SoundEvent sound, float volume, float pitch) {
        SoundPlayer.atEntity(target, sound, volume, pitch);
    }
}
