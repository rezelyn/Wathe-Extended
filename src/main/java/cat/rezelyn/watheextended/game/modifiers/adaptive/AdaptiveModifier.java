package cat.rezelyn.watheextended.game.modifiers.adaptive;

import cat.rezelyn.watheextended.WatheExtendedServerConfig;
import dev.doctor4t.wathe.cca.PlayerPsychoComponent;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class AdaptiveModifier {

    public static final ThreadLocal<KillContext> CURRENT_KILL = new ThreadLocal<>();
    private static final Map<UUID, String> LAST_METHOD = new ConcurrentHashMap<>();

    private AdaptiveModifier() {
    }

    public static int applyAdaptive(ServerPlayerEntity killer, int amount) {
        KillContext kill = CURRENT_KILL.get();
        if (kill == null || !kill.killerUuid().equals(killer.getUuid())) return amount;
        try {
            // Exclude Psycho Mode
            if (PlayerPsychoComponent.KEY.get(killer).getPsychoTicks() > 0)
                return amount;
        } catch (Throwable t) {
            return amount;
        }

        String method = kill.deathReason();
        UUID uuid = kill.killerUuid();
        String last = LAST_METHOD.get(uuid);
        LAST_METHOD.put(uuid, method);

        if (last == null) return amount;

        if (last.equals(method)) {
            // Same method: Apply penalty
            float penalty = WatheExtendedServerConfig.ADAPTIVE_PENALTY_REDUCTION.serverValue();
            return (int) Math.floor(amount * (1.0f - penalty));
        } else {
            // Different method: Apply bonus
            float bonus = WatheExtendedServerConfig.ADAPTIVE_BONUS_MULTIPLIER.serverValue();
            return (int) Math.floor(amount * (1.0f + bonus));
        }
    }

    public static void clearAll() {
        LAST_METHOD.clear();
    }

    public record KillContext(UUID killerUuid, String deathReason) {
    }
}
