package cat.rezelyn.watheextended.mixin.game.roles.thief;

import cat.rezelyn.watheextended.api.AbilityCue;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import pro.fazeclan.river.stupid_express.role.thief.packet.ThiefTakeItemC2SPacket;

@Mixin(ThiefTakeItemC2SPacket.class)
public abstract class ThiefAbilityMixin {

    @Redirect(method = "handleThiefTakeItem", at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/server/network/ServerPlayerEntity;playSoundToPlayer(Lnet/minecraft/sound/SoundEvent;Lnet/minecraft/sound/SoundCategory;FF)V"),
            require = 2
    )

    private static void watheextended$playStealSound(ServerPlayerEntity thief,
                                                     SoundEvent sound,
                                                     SoundCategory category,
                                                     float volume,
                                                     float pitch) {
        AbilityCue.THIEF.play(thief, sound, category, pitch);
    }
}
