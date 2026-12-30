package cat.rezelyn.watheextended.mixin.game.item;

import cat.rezelyn.watheextended.api.SoundPlayer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(targets = "org.BsXinQin.kinswathe.entities.CaptureDeviceEntity")
public abstract class CaptureDeviceSoundMixin {

    @Redirect(method = "tick", at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/World;playSound(Lnet/minecraft/entity/player/PlayerEntity;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/sound/SoundEvent;Lnet/minecraft/sound/SoundCategory;FF)V")
    )

    private void watheextended$playTriggerSound(World world,
                                                PlayerEntity except,
                                                BlockPos pos,
                                                SoundEvent sound,
                                                SoundCategory category,
                                                float volume,
                                                float pitch) {
        SoundPlayer.atEntity((Entity) (Object) this, sound, category, SoundPlayer.TRAP_VOLUME, pitch);
    }

    @Redirect(method = "tick", at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/entity/player/PlayerEntity;playSoundToPlayer(Lnet/minecraft/sound/SoundEvent;Lnet/minecraft/sound/SoundCategory;FF)V")
    )

    private void watheextended$playCaptureChime(PlayerEntity owner,
                                                SoundEvent sound,
                                                SoundCategory category,
                                                float volume,
                                                float pitch) {
        SoundPlayer.atEntity((Entity) (Object) this, sound, category, SoundPlayer.TRAP_VOLUME, pitch);
    }
}
