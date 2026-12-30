package cat.rezelyn.watheextended.network;

import cat.rezelyn.watheextended.WatheExtended;
import cat.rezelyn.watheextended.WatheExtendedServerConfig;
import cat.rezelyn.watheextended.api.GameStatus;
import cat.rezelyn.watheextended.api.SoundPlayer;
import cat.rezelyn.watheextended.api.UsernamePrefixes;
import cat.rezelyn.watheextended.command.PronounsCommand;
import cat.rezelyn.watheextended.component.WatheExtendedWorldComponent;
import cat.rezelyn.watheextended.game.LastStand;
import cat.rezelyn.watheextended.game.player.PlayerItem;
import cat.rezelyn.watheextended.game.player.PlayerMovement;
import cat.rezelyn.watheextended.game.roles.swapper.SwapperTeleportPayload;
import cat.rezelyn.watheextended.network.payload.GuidebookSoundPayload;
import cat.rezelyn.watheextended.network.payload.StaminaResetPayload;
import cat.rezelyn.watheextended.network.config.ConfigSchema;
import cat.rezelyn.watheextended.network.config.pronouns.PronounsManager;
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

import java.io.UncheckedIOException;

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

    public static final class isLoaded {
        public static final boolean KinsWathe = FabricLoader.getInstance().isModLoaded("kinswathe");
        public static final boolean NoellesRoles = FabricLoader.getInstance().isModLoaded("noellesroles");
        public static final boolean StarExpress = FabricLoader.getInstance().isModLoaded("starexpress");
        public static final boolean StupidExpress = FabricLoader.getInstance().isModLoaded("stupid_express");
        public static final boolean WathExtras = FabricLoader.getInstance().isModLoaded("wathextras");
        public static final boolean WatheExtraItems = FabricLoader.getInstance().isModLoaded("watheextraitems");
        public static final boolean VoiceChat = FabricLoader.getInstance().isModLoaded("voicechat");
        public static final boolean SoundPhysicsRemastered = FabricLoader.getInstance().isModLoaded("sound_physics_remastered");

        private isLoaded() {
        }
    }

    private ServerNetworking() {
    }

    public static void register() {
        ServerLoginConnectionEvents.QUERY_START.register((handler, server, sender, synchronizer) -> sender.sendPacket(VERSION_CHECK, PacketByteBufs.empty()));
        ServerLoginNetworking.registerGlobalReceiver(VERSION_CHECK, (server, handler, understood, buf, synchronizer, sender) -> {
            if (!understood || !MOD_VERSION.equals(buf.readString())) {
                handler.disconnect(Text.literal("Mod(s) version mismatch!\n\n").formatted(Formatting.DARK_RED)
                        .append(Text.literal("Update ").formatted(Formatting.RED))
                        .append(Text.literal("'" + WatheExtended.MOD_ID + "' ").formatted(Formatting.YELLOW))
                        .append(Text.literal("to version ").formatted(Formatting.RED))
                        .append(Text.literal("'" + MOD_VERSION + "' ").formatted(Formatting.YELLOW))
                        .append(Text.literal("to join this server!").formatted(Formatting.RED)));
            }
        });

        ConfigSchema.register();

        PayloadTypeRegistry.playC2S().register(GuidebookSoundPayload.ID, GuidebookSoundPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(StaminaResetPayload.ID, StaminaResetPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(SoundPlayer.Payload.ID, SoundPlayer.Payload.CODEC);
        PayloadTypeRegistry.playS2C().register(SwapperTeleportPayload.ID, SwapperTeleportPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(UsernamePrefixes.StreamerModePayload.ID, UsernamePrefixes.StreamerModePayload.CODEC);
        PayloadTypeRegistry.playC2S().register(PronounsManager.UpdatePayload.ID, PronounsManager.UpdatePayload.CODEC);
        PayloadTypeRegistry.playS2C().register(PronounsManager.SyncPayload.ID, PronounsManager.SyncPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(LastStand.LastStandPayload.ID, LastStand.LastStandPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(PlayerMovement.SetPronePayload.ID, PlayerMovement.SetPronePayload.CODEC);

        ServerPlayNetworking.registerGlobalReceiver(GuidebookSoundPayload.ID, (cue, context) -> {
            var player = context.player();
            if (player.isSpectator()) return;

            SoundPlayer.atEntity(player, cue.sound, SoundCategory.PLAYERS, 0.4f, 1f);
        });

        ServerPlayNetworking.registerGlobalReceiver(UsernamePrefixes.StreamerModePayload.ID, (payload, context) -> context.server().execute(() -> {
            ServerPlayerEntity player = context.player();
            UsernamePrefixes.setStreamerMode(player.getUuid(), payload.enabled());
            UsernamePrefixes.refresh(player);
        }));

        ServerPlayNetworking.registerGlobalReceiver(PronounsManager.UpdatePayload.ID, (payload, context) -> {
            try {
                setPronouns(context.player(), payload.pronouns());
            } catch (UncheckedIOException failure) {
                context.player().sendMessage(Text.translatable("command.watheextended.pronouns.save_failed"));
            }
        });

        ServerPlayNetworking.registerGlobalReceiver(PlayerMovement.SetPronePayload.ID, PlayerMovement::handleSetProne);

        ServerPlayerEvents.JOIN.register(ServerNetworking::onPlayerJoin);
        ServerPlayerEvents.LEAVE.register(ServerNetworking::onPlayerLeave);
    }

    public static void setPronouns(ServerPlayerEntity player, String value) {
        WatheExtendedServerConfig.PRONOUNS.save(player.getUuid(), value.strip());
        PronounsCommand.broadcastAll(player.getCommandSource(), player.getUuid(), WatheExtendedServerConfig.PRONOUNS.serverValue(player.getUuid()));
    }

    private static void onPlayerJoin(ServerPlayerEntity joining) {
        PronounsManager.getAll().forEach((uuid, pronouns) -> ServerPlayNetworking.send(joining, new PronounsManager.SyncPayload(uuid, pronouns)));

        ServerWorld overworld = joining.getServerWorld().getServer().getOverworld();
        if (GameStatus.State(overworld)
                && (GameWorldComponent.KEY.get(overworld).getRole(joining) == null
                || joining.isSpectator()
                || WatheExtendedWorldComponent.KEY.get(overworld).isPlayerKilled(joining.getUuid()))) {
            var spawn = MapVariablesWorldComponent.KEY.get(overworld).getSpectatorSpawnPos();
            joining.changeGameMode(GameMode.SPECTATOR);
            joining.teleportTo(new TeleportTarget(overworld, spawn.pos, Vec3d.ZERO, spawn.yaw, spawn.pitch, TeleportTarget.NO_OP));
        }

        PlayerItem.applyItemState(joining, overworld);
        LastStand.onJoin(joining);
    }

    private static void onPlayerLeave(ServerPlayerEntity player) {
        UsernamePrefixes.setStreamerMode(player.getUuid(), false);

        if (!player.isSpectator()) {
            var world = player.getServerWorld().getServer().getOverworld();
            WatheExtendedWorldComponent.KEY.get(world).clearKilledPlayersUUID(player.getUuid());
        }
    }
}
