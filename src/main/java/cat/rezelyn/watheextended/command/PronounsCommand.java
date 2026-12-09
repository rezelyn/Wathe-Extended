package cat.rezelyn.watheextended.command;

import cat.rezelyn.orelib.api.network.ServerConfigs;
import cat.rezelyn.watheextended.WatheExtendedServerConfig;
import cat.rezelyn.watheextended.network.config.pronouns.PronounsManager;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.command.argument.EntityArgumentType;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

import java.io.UncheckedIOException;
import java.util.UUID;

public final class PronounsCommand {

    private PronounsCommand() {
    }

    public static void register(CommandDispatcher<ServerCommandSource> dispatcher) {
        dispatcher.register(CommandManager.literal("pronouns")
                .then(CommandManager.literal("set")
                        .then(CommandManager.argument("field", StringArgumentType.string())
                                .executes(context -> {
                                    ServerPlayerEntity player = context.getSource().getPlayerOrThrow();
                                    return setPronouns(context.getSource(), player, StringArgumentType.getString(context, "field"));
                                })
                        .then(CommandManager.argument("target", EntityArgumentType.player())
                                .executes(context -> {
                                    ServerCommandSource source = context.getSource();
                                    ServerPlayerEntity target = EntityArgumentType.getPlayer(context, "target");

                                    if (!source.hasPermissionLevel(2) && source.getEntity() != target) {
                                        throw new SimpleCommandExceptionType(Text.translatable("commands.generic.permission")).create();
                                    }

                                    return setPronouns(source, target, StringArgumentType.getString(context, "field"));
                                }))))
                .then(CommandManager.literal("clear")
                        .executes(context -> {
                            ServerPlayerEntity player = context.getSource().getPlayerOrThrow();
                            UUID uuid = player.getUuid();
                            save(uuid, "");

                            broadcastAll(context.getSource(), uuid, "");
                            context.getSource().sendFeedback(() -> Text.translatable("command.watheextended.pronouns.cleared"), false);

                            return 1;
                        })
                        .then(CommandManager.argument("targets", EntityArgumentType.entities()).requires(source -> source.hasPermissionLevel(2))
                                .executes(context -> {
                                    for (ServerPlayerEntity player : EntityArgumentType.getPlayers(context, "targets")) {
                                        UUID uuid = player.getUuid();
                                        save(uuid, "");

                                        broadcastAll(context.getSource(), uuid, "");
                                        context.getSource().sendFeedback(() -> Text.translatable(
                                                                                                "command.watheextended.pronouns.cleared_other",
                                                                                                player.getName()), true);
                                    }

                                    return 1;
                                }))));
    }

    private static void save(UUID uuid, String value) throws CommandSyntaxException {
        try {
            WatheExtendedServerConfig.PRONOUNS.save(uuid, value);
        } catch (UncheckedIOException failure) {
            throw new SimpleCommandExceptionType(Text.translatable("command.watheextended.pronouns.save_failed")).create();
        }
    }

    private static int setPronouns(ServerCommandSource source, ServerPlayerEntity target, String value) throws CommandSyntaxException {
        String raw = value.trim();
        UUID uuid = target.getUuid();
        save(uuid, raw);
        String pronouns = WatheExtendedServerConfig.PRONOUNS.serverValue(uuid);

        broadcastAll(source, uuid, pronouns);

        if (source.getEntity() == target) {
            source.sendFeedback(() -> Text.translatable("command.watheextended.pronouns.set", pronouns), false);
        } else {
            source.sendFeedback(() -> Text.translatable(
                                    "command.watheextended.pronouns.set_other", target.getName(), pronouns), true);
        }

        return 1;
    }

    public static void broadcastAll(ServerCommandSource source, UUID uuid, String pronouns) {
        if (source.getServer() == null) return;

        PronounsManager.SyncPayload payload = new PronounsManager.SyncPayload(uuid, pronouns);
        source.getServer().execute(() -> {
            ServerConfigs.invalidate(WatheExtendedServerConfig.ID);
            for (ServerPlayerEntity player : source.getServer().getPlayerManager().getPlayerList()) {
                ServerPlayNetworking.send(player, payload);
            }
        });
    }
}
