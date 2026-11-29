package cat.rezelyn.watheextended.network;

import cat.rezelyn.orelib.api.network.ServerConfigs;
import java.util.List;
import java.util.Map;
import net.minecraft.server.world.ServerWorld;

/** Propagates gameplay changes and tracks edits made outside the configuration screen. */
public final class ConfigSync {
  private static List<String> disabledRoles = List.of();
  private static List<String> disabledModifiers = List.of();
  private static Map<String, String> commands = Map.of();

  private ConfigSync() {}

  public static void tick(ServerWorld world) {
    if (world.getTime() % 20 != 0) return;
    var roles = ConfigSchema.disabledRoles(world);
    var modifiers = ConfigSchema.disabledModifiers(world);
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
    if (membershipChanged || commandsChanged) ServerConfigs.invalidate(ConfigSettings.ID);
  }
}
