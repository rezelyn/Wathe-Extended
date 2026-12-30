package cat.rezelyn.watheextended.client.network;

import cat.rezelyn.orelib.api.network.RuntimeSetting;
import cat.rezelyn.watheextended.WatheExtendedServerConfig;
import cat.rezelyn.watheextended.api.SoundPlayer;
import cat.rezelyn.watheextended.api.UsernamePrefixes;
import cat.rezelyn.watheextended.client.render.hud.LastStandRenderer;
import cat.rezelyn.watheextended.client.screen.GuidebookScreen;
import cat.rezelyn.watheextended.client.utils.PronounsCache;
import cat.rezelyn.watheextended.game.LastStand;
import cat.rezelyn.watheextended.game.roles.swapper.SwapperTeleportPayload;
import cat.rezelyn.watheextended.mixin.game.player.PlayerSprintTimeAccessor;
import cat.rezelyn.watheextended.network.config.pronouns.PronounsManager;
import cat.rezelyn.watheextended.network.ServerNetworking;
import cat.rezelyn.watheextended.network.payload.StaminaResetPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientLoginNetworking;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.sound.SoundInstance;

import java.util.concurrent.CompletableFuture;

/**
 * Registers the client receivers for every payload the server sends and forwards them
 */
public final class ClientNetworking {

    private ClientNetworking() {
    }

    public static void register() {
        ClientLoginNetworking.registerGlobalReceiver(ServerNetworking.VERSION_CHECK, (client, handler, buf, listener) ->
                CompletableFuture.completedFuture(PacketByteBufs.create().writeString(ServerNetworking.MOD_VERSION)));

        ClientPlayNetworking.registerGlobalReceiver(
                SoundPlayer.Payload.ID, ClientNetworking::handleSound);
        ClientPlayNetworking.registerGlobalReceiver(
                SwapperTeleportPayload.ID, ClientNetworking::handleSwapperTeleport);
        ClientPlayNetworking.registerGlobalReceiver(
                LastStand.LastStandPayload.ID, ClientNetworking::handleLastStand);
        ClientPlayNetworking.registerGlobalReceiver(
                PronounsManager.SyncPayload.ID, ClientNetworking::handlePronounsSync);

        ClientPlayNetworking.registerGlobalReceiver(
                StaminaResetPayload.ID, (payload, context) ->
                        ((PlayerSprintTimeAccessor) context.player()).watheextended$setSprintingTicks(payload.sprintTicks()));

        RuntimeSetting.onChange(WatheExtendedServerConfig.ID, GuidebookScreen::invalidateIfOpen);
    }

    public static void syncStreamerMode(boolean enabled) {
        if (ClientPlayNetworking.canSend(UsernamePrefixes.StreamerModePayload.ID)) {
            ClientPlayNetworking.send(new UsernamePrefixes.StreamerModePayload(enabled));
        }
    }

    private static void handleSound(SoundPlayer.Payload payload, ClientPlayNetworking.Context context) {
        context.client().getSoundManager().play(new PositionedSoundInstance(
                payload.sound(), payload.category(), payload.volume(), payload.pitch(),
                SoundInstance.createRandom(), false, 0, SoundInstance.AttenuationType.NONE, 0, 0, 0, true));
    }

    private static void handleSwapperTeleport(SwapperTeleportPayload swap, ClientPlayNetworking.Context context) {
        var player = context.player();
        var partner = player.getWorld().getEntityById(swap.partnerId());
        if (partner != null) {
            var pos = swap.partnerDestination();
            partner.updateTrackedPositionAndAngles(pos.x, pos.y, pos.z, partner.getYaw(), partner.getPitch(), 0);
            partner.refreshPositionAfterTeleport(pos.x, pos.y, pos.z);
        }

        var pos = swap.destination();
        player.refreshPositionAfterTeleport(pos.x, pos.y, pos.z);
    }

    private static void handleLastStand(LastStand.LastStandPayload payload, ClientPlayNetworking.Context context) {
        context.client().execute(() -> LastStandRenderer.start(payload.remainingTicks(), payload.totalTicks()));
    }

    private static void handlePronounsSync(PronounsManager.SyncPayload payload, ClientPlayNetworking.Context context) {
        context.client().execute(() -> PronounsCache.set(payload.uuid(), payload.pronouns()));
    }
}
