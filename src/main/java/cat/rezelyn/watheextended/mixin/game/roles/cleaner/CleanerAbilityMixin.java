package cat.rezelyn.watheextended.mixin.game.roles.cleaner;

import cat.rezelyn.watheextended.WatheExtendedServerConfig;
import cat.rezelyn.watheextended.api.AbilityCue;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "org.BsXinQin.kinswathe.roles.cleaner.CleanerAbility")
public class CleanerAbilityMixin {

    @Redirect(method = "register", at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/entity/player/PlayerEntity;playSoundToPlayer(Lnet/minecraft/sound/SoundEvent;Lnet/minecraft/sound/SoundCategory;FF)V")
    )

    private static void watheextended$playCleanerSound(PlayerEntity player,
                                                       SoundEvent sound,
                                                       SoundCategory category,
                                                       float volume,
                                                       float pitch) {
        AbilityCue.CLEANER.play(player, sound, category, pitch);
    }

    @Inject(method = "register", at = @At("HEAD"), cancellable = true, require = 0)
    private static void watheextended$enforceCleanerPlayerLimit(PlayerEntity player, CallbackInfo ci) {
        int limit = WatheExtendedServerConfig.CLEANER_PLAYER_LIMIT.serverValue();
        if (limit <= 0) return;
        try {
            long aliveCount = ((ServerWorld) player
                    .getWorld())
                    .getPlayers()
                    .stream()
                    .filter(p -> !p.isSpectator() && !p.isCreative()).count();

            if (aliveCount < limit) {
                ci.cancel();
            }
        } catch (Throwable ignored) {
        }
    }
}
