package cat.rezelyn.watheextended.network;

import cat.rezelyn.watheextended.WatheExtended;
import cat.rezelyn.watheextended.api.GameStatus;
import cat.rezelyn.watheextended.api.SoundPlayer;
import cat.rezelyn.watheextended.command.PronounsCommand;
import cat.rezelyn.watheextended.component.WatheExtendedWorldComponent;
import cat.rezelyn.watheextended.game.LastStand;
import cat.rezelyn.watheextended.game.PlayerItem;
import cat.rezelyn.watheextended.game.PlayerMovement;
import cat.rezelyn.watheextended.game.roles.swapper.SwapperTeleportPayload;
import dev.doctor4t.wathe.cca.GameWorldComponent;
import dev.doctor4t.wathe.cca.MapVariablesWorldComponent;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.networking.v1.*;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameMode;
import net.minecraft.world.TeleportTarget;

/**
 * Registers Wathe gameplay payloads and restores state when a player joins.
 */
public final class ServerNetworking {
    public static final Identifier VERSION_CHECK = WatheExtended.id("version_check");
    public static final String MOD_VERSION =
            FabricLoader.getInstance()
                    .getModContainer(WatheExtended.MOD_ID)
                    .orElseThrow()
                    .getMetadata()
                    .getVersion()
                    .getFriendlyString();

    private ServerNetworking() {
    }

    public static void register() {
        ServerLoginConnectionEvents.QUERY_START.register(
                (handler,
                 server,
                 sender,
                 synchronizer) -> sender.sendPacket(VERSION_CHECK, PacketByteBufs.empty())
        );

        ServerLoginNetworking.registerGlobalReceiver(VERSION_CHECK,
                (server,
                 handler,
                 understood,
                 buf,
                 synchronizer,
                 sender) -> {
            if (!understood || !MOD_VERSION.equals(buf.readString())) {
                handler.disconnect(Text.literal("Mod version mismatch!")
                        .formatted(Formatting.RED)
                        .append(Text.literal("This server runs on Wathe: Extended " + MOD_VERSION + " !")
                                .formatted(Formatting.YELLOW)))
                ;
            }
        });

        ConfigSchema.register();

        PayloadTypeRegistry.playC2S().register(GuidebookSoundPayload.ID, GuidebookSoundPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(StaminaResetPayload.ID, StaminaResetPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(SoundPlayer.Payload.ID, SoundPlayer.Payload.CODEC);
        PayloadTypeRegistry.playS2C().register(SwapperTeleportPayload.ID, SwapperTeleportPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(PronounsManager.UpdatePayload.ID, PronounsManager.UpdatePayload.CODEC);
        PayloadTypeRegistry.playS2C().register(PronounsManager.SyncPayload.ID, PronounsManager.SyncPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(LastStand.LastStandPayload.ID, LastStand.LastStandPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(PlayerMovement.SetPronePayload.ID, PlayerMovement.SetPronePayload.CODEC);

        ServerPlayNetworking.registerGlobalReceiver(
                GuidebookSoundPayload.ID, (cue, context) ->
                        SoundPlayer.atEntity(context.player(), cue.sound, SoundCategory.PLAYERS, 0.4f, 1f));

        ServerPlayNetworking.registerGlobalReceiver(
                PronounsManager.UpdatePayload.ID, (payload, context) ->
                        setPronouns(context.player(), payload.pronouns()));

        ServerPlayNetworking.registerGlobalReceiver(
                PlayerMovement.SetPronePayload.ID, PlayerMovement::handleSetProne);

        ServerPlayerEvents.JOIN.register(ServerNetworking::onPlayerJoin);
        ServerPlayerEvents.LEAVE.register(ServerNetworking::onPlayerLeave);
    }

    static void setPronouns(ServerPlayerEntity player, String value) {
        PronounsManager.set(player.getUuid(), value.strip());
        PronounsCommand.broadcastAll(player.getCommandSource(), player.getUuid(), PronounsManager.get(player.getUuid()));
    }

    private static void onPlayerJoin(ServerPlayerEntity joining) {
        PronounsManager.getAll().forEach((uuid, pronouns) ->
                ServerPlayNetworking.send(joining, new PronounsManager.SyncPayload(uuid, pronouns)));

        ServerWorld overworld = joining.getServerWorld().getServer().getOverworld();
        if (GameStatus.State(overworld)
                && (GameWorldComponent.KEY.get(overworld).getRole(joining) == null
                || joining.isSpectator()
                || WatheExtendedWorldComponent.KEY.get(overworld).isPlayerKilled(joining.getUuid()))) {
            var spawn = MapVariablesWorldComponent.KEY.get(overworld).getSpectatorSpawnPos();
            joining.changeGameMode(GameMode.SPECTATOR);
            joining.teleportTo(
                    new TeleportTarget(
                            overworld, spawn.pos, Vec3d.ZERO, spawn.yaw, spawn.pitch, TeleportTarget.NO_OP));
        }
        PlayerItem.applyItemState(joining, overworld);
    }

    private static void onPlayerLeave(ServerPlayerEntity player) {
        if (!player.isSpectator()) {
            var world = player.getServerWorld().getServer().getOverworld();
            WatheExtendedWorldComponent.KEY.get(world).clearKilledPlayersUUID(player.getUuid());
        }
    }
}
