package cat.rezelyn.watheextended.game.modifiers.lovers;

import cat.rezelyn.watheextended.component.ForbiddenLoversRound;
import dev.doctor4t.wathe.cca.GameWorldComponent;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import org.agmas.harpymodloader.Harpymodloader;
import org.agmas.harpymodloader.component.WorldModifierComponent;
import org.agmas.harpymodloader.events.ModifierAssigned;
import org.agmas.harpymodloader.modifiers.Modifier;

import java.util.List;
import java.util.UUID;

public final class ForbiddenLovers {

    private static final ThreadLocal<PlayerEntity> announcing = new ThreadLocal<>();

    private ForbiddenLovers() {
    }

    public static boolean hasChosenPartner(PlayerEntity first) {
        return announcing.get() == first;
    }

    public static void assignPair(ServerPlayerEntity first, List<ServerPlayerEntity> players,
                                  GameWorldComponent game, WorldModifierComponent modifiers, Modifier lovers) {
        if (game.getRole(first) == null) return;
        boolean innocent = game.isInnocent(first);
        List<ServerPlayerEntity> partners = players.stream()
                .filter(player -> game.getRole(player) != null && game.isInnocent(player) != innocent)
                .toList();

        if (partners.isEmpty()) return;

        List<UUID> forced = Harpymodloader.FORCED_MODDED_MODIFIER.get(lovers);
        if (forced != null) {
            var forcedPartners = partners.stream().filter(p -> forced.contains(p.getUuid())).toList();
            if (!forcedPartners.isEmpty()) partners = forcedPartners;
        }

        var second = partners.get(first.getRandom().nextInt(partners.size()));
        modifiers.addModifier(first.getUuid(), lovers);
        modifiers.addModifier(second.getUuid(), lovers);
        ForbiddenLoversRound.KEY.get(first.getWorld()).assign(first.getUuid(), second.getUuid());

        PlayerEntity previous = announcing.get();
        announcing.set(first);
        try {
            ModifierAssigned.EVENT.invoker().assignModifier(first, lovers);
        } finally {
            if (previous == null) announcing.remove();
            else announcing.set(previous);
        }
    }
}
