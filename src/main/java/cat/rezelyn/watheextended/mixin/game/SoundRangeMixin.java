package cat.rezelyn.watheextended.mixin.game;

import cat.rezelyn.watheextended.api.SoundPlayer;
import cat.rezelyn.watheextended.network.ServerNetworking.isLoaded;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(ServerWorld.class)
public abstract class SoundRangeMixin {

    // SPR echo carries 1.5x further than the sound original pos, and it only extends the server range when installed there
    @Unique private static final float watheextended$echoRange = (isLoaded.SoundPhysicsRemastered) ? 1f : 1.5f;

    @ModifyVariable(method = "playSound(Lnet/minecraft/entity/player/PlayerEntity;DDDLnet/minecraft/registry/entry/RegistryEntry;Lnet/minecraft/sound/SoundCategory;FFJ)V",
            at = @At("HEAD"),
            argsOnly = true,
            ordinal = 0
    )

    private float watheextended$limitVolume(float volume, @Local(argsOnly = true) RegistryEntry<SoundEvent> sound) {
        return Math.min(volume, SoundPlayer.maxRange(sound.value().getId()) / 16f);
    }

    @ModifyArg(method = "playSound(Lnet/minecraft/entity/player/PlayerEntity;DDDLnet/minecraft/registry/entry/RegistryEntry;Lnet/minecraft/sound/SoundCategory;FFJ)V", at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/server/PlayerManager;sendToAround(Lnet/minecraft/entity/player/PlayerEntity;DDDDLnet/minecraft/registry/RegistryKey;Lnet/minecraft/network/packet/Packet;)V"),
            index = 4
    )

    private double watheextended$adjustDistance(double distance, @Local(argsOnly = true) RegistryEntry<SoundEvent> sound) {
        return Math.min(distance * watheextended$echoRange, SoundPlayer.maxRange(sound.value().getId()));
    }
}
