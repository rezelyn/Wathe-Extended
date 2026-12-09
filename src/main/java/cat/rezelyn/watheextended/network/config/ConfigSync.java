package cat.rezelyn.watheextended.network.config;

import cat.rezelyn.orelib.api.network.ServerConfigs;
import cat.rezelyn.watheextended.WatheExtendedServerConfig;
import java.util.List;
import java.util.Map;

import net.minecraft.server.world.ServerWorld;

/** Propagates gameplay changes and tracks edits made outside the configuration screen. */
public final class ConfigSync {
  private static List<String> disabledRoles = List.of();
  private static List<String> disabledModifiers = List.of();
  private static List<String> unavailableAddons = List.of();
  private static Map<String, String> commands = Map.of();

  private ConfigSync() {}

  public static void tick(ServerWorld world) {
    if (world.getTime() % 20 != 0) return;
    var roles = WatheExtendedServerConfig.disabledRolesOnServer();
    var modifiers = WatheExtendedServerConfig.disabledModifiersOnServer();
    var latest = CommandSettings.snapshot(world);
    boolean membershipChanged = !disabledRoles.equals(roles) || !disabledModifiers.equals(modifiers);
    boolean commandsChanged = !commands.equals(latest);
    if (membershipChanged) {
      disabledRoles = List.copyOf(roles);
      disabledModifiers = List.copyOf(modifiers);
    }
    if (commandsChanged) {
      commands = latest;
      ConfigSchema.refreshCommands(latest.keySet());
    }
    boolean availabilityChanged = false;
    if (world.getServer().getCurrentPlayerCount() > 0) {
      var missing = ConfigSchema.unavailableAddon(world);
      availabilityChanged = !unavailableAddons.equals(missing);
      unavailableAddons = missing;
    }
    if (membershipChanged || commandsChanged || availabilityChanged) ServerConfigs.invalidate(WatheExtendedServerConfig.ID);
  }
}
