package cat.rezelyn.watheextended.mixin.game.roles.voodoo;

import dev.doctor4t.wathe.game.GameFunctions;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import org.agmas.noellesroles.voodoo.VoodooPlayerComponent;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameFunctions.class)
public class VoodooTargetDeathMixin {

    @Inject(method = "killPlayer(Lnet/minecraft/entity/player/PlayerEntity;ZLnet/minecraft/entity/player/PlayerEntity;Lnet/minecraft/util/Identifier;)V",
            at = @At("TAIL")
    )

    private static void watheextended$unlinkDeadDoll(PlayerEntity victim,
                                                     boolean spawnBody,
                                                     @Nullable PlayerEntity killer,
                                                     Identifier deathReason,
                                                     CallbackInfo ci) {
        if (!(victim instanceof ServerPlayerEntity doll) || !doll.isSpectator()) {
            return;
        }

        for (ServerPlayerEntity player : doll.getServerWorld().getPlayers()) {
            if (player == doll) {
                continue;
            }

            VoodooPlayerComponent link = VoodooPlayerComponent.KEY.get(player);
            if (doll.getUuid().equals(link.target)) {
                link.reset();
            }
        }
    }
}
