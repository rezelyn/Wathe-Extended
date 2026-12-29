package cat.rezelyn.watheextended.mixin.game.roles.vulture;

import cat.rezelyn.watheextended.api.AbilityCue;
import com.llamalad7.mixinextras.sugar.Local;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.math.BlockPos;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(targets = "org.agmas.noellesroles.Noellesroles")
public abstract class VultureAbilityMixin {

    @Redirect(method = "lambda$registerPackets$12", at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/server/world/ServerWorld;playSound(Lnet/minecraft/entity/player/PlayerEntity;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/sound/SoundEvent;Lnet/minecraft/sound/SoundCategory;FF)V"),
            require = 1
    )

    private static void watheextended$playVultureSound(ServerWorld world,
                                                       @Nullable PlayerEntity except,
                                                       BlockPos pos,
                                                       SoundEvent sound,
                                                       SoundCategory category,
                                                       float volume,
                                                       float pitch,
                                                       @Local(argsOnly = true) ServerPlayNetworking.Context context) {
        AbilityCue.VULTURE.play(context.player(), sound, category, pitch);
    }
}
