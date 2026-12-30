package cat.rezelyn.watheextended.client.api;

import cat.rezelyn.watheextended.game.BatAttack;
import dev.doctor4t.wathe.index.WatheItems;
import dev.doctor4t.wathe.item.KnifeItem;
import net.fabricmc.fabric.api.event.client.player.ClientPreAttackCallback;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;

public final class BatClient {

    private BatClient() {
    }

    public static void register() {
        ClientPreAttackCallback.EVENT.register((client, player, clickCount) -> clickCount > 0 && tryHit(player));
    }

    public static HitResult getTarget(PlayerEntity player) {
        return KnifeItem.getKnifeTarget(player);
    }

    private static boolean tryHit(ClientPlayerEntity player) {
        if (player.isSpectator() || player.isUsingItem() || !player.getMainHandStack().isOf(WatheItems.BAT)) return false;
        if (player.getAttackCooldownProgress(0.5f) < 1f) return false;
        if (!(getTarget(player) instanceof EntityHitResult hit)) return false;

        ClientPlayNetworking.send(new BatAttack.Payload(hit.getEntity().getId()));
        player.resetLastAttackedTicks();
        player.swingHand(Hand.MAIN_HAND);
        return true;
    }
}
