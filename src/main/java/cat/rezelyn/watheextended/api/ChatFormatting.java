package cat.rezelyn.watheextended.api;

import dev.doctor4t.wathe.cca.GameWorldComponent;
import net.fabricmc.fabric.api.message.v1.ServerMessageEvents;
import net.minecraft.network.message.MessageType;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public final class ChatFormatting {

    private ChatFormatting() {
    }

    public static void register() {
        ServerMessageEvents.ALLOW_CHAT_MESSAGE.register((message, sender, params) -> {
            if (!isBlocked(sender)) {
                send(sender, formatPlayerMessage(sender, message.getContent(), sender.isSpectator()));
                sender.server.logChatMessage(message.getContent(), params, sender.isSpectator() ? "Spectators" : null);
            }

            return false;
        });

        ServerMessageEvents.ALLOW_COMMAND_MESSAGE.register((message, source, params) -> {
            ServerPlayerEntity sender = source.getPlayer();
            if (sender == null || !sender.isSpectator() || !params.type().matchesKey(MessageType.EMOTE_COMMAND)) return true;

            send(sender, spectatorTag().append(params.applyChatDecoration(message.getContent()).copy().formatted(Formatting.GRAY)));
            sender.server.logChatMessage(message.getContent(), params, "Spectators");
            return false;
        });
    }

    public static boolean isBlocked(ServerPlayerEntity player) {
        return GameWorldComponent.KEY.get(player.getServerWorld()).isRunning() && !player.hasPermissionLevel(2) && !player.isSpectator();
    }

    public static Text formatPlayerMessage(ServerPlayerEntity sender, Text content, boolean spectatorChat) {
        Formatting textColor = spectatorChat ? Formatting.GRAY : Formatting.WHITE;

        return (spectatorChat ? spectatorTag() : Text.empty())
                .append(UsernamePrefixes.apply(sender, Text.literal(sender.getNameForScoreboard()).formatted(textColor)))
                .append(Text.literal(" » ").formatted(spectatorChat ? Formatting.DARK_GRAY : Formatting.GRAY))
                .append(content.copy().formatted(textColor));
    }

    private static MutableText spectatorTag() {
        return Text.empty().append(Text.literal("(Spectators) ").formatted(Formatting.DARK_GRAY));
    }

    private static void send(ServerPlayerEntity sender, Text message) {
        for (ServerPlayerEntity recipient : sender.server.getPlayerManager().getPlayerList()) {
            if (!sender.isSpectator() || recipient.isSpectator()) recipient.sendMessage(message);
        }
    }
}
