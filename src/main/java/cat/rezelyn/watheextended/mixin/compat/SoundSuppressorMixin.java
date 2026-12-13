package cat.rezelyn.watheextended.mixin.compat;

import dev.doctor4t.wathe.index.WatheSounds;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(targets = "org.agmas.noellesroles.bartender.BartenderPlayerComponent")
public abstract class SoundSuppressorMixin {

    @Redirect(method = "serverTick()V", at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/World;playSound(Lnet/minecraft/entity/player/PlayerEntity;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/sound/SoundEvent;Lnet/minecraft/sound/SoundCategory;FF)V"),
            require = 1
    )

    private void watheextended$suppressDuplicateSounds(World world,
                                                       @Nullable PlayerEntity source,
                                                       BlockPos pos,
                                                       SoundEvent sound,
                                                       SoundCategory category,
                                                       float volume,
                                                       float pitch) {
        if (sound != WatheSounds.ITEM_PSYCHO_ARMOUR) {
            world.playSound(source, pos, sound, category, volume, pitch);
        }
    }
}
