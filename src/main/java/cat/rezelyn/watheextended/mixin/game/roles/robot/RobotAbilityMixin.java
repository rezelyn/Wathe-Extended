package cat.rezelyn.watheextended.mixin.game.roles.robot;

import cat.rezelyn.watheextended.api.AbilityCue;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(targets = "org.BsXinQin.kinswathe.roles.robot.RobotAbility")
public class RobotAbilityMixin {

    @Redirect(method = "register", at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/entity/player/PlayerEntity;playSoundToPlayer(Lnet/minecraft/sound/SoundEvent;Lnet/minecraft/sound/SoundCategory;FF)V"),
            require = 1)
    private static void watheextended$playRobotSound(PlayerEntity player,
                                                     SoundEvent sound,
                                                     SoundCategory category,
                                                     float volume,
                                                     float pitch) {
        AbilityCue.ROBOT.play(player, sound, category, pitch);
    }
}
