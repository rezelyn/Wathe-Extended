package cat.rezelyn.watheextended.mixin.game.roles.physician;

import cat.rezelyn.watheextended.api.SoundPlayer;
import com.bawnorton.mixinsquared.TargetHandler;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.doctor4t.wathe.cca.PlayerPoisonComponent;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = PlayerPoisonComponent.class, priority = 1500)
public abstract class PhysicianPoisonAlertSoundMixin {

    @TargetHandler(mixin = "org.BsXinQin.kinswathe.mixin.roles.physician.PhysicianTipPoisonMixin", name = "tipPhysicianPoison")
    @WrapOperation(method = "@MixinSquared:Handler", at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/server/network/ServerPlayerEntity;sendMessage(Lnet/minecraft/text/Text;Z)V"),
            require = 1
    )

    private void watheextended$playPoisonAlert(ServerPlayerEntity physician, Text message, boolean overlay, Operation<Void> original) {
        original.call(physician, message, overlay);
        SoundPlayer.toPlayer(physician, SoundEvents.ENTITY_ZOMBIE_INFECT, SoundCategory.PLAYERS, SoundPlayer.NOTICE_VOLUME, 1f);
    }
}
