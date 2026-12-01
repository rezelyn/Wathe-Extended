package cat.rezelyn.watheextended.command;

import cat.rezelyn.watheextended.WatheExtendedServerConfig;
import cat.rezelyn.watheextended.component.WatheExtendedWorldComponent;
import cat.rezelyn.orelib.api.network.ServerConfigs;
import cat.rezelyn.watheextended.network.ConfigSettings;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;

public class GamemodeRulesCommand {

  private static int sync() {
    ServerConfigs.invalidate(ConfigSettings.ID);
    return 1;
  }

  public static void register(CommandDispatcher<ServerCommandSource> dispatcher) {
    /// PLAYER COLLISIONS
    dispatcher.register(
        CommandManager.literal("watheextended:enableCollisions")
            .requires(source -> source.hasPermissionLevel(2))
            .then(
                CommandManager.argument("enabled", BoolArgumentType.bool())
                    .executes(GamemodeRulesCommand::setPlayerCollisions)));
    /// WORLD PROTECTION
    dispatcher.register(
        CommandManager.literal("watheextended:enableWorldProtection")
            .requires(source -> source.hasPermissionLevel(2))
            .then(
                CommandManager.argument("enabled", BoolArgumentType.bool())
                    .executes(GamemodeRulesCommand::setWorldProtection)));
    /// ITEM BOUNDS CHECK
    dispatcher.register(
        CommandManager.literal("watheextended:enableItemBoundsCheck")
            .requires(source -> source.hasPermissionLevel(2))
            .then(
                CommandManager.argument("enabled", BoolArgumentType.bool())
                    .executes(GamemodeRulesCommand::setItemBoundsCheck)));
    /// JUMP MODE
    dispatcher.register(
        CommandManager.literal("watheextended:jumpMode")
            .requires(source -> source.hasPermissionLevel(2))
            .then(
                CommandManager.literal("DEFAULT")
                    .executes(
                        ctx -> {
                          WatheExtendedServerConfig.set("jumpMode", "DEFAULT");
                          return sync();
                        }))
            .then(
                CommandManager.literal("LOBBY")
                    .executes(
                        ctx -> {
                          WatheExtendedServerConfig.set("jumpMode", "LOBBY");
                          return sync();
                        }))
            .then(
                CommandManager.literal("EVERYWHERE")
                    .executes(
                        ctx -> {
                          WatheExtendedServerConfig.set("jumpMode", "EVERYWHERE");
                          return sync();
                        })));
    /// SHOOTER PUNISHMENTS
    dispatcher.register(
        CommandManager.literal("watheextended:shootInnocentPunishmentMode")
            .requires(source -> source.hasPermissionLevel(2))
            .then(
                CommandManager.literal("DEFAULT")
                    .executes(
                        ctx -> {
                          WatheExtendedServerConfig.set("shootInnocentPunishmentMode", "DEFAULT");
                          return sync();
                        }))
            .then(
                CommandManager.literal("PREVENT_PICKUP")
                    .executes(
                        ctx -> {
                          WatheExtendedServerConfig.set(
                              "shootInnocentPunishmentMode", "PREVENT_PICKUP");
                          return sync();
                        }))
            .then(
                CommandManager.literal("KILL_SHOOTER")
                    .executes(
                        ctx -> {
                          WatheExtendedServerConfig.set(
                              "shootInnocentPunishmentMode", "KILL_SHOOTER");
                          return sync();
                        }))
            .then(
                CommandManager.literal("KILL_BOTH")
                    .executes(
                        ctx -> {
                          WatheExtendedServerConfig.set("shootInnocentPunishmentMode", "KILL_BOTH");
                          return sync();
                        })));
  }

  private static int setPlayerCollisions(CommandContext<ServerCommandSource> context) {
    boolean enabled = BoolArgumentType.getBool(context, "enabled");
    ServerCommandSource source = context.getSource();
    try {
      WatheExtendedWorldComponent component =
          WatheExtendedWorldComponent.KEY.get(source.getWorld());
      component.setPlayerCollisionsEnabled(enabled);
    } catch (Throwable throwable) {
      return 0;
    }
    return sync();
  }

  private static int setWorldProtection(CommandContext<ServerCommandSource> context) {
    boolean enabled = BoolArgumentType.getBool(context, "enabled");
    ServerCommandSource source = context.getSource();
    try {
      WatheExtendedWorldComponent component =
          WatheExtendedWorldComponent.KEY.get(source.getWorld());
      component.setBlockInteractionsProtected(enabled);
    } catch (Throwable throwable) {
      return 0;
    }
    return sync();
  }

  private static int setItemBoundsCheck(CommandContext<ServerCommandSource> context) {
    boolean enabled = BoolArgumentType.getBool(context, "enabled");
    ServerCommandSource source = context.getSource();
    try {
      WatheExtendedWorldComponent component =
          WatheExtendedWorldComponent.KEY.get(source.getWorld());
      component.setItemBoundsCheckEnabled(enabled);
    } catch (Throwable throwable) {
      return 0;
    }
    return sync();
  }
}
