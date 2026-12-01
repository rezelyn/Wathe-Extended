package cat.rezelyn.watheextended.mixin.game.modifiers;

import cat.rezelyn.watheextended.game.modifiers.guesser.GuesserRoles;
import dev.doctor4t.wathe.api.Role;
import dev.doctor4t.wathe.cca.GameWorldComponent;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import org.agmas.noellesroles.Noellesroles;
import org.agmas.noellesroles.packet.GuessC2SPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;

@Mixin(value = Noellesroles.class, remap = false)
public abstract class CivilianGuesserMixin {
    @Inject(method = "lambda$registerPackets$15", at = @At("HEAD"), cancellable = true)
    private static void watheextended$preventSelfGuess(
            GuessC2SPacket packet, ServerPlayNetworking.Context context, CallbackInfo ci) {
        var player = context.player();
        if (player.getUuid().equals(packet.player())
                && GameWorldComponent.KEY.get(player.getWorld()).isInnocent(player)) {
            ci.cancel();
        }
    }

    @Redirect(
            method = "lambda$registerPackets$15",
            at = @At(value = "INVOKE", target = "Ljava/util/ArrayList;contains(Ljava/lang/Object;)Z", ordinal = 1))
    private static boolean watheextended$isExcludedGuesserRole(ArrayList<?> ignored, Object role) {
        return role instanceof Role targetRole && GuesserRoles.excluded(targetRole);
    }
}
