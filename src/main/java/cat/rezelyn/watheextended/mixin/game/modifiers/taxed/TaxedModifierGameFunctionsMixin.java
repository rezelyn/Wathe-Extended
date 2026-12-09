package cat.rezelyn.watheextended.mixin.game.modifiers.taxed;

import cat.rezelyn.watheextended.WatheExtendedServerConfig;
import cat.rezelyn.watheextended.component.WatheExtendedWorldComponent;
import cat.rezelyn.watheextended.game.modifiers.taxed.TaxedModifier;
import dev.doctor4t.wathe.game.GameFunctions;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameFunctions.class)
public class TaxedModifierGameFunctionsMixin {

    @Inject(method = "killPlayer(Lnet/minecraft/entity/player/PlayerEntity;ZLnet/minecraft/entity/player/PlayerEntity;Lnet/minecraft/util/Identifier;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/server/network/ServerPlayerEntity;changeGameMode(Lnet/minecraft/world/GameMode;)Z",
                    shift = At.Shift.AFTER)
    )

    private static void watheextended$trackKilledPlayer(PlayerEntity victim,
                                                        boolean spawnBody,
                                                        @Nullable PlayerEntity killer,
                                                        Identifier deathReason,
                                                        CallbackInfo ci) {
        if (victim instanceof ServerPlayerEntity player && player.isSpectator()) {
            if (killer instanceof ServerPlayerEntity creditedPlayer) {
                TaxedModifier.recordKill(creditedPlayer.getUuid());
            }
            try {
                WatheExtendedWorldComponent component = WatheExtendedWorldComponent.KEY.get(player.getServerWorld());
                component.markPlayerKilled(player.getUuid());
            } catch (Throwable ignored) {
            }
        }
    }

    @ModifyArg(method = "killPlayer(Lnet/minecraft/entity/player/PlayerEntity;ZLnet/minecraft/entity/player/PlayerEntity;Lnet/minecraft/util/Identifier;)V",
            at = @At(value = "INVOKE", target = "Ldev/doctor4t/wathe/cca/GameTimeComponent;addTime(I)V"),
            index = 0)
    private static int watheextended$civilianKillBonus(int vanillaTicks) {
        return WatheExtendedServerConfig.KILL_INCREASE_TIME.serverValue() * 20;
    }
}
