package cat.rezelyn.watheextended.client.mixin.sound;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.client.sound.SoundSystem;
import net.minecraft.client.sound.Source;
import net.minecraft.util.Identifier;
import org.lwjgl.openal.AL;
import org.lwjgl.openal.AL10;
import org.lwjgl.openal.SOFTSourceSpatialize;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import java.util.Set;
import java.util.function.Consumer;

@Mixin(SoundSystem.class)
public abstract class PositionalCueMixin {

    @Unique
    private static final Set<Identifier> watheextended$audioCues = Set.of(
            Identifier.of("wathe", "item.revolver.shoot"),
            Identifier.of("wathe", "item.grenade.explode"),
            Identifier.of("wathe", "item.psycho.armour"),
            Identifier.of("watheextended", "guidebook.open"),
            Identifier.of("watheextended", "guidebook.close"),
            Identifier.of("watheextended", "guidebook.page"),
            Identifier.of("watheextended", "ability.pickpocket"),
            Identifier.of("noellesroles", "cough"),
            Identifier.of("noellesroles", "role_mine_beep"),
            Identifier.of("starexpress", "item.tape.apply")
    );

    @ModifyArg(method = "play(Lnet/minecraft/client/sound/SoundInstance;)V", at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/sound/Channel$SourceManager;run(Ljava/util/function/Consumer;)V")
    )

    private Consumer<Source> watheextended$spatializeWorldCue(Consumer<Source> configure, @Local(argsOnly = true) SoundInstance sound) {
        if (sound.isRelative()
                || sound.getAttenuationType()
                != SoundInstance.AttenuationType.LINEAR
                || !watheextended$audioCues.contains(sound.getId()))
            return configure;

        return source -> {
            configure.accept(source);
            if (AL.getCapabilities().AL_SOFT_source_spatialize) {
                AL10.alSourcei(((SourceAccessor) source).watheextended$getPointer(), SOFTSourceSpatialize.AL_SOURCE_SPATIALIZE_SOFT, AL10.AL_TRUE);
            }
        };
    }
}
