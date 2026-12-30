package cat.rezelyn.watheextended.mixin.game.roles.hacker;

import cat.rezelyn.watheextended.api.SoundPlayer;
import dev.doctor4t.wathe.game.GameFunctions;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import org.BsXinQin.kinswathe.roles.hacker.HackerComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(HackerComponent.class)
public abstract class HackerRefreshSoundMixin {

    @Redirect(method = {"refreshWeaponCooldown", "refreshAbilityCooldown", "refreshPotionEffect"}, at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/server/network/ServerPlayerEntity;playSoundToPlayer(Lnet/minecraft/sound/SoundEvent;Lnet/minecraft/sound/SoundCategory;FF)V"),
            require = 3
    )

    private static void watheextended$playRefreshSoundOnlyToSurvivors(ServerPlayerEntity recipient,
                                                                       SoundEvent sound,
                                                                       SoundCategory category,
                                                                       float volume,
                                                                       float pitch) {
        if (GameFunctions.isPlayerAliveAndSurvival(recipient)) {
            SoundPlayer.toPlayer(recipient, sound, category, volume, pitch);
        }
    }
}
