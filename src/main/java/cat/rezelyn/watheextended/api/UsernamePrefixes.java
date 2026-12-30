package cat.rezelyn.watheextended.api;

import cat.rezelyn.watheextended.WatheExtended;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.network.packet.s2c.play.PlayerListS2CPacket;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public final class UsernamePrefixes {

    private static final Set<UUID> STREAMING = new HashSet<>();

    private UsernamePrefixes() {
    }

    public static boolean hasPrefix(ServerPlayerEntity player) {
        return player.hasPermissionLevel(1) || STREAMING.contains(player.getUuid());
    }

    public static MutableText apply(ServerPlayerEntity player, Text username) {
        MutableText name = Text.empty();
        if (player.hasPermissionLevel(3)) name.append(Text.literal("[ADMIN] ").formatted(Formatting.RED));
        else if (player.hasPermissionLevel(1)) name.append(Text.literal("[HOST] ").formatted(Formatting.BLUE));
        if (STREAMING.contains(player.getUuid())) name.append(Text.literal("[LIVE] ").formatted(Formatting.DARK_PURPLE));
        return name.append(username);
    }

    public static void setStreamerMode(UUID playerId, boolean enabled) {
        if (enabled) STREAMING.add(playerId);
        else STREAMING.remove(playerId);
    }

    public static void refresh(ServerPlayerEntity player) {
        player.server.getPlayerManager().sendToAll(new PlayerListS2CPacket(PlayerListS2CPacket.Action.UPDATE_DISPLAY_NAME, player));
    }

    public record StreamerModePayload(boolean enabled) implements CustomPayload {
        public static final Id<StreamerModePayload> ID = new Id<>(WatheExtended.id("streamer_mode"));
        public static final PacketCodec<RegistryByteBuf, StreamerModePayload> CODEC =
                PacketCodec.tuple(PacketCodecs.BOOL, StreamerModePayload::enabled, StreamerModePayload::new);

        @Override
        public Id<? extends CustomPayload> getId() {
            return ID;
        }
    }

}
