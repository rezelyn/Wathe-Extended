package cat.rezelyn.watheextended.mixin.game.roles.dreamer;

import cat.rezelyn.watheextended.api.SoundPlayer;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import org.BsXinQin.kinswathe.roles.dreamer.DreamerComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(DreamerComponent.class)
public abstract class DreamerArrivalSoundMixin {

    @Redirect(method = "teleportToDreamer", at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/entity/player/PlayerEntity;playSoundToPlayer(Lnet/minecraft/sound/SoundEvent;Lnet/minecraft/sound/SoundCategory;FF)V"),
            require = 1
    )

    private void watheextended$playArrivalSound(PlayerEntity dreamer,
                                                SoundEvent sound,
                                                SoundCategory category,
                                                float volume,
                                                float pitch) {
        SoundPlayer.atEntity(dreamer, sound, category, volume, pitch);
    }
}
