package cat.rezelyn.watheextended.mixin.game.roles.dreamer;

import cat.rezelyn.watheextended.WatheExtendedServerConfig;
import cat.rezelyn.watheextended.api.AbilityCue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(targets = "org.BsXinQin.kinswathe.items.DreamImprintItem")
public abstract class DreamImprintNotificationMixin {

    @WrapWithCondition(method = "useOnEntity", at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/entity/player/PlayerEntity;sendMessage(Lnet/minecraft/text/Text;Z)V"),
            require = 2
    )

    private boolean watheextended$notifyImprintedPlayer(PlayerEntity recipient, Text message, boolean overlay, @Local(argsOnly = true) LivingEntity target) {
        return recipient == target && WatheExtendedServerConfig.DREAMER_IMPRINT_NOTIFICATION_ENABLED.serverValue();
    }

    @Redirect(method = "useOnEntity", at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/entity/player/PlayerEntity;playSoundToPlayer(Lnet/minecraft/sound/SoundEvent;Lnet/minecraft/sound/SoundCategory;FF)V"),
            require = 2
    )

    private void watheextended$playImprintSound(PlayerEntity recipient,
                                                SoundEvent sound,
                                                SoundCategory category,
                                                float volume,
                                                float pitch,
                                                @Local(argsOnly = true) PlayerEntity dreamer) {
        if (recipient == dreamer && WatheExtendedServerConfig.DREAMER_IMPRINT_NOTIFICATION_ENABLED.serverValue()) {
            AbilityCue.DREAMER.play(dreamer, sound, category, pitch);
        }
    }
}
