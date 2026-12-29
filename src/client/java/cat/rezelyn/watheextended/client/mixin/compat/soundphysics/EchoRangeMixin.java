package cat.rezelyn.watheextended.client.mixin.compat.soundphysics;

import cat.rezelyn.watheextended.api.SoundPlayer;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Slice;

@Pseudo
@Mixin(targets = "com.sonicether.soundphysics.SoundPhysics", remap = false)
public abstract class EchoRangeMixin {

    @ModifyExpressionValue(method = "evaluateEnvironment", at = @At(
            value = "INVOKE",
            target = "Ljava/lang/Float;floatValue()F",
            ordinal = 0),
            slice = @Slice(from = @At(
                    value = "FIELD",
                    target = "Lcom/sonicether/soundphysics/config/SoundPhysicsConfig;reverbDistance:Lde/maxhenkel/sound_physics_remastered/configbuilder/entry/ConfigEntry;")),
            require = 0
    )

    private static float watheextended$limitEchoRange(float reverbDistance, @Local(argsOnly = true) Identifier sound) {
        return SoundPlayer.maxRange(sound) < Float.MAX_VALUE ? Math.min(reverbDistance, 1f) : reverbDistance;
    }
}
