package cat.rezelyn.watheextended.mixin.game.item;

import cat.rezelyn.watheextended.api.SoundPlayer;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(targets = "org.aussiebox.starexpress.StarryExpress")
public abstract class TapeTearSoundMixin {

    @Redirect(method = "lambda$registerEvents$1", at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/World;playSound(Lnet/minecraft/entity/player/PlayerEntity;DDDLnet/minecraft/sound/SoundEvent;Lnet/minecraft/sound/SoundCategory;FF)V"),
            require = 1
    )

    private static void watheextended$playTearAtTarget(World world,
                                                       @Nullable PlayerEntity except,
                                                       double x,
                                                       double y,
                                                       double z,
                                                       SoundEvent sound,
                                                       SoundCategory category,
                                                       float volume,
                                                       float pitch,
                                                       @Local(argsOnly = true) Entity target) {
        SoundPlayer.atEntity(target, sound, category, SoundPlayer.TAPE_VOLUME, pitch);
    }
}
