package cat.rezelyn.watheextended.mixin.game.roles.starstruck;

import cat.rezelyn.watheextended.WatheExtendedServerConfig;
import cat.rezelyn.watheextended.api.AbilityCue;
import cat.rezelyn.watheextended.game.mood.DepressedAbilityDisable;
import com.llamalad7.mixinextras.sugar.Local;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.GameMode;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "org.aussiebox.starexpress.StarryExpress")
public class StarstruckAbilityMixin {

    @Inject(method = "lambda$registerPackets$0", at = @At("HEAD"), cancellable = true, require = 0, remap = false)
    private static void watheextended$disableAbilityWhenDepressed(@Coerce Object payload,
                                                                  ServerPlayNetworking.Context context,
                                                                  CallbackInfo ci) {
        ServerPlayerEntity player = context.player();
        if (DepressedAbilityDisable.shouldDisable(player)) ci.cancel();
    }

    @Redirect(method = "lambda$registerPackets$0", at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/server/world/ServerWorld;playSound(Lnet/minecraft/entity/player/PlayerEntity;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/sound/SoundEvent;Lnet/minecraft/sound/SoundCategory;FF)V"),
            require = 1
    )

    private static void watheextended$playStarstruckActivationSound(ServerWorld world,
                                                                    @Nullable PlayerEntity except,
                                                                    BlockPos pos,
                                                                    SoundEvent sound,
                                                                    SoundCategory category,
                                                                    float volume,
                                                                    float pitch,
                                                                    @Local(argsOnly = true) ServerPlayNetworking.Context context) {
        AbilityCue.STARSTRUCK.play(context.player(), sound, category, pitch);
    }

    @Redirect(method = "lambda$registerPackets$0", at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/server/world/ServerWorld;spawnParticles(Lnet/minecraft/particle/ParticleEffect;DDDIDDDD)I"),
            require = 0
    )

    private static int watheextended$suppressStarstruckActivationParticles(ServerWorld world,
                                                                           ParticleEffect effect,
                                                                           double x,
                                                                           double y,
                                                                           double z,
                                                                           int count,
                                                                           double deltaX,
                                                                           double deltaY,
                                                                           double deltaZ,
                                                                           double speed) {
        if (!WatheExtendedServerConfig.SUPPRESS_ABILITY_VFX_SFX.serverValue()) {
            return world.spawnParticles(effect, x, y, z, count, deltaX, deltaY, deltaZ, speed);
        }

        return 0;
    }

    @Pseudo
    @Mixin(targets = "org.aussiebox.starexpress.cca.StarstruckComponent")
    public static class Component {

        @Redirect(method = "serverTick", at = @At(
                value = "INVOKE",
                target = "Lnet/minecraft/server/world/ServerWorld;spawnParticles(Lnet/minecraft/particle/ParticleEffect;DDDIDDDD)I"),
                require = 0
        )

        private int watheextended$suppressStarstruckParticles(ServerWorld world,
                                                              ParticleEffect effect,
                                                              double x,
                                                              double y,
                                                              double z,
                                                              int count,
                                                              double deltaX,
                                                              double deltaY,
                                                              double deltaZ,
                                                              double speed,
                                                              @Local(argsOnly = true) ServerPlayerEntity player) {
            if (player.isAlive()
                    && player.interactionManager.getGameMode() == GameMode.SURVIVAL
                    && !WatheExtendedServerConfig.SUPPRESS_ABILITY_VFX_SFX.serverValue()) {
                return world.spawnParticles(effect, x, y, z, count, deltaX, deltaY, deltaZ, speed);
            }

            return 0;
        }
    }
}
