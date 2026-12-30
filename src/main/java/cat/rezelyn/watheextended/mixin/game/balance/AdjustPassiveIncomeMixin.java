package cat.rezelyn.watheextended.mixin.game.balance;

import cat.rezelyn.watheextended.WatheExtendedServerConfig;
import com.llamalad7.mixinextras.sugar.Local;
import dev.doctor4t.wathe.cca.GameWorldComponent;
import dev.doctor4t.wathe.game.GameFunctions;
import dev.doctor4t.wathe.game.gamemode.MurderGameMode;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(MurderGameMode.class)
public abstract class AdjustPassiveIncomeMixin {

    @ModifyArg(method = "tickServerGameLoop", at = @At(value = "INVOKE",
            target = "Ldev/doctor4t/wathe/cca/PlayerShopComponent;addToBalance(I)V"), index = 0)
    private int watheextended$passiveIncome(int vanillaAmount, @Local ServerPlayerEntity player,
                                           @Local(argsOnly = true) GameWorldComponent game) {
        int base = WatheExtendedServerConfig.BALANCE_BASE_PASSIVE_INCOME.serverValue();
        if (!WatheExtendedServerConfig.BALANCE_ADJUST_PASSIVE_INCOME.serverValue()
                || game.isInnocent(player)) return base;

        int minimum = WatheExtendedServerConfig.BALANCE_MIN_PASSIVE_INCOME.serverValue();
        double range = WatheExtendedServerConfig.BALANCE_MAX_PASSIVE_INCOME_DISTANCE.serverValue();
        if (range <= 0) return minimum;

        double closestSquared = Double.POSITIVE_INFINITY;
        for (ServerPlayerEntity other : player.getServerWorld().getPlayers()) {
            if (other == player || GameFunctions.isPlayerEliminated(other) || game.getRole(other) == null) continue;
            closestSquared = Math.min(closestSquared, player.squaredDistanceTo(other));
        }
        if (closestSquared >= range * range) return minimum;

        double proximity = 1 - Math.sqrt(closestSquared) / range;
        long scaled = Math.round(2.0 * base * proximity);
        return (int) Math.clamp(scaled, minimum, Integer.MAX_VALUE);
    }
}
