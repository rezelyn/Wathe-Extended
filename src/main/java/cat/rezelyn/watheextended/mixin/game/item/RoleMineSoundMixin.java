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
@Mixin(targets = "org.agmas.noellesroles.entities.RoleMineEntity")
public abstract class RoleMineSoundMixin {

    @Redirect(method = "tick", at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/World;playSound(Lnet/minecraft/entity/Entity;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/sound/SoundEvent;Lnet/minecraft/sound/SoundCategory;FF)V")
    )

    private void watheextended$playTriggerSound(World world,
                                                Entity source,
                                                BlockPos pos,
                                                SoundEvent sound,
                                                SoundCategory category,
                                                float volume,
                                                float pitch) {
        SoundPlayer.atEntity((Entity) (Object) this, sound, category, SoundPlayer.TRAP_VOLUME, 1f + (pitch - 1f) * 0.01f);
    }

    @Redirect(method = "tick", at = @At(
            value = "INVOKE",
            ordinal = 1,
            target = "Lnet/minecraft/entity/player/PlayerEntity;playSoundToPlayer(Lnet/minecraft/sound/SoundEvent;Lnet/minecraft/sound/SoundCategory;FF)V")
    )

    private void watheextended$skipDuplicate(PlayerEntity owner,
                                             SoundEvent sound,
                                             SoundCategory category,
                                             float volume,
                                             float pitch) {
    }
}
