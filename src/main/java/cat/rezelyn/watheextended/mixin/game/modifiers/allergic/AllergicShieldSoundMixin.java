package cat.rezelyn.watheextended.mixin.game.modifiers.allergic;

import cat.rezelyn.watheextended.api.SoundPlayer;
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
@Mixin(targets = "org.aussiebox.starexpress.StarryExpressModifiers")
public abstract class AllergicShieldSoundMixin {

    @Redirect(method = "lambda$init$0", at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/World;playSound(Lnet/minecraft/entity/player/PlayerEntity;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/sound/SoundEvent;Lnet/minecraft/sound/SoundCategory;FF)V"),
            require = 1
    )

    private static void watheextended$playShieldBreak(World world,
                                                      PlayerEntity victim,
                                                      BlockPos pos,
                                                      SoundEvent sound,
                                                      SoundCategory category,
                                                      float volume,
                                                      float pitch) {
        SoundPlayer.atEntity(victim, sound, category, SoundPlayer.SHIELD_VOLUME, pitch);
    }
}
