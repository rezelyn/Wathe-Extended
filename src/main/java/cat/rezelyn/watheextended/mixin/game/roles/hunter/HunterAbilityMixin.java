package cat.rezelyn.watheextended.mixin.game.roles.hunter;

import cat.rezelyn.watheextended.api.AbilityCue;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(targets = "org.BsXinQin.kinswathe.roles.hunter.HunterAbility")
public abstract class HunterAbilityMixin {

    @Redirect(method = "register", at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/entity/player/PlayerEntity;playSoundToPlayer(Lnet/minecraft/sound/SoundEvent;Lnet/minecraft/sound/SoundCategory;FF)V")
    )

    private static void watheextended$playHunterSound(PlayerEntity player,
                                                      SoundEvent sound,
                                                      SoundCategory category,
                                                      float volume,
                                                      float pitch) {
        AbilityCue.HUNTER.play(player, sound, category, pitch);
    }
}
