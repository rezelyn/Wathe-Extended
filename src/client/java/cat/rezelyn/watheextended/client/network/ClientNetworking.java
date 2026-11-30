package cat.rezelyn.watheextended.client.network;

import cat.rezelyn.watheextended.client.render.hud.LastStandRenderer;
import cat.rezelyn.watheextended.client.screen.GuidebookScreen;
import cat.rezelyn.watheextended.client.utils.PronounsCache;
import cat.rezelyn.watheextended.game.LastStand;
import cat.rezelyn.orelib.api.network.RuntimeSetting;
import cat.rezelyn.watheextended.network.PronounsManager;
import cat.rezelyn.watheextended.network.ConfigSettings;
import cat.rezelyn.watheextended.network.ServerNetworking;
import cat.rezelyn.watheextended.network.StaminaResetPayload;
import cat.rezelyn.watheextended.mixin.game.PlayerSprintTimeAccessor;
import cat.rezelyn.watheextended.game.roles.swapper.SwapperTeleportPayload;
import cat.rezelyn.watheextended.api.SoundPlayer;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.fabric.api.client.networking.v1.ClientLoginNetworking;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.sound.SoundInstance;

/** Registers the client receivers for every payload the server sends and forwards them */
public final class ClientNetworking {

  private ClientNetworking() {}

  public static void register() {
    ClientLoginNetworking.registerGlobalReceiver(ServerNetworking.VERSION_CHECK,
        (client, handler, buf, listener) -> CompletableFuture.completedFuture(
            PacketByteBufs.create().writeString(ServerNetworking.MOD_VERSION)));
    ClientPlayNetworking.registerGlobalReceiver(
        SoundPlayer.Payload.ID, ClientNetworking::handleSound);
    ClientPlayNetworking.registerGlobalReceiver(
        StaminaResetPayload.ID, (payload, context) ->
            ((PlayerSprintTimeAccessor) context.player()).watheextended$setSprintingTicks(payload.sprintTicks()));
    ClientPlayNetworking.registerGlobalReceiver(
        SwapperTeleportPayload.ID, ClientNetworking::handleSwapperTeleport);
    ClientPlayNetworking.registerGlobalReceiver(
        LastStand.LastStandPayload.ID, ClientNetworking::handleLastStand);
    RuntimeSetting.onChange(ConfigSettings.ID, GuidebookScreen::invalidateIfOpen);
    ClientPlayNetworking.registerGlobalReceiver(
        PronounsManager.SyncPayload.ID, ClientNetworking::handlePronounsSync);
  }

  private static void handleSound(SoundPlayer.Payload payload, ClientPlayNetworking.Context context) {
    context.client().getSoundManager().play(new PositionedSoundInstance(
        payload.sound(), payload.category(), payload.volume(), payload.pitch(),
        SoundInstance.createRandom(), false, 0, SoundInstance.AttenuationType.NONE, 0, 0, 0, true));
  }

  private static void handleSwapperTeleport(
      SwapperTeleportPayload swap, ClientPlayNetworking.Context context) {
    var player = context.player();
    var partner = player.getWorld().getEntityById(swap.partnerId());
    if (partner != null) {
      var pos = swap.partnerDestination();
      partner.updateTrackedPositionAndAngles(
          pos.x, pos.y, pos.z, partner.getYaw(), partner.getPitch(), 0);
      partner.refreshPositionAfterTeleport(pos.x, pos.y, pos.z);
    }
    
    var pos = swap.destination();
    player.refreshPositionAfterTeleport(pos.x, pos.y, pos.z);
  }

  private static void handleLastStand(
      LastStand.LastStandPayload payload, ClientPlayNetworking.Context context) {
    context.client().execute(() -> LastStandRenderer.start(payload.totalTicks()));
  }

  private static void handlePronounsSync(
      PronounsManager.SyncPayload payload, ClientPlayNetworking.Context context) {
    context.client().execute(() -> PronounsCache.set(payload.uuid(), payload.pronouns()));
  }
}
