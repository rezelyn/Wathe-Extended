package cat.rezelyn.watheextended.client.mixin.sound;

import net.minecraft.client.sound.SoundListener;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(SoundListener.class)
public abstract class ListenerVolumeMixin {

    @ModifyVariable(method = "setVolume", at = @At("HEAD"), argsOnly = true)
    private float watheextended$clampVolume(float volume) {
        return Math.max(0f, volume);
    }
}
