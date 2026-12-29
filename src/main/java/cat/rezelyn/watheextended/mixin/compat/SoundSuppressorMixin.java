package cat.rezelyn.watheextended.mixin.compat;

import cat.rezelyn.watheextended.api.SoundPlayer;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(targets = "org.agmas.noellesroles.bartender.BartenderPlayerComponent")
public abstract class SoundSuppressorMixin {

    @Redirect(method = "serverTick()V", at = @At(
            value = "INVOKE",
            ordinal = 0,
            target = "Lnet/minecraft/world/World;playSound(Lnet/minecraft/entity/player/PlayerEntity;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/sound/SoundEvent;Lnet/minecraft/sound/SoundCategory;FF)V"),
            require = 1
    )

    private void watheextended$playInfectionShieldBreak(World world,
                                                        PlayerEntity player,
                                                        BlockPos pos,
                                                        SoundEvent sound,
                                                        SoundCategory category,
                                                        float volume,
                                                        float pitch) {
        SoundPlayer.atEntity(player, sound, category, SoundPlayer.SHIELD_VOLUME, pitch);
    }

    @Redirect(method = "serverTick()V", at = @At(
            value = "INVOKE",
            ordinal = 1,
            target = "Lnet/minecraft/world/World;playSound(Lnet/minecraft/entity/player/PlayerEntity;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/sound/SoundEvent;Lnet/minecraft/sound/SoundCategory;FF)V"),
            require = 1
    )

    private void watheextended$suppressShieldExpiry(World world,
                                                    PlayerEntity player,
                                                    BlockPos pos,
                                                    SoundEvent sound,
                                                    SoundCategory category,
                                                    float volume,
                                                    float pitch) {
    }
}
