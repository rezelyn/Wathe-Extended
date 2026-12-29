package cat.rezelyn.watheextended.mixin.game.roles.arsonist;

import cat.rezelyn.watheextended.api.AbilityCue;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import pro.fazeclan.river.stupid_express.role.arsonist.item.LighterItem;

@Mixin(LighterItem.class)
public abstract class ArsonistAbilityMixin {

    @Redirect(method = "use", at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/entity/player/PlayerEntity;playSoundToPlayer(Lnet/minecraft/sound/SoundEvent;Lnet/minecraft/sound/SoundCategory;FF)V"),
            require = 2
    )

    private void watheextended$playLighterSound(PlayerEntity arsonist,
                                                SoundEvent sound,
                                                SoundCategory category,
                                                float volume,
                                                float pitch) {
        AbilityCue.ARSONIST.play(arsonist, sound, category, pitch);
    }
}
