package cat.rezelyn.watheextended.mixin.game.item;

import cat.rezelyn.watheextended.api.SoundPlayer;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.sound.SoundEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(targets = "org.aussiebox.starexpress.item.custom.TapeItem")
public abstract class TapeSoundMixin {

    @Redirect(method = "useOnEntity", at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/entity/player/PlayerEntity;playSound(Lnet/minecraft/sound/SoundEvent;FF)V")
    )

    private void watheextended$playAtTarget(PlayerEntity user,
                                            SoundEvent sound,
                                            float volume,
                                            float pitch,
                                            @Local(argsOnly = true) LivingEntity target) {
        SoundPlayer.atEntity(target, sound, SoundPlayer.TAPE_VOLUME, 1.0f);
    }
}
