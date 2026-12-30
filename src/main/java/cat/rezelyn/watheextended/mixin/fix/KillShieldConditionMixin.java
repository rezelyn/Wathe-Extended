package cat.rezelyn.watheextended.mixin.fix;

import cat.rezelyn.watheextended.api.SoundPlayer;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.doctor4t.wathe.api.event.AllowPlayerDeath;
import dev.doctor4t.wathe.game.GameFunctions;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * <b>Fix:</b> Always checks {@link AllowPlayerDeath} in {@link GameFunctions#killPlayer}, so
 * players with active defense shields can no longer trigger role conversions conditions <i>(e.g.
 * Executioner, Initiate)</i> from a kill that should have been blocked.
 */
@Mixin(value = GameFunctions.class, priority = 500)
public class KillShieldConditionMixin {

    @WrapMethod(method = "killPlayer(Lnet/minecraft/entity/player/PlayerEntity;ZLnet/minecraft/entity/player/PlayerEntity;Lnet/minecraft/util/Identifier;)V")
    private static void watheextended$checkDeathBeforeRoleHooks(PlayerEntity victim,
                                                                boolean spawnBody,
                                                                @Nullable PlayerEntity killer,
                                                                Identifier reason,
                                                                Operation<Void> original) {
        if (AllowPlayerDeath.EVENT.invoker().allowDeath(victim, killer, reason)) {
            original.call(victim, spawnBody, killer, reason);
        }
    }

    @Redirect(method = "killPlayer(Lnet/minecraft/entity/player/PlayerEntity;ZLnet/minecraft/entity/player/PlayerEntity;Lnet/minecraft/util/Identifier;)V", at = @At(
            value = "INVOKE",
            target = "Ldev/doctor4t/wathe/api/event/AllowPlayerDeath;allowDeath(Lnet/minecraft/entity/player/PlayerEntity;Lnet/minecraft/entity/player/PlayerEntity;Lnet/minecraft/util/Identifier;)Z"),
            require = 1
    )

    private static boolean watheextended$alreadyApproved(AllowPlayerDeath event, PlayerEntity victim, @Nullable PlayerEntity killer, Identifier reason) {
        return true;
    }

    @Redirect(method = "killPlayer(Lnet/minecraft/entity/player/PlayerEntity;ZLnet/minecraft/entity/player/PlayerEntity;Lnet/minecraft/util/Identifier;)V", at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/entity/player/PlayerEntity;playSoundToPlayer(Lnet/minecraft/sound/SoundEvent;Lnet/minecraft/sound/SoundCategory;FF)V"),
            require = 1
    )

    private static void watheextended$shieldBreakSound(PlayerEntity victim, SoundEvent sound, SoundCategory category, float volume, float pitch) {
        SoundPlayer.atEntity(victim, sound, category, SoundPlayer.SHIELD_VOLUME, pitch);
    }
}
