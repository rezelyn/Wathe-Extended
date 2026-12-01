package cat.rezelyn.watheextended.network;

import cat.rezelyn.orelib.api.network.RuntimeSetting;
import cat.rezelyn.orelib.api.network.ServerConfigSchema;
import cat.rezelyn.orelib.api.network.ServerConfigs;
import cat.rezelyn.orelib.api.network.ServerPresetProvider;
import cat.rezelyn.orelib.api.setting.SettingKey;
import cat.rezelyn.orelib.api.setting.Validation;
import cat.rezelyn.watheextended.WatheExtendedServerConfig;
import cat.rezelyn.watheextended.api.ModifiersId;
import cat.rezelyn.watheextended.api.RolesId;
import cat.rezelyn.watheextended.api.config.hml.ConfigHelper;
import cat.rezelyn.watheextended.game.ItemCooldowns;
import cat.rezelyn.watheextended.game.ItemPrices;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.serialization.Codec;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.world.World;

public final class ConfigSchema {
  private static final String PRONOUNS = "player.pronouns";
  private static final ServerConfigSchema<ServerPlayerEntity> SCHEMA =
      new ServerConfigSchema<>(ConfigSettings.ID);
  private static final Set<String> dynamicSettings = new HashSet<>();
  private static final Set<String> commands = new HashSet<>();

  private ConfigSchema() {}

  static void register() {
    SCHEMA.register(
        SettingKey.of(PRONOUNS, String.class),
        Codec.STRING,
        p -> true,
        p -> true,
        p -> PronounsManager.get(p.getUuid()),
        (p, value) -> {
          String clean = value.strip();
          return clean.length() <= PronounsManager.MAX_LENGTH
              ? Validation.accepted(clean)
              : Validation.rejected(Text.literal("Pronouns are too long."));
        },
        ServerNetworking::setPronouns);
    ServerConfigs.register(SCHEMA);
    var directory =
        FabricLoader.getInstance().getConfigDir().resolve("watheextended").resolve("presets");
    ServerConfigs.registerPresets(
        new ServerPresetProvider<ServerPlayerEntity>(
            SCHEMA.id(),
            p ->
                new PresetManager(
                    directory,
                    p.getGameProfile().getName(),
                    p.getUuid(),
                    Set.copyOf(RolesId.get()),
                    Set.copyOf(ModifiersId.get())),
            ConfigSchema::canManage,
            p -> p.getGameProfile().getName(),
            p -> {
              WatheExtendedServerConfig.save();
              ItemPrices.applyAll();
              ItemCooldowns.applyAll();
            },
            (p, key) -> !key.equals(PRONOUNS)));

    ServerLifecycleEvents.SERVER_STARTED.register(server -> {
      registerMembers(RolesId.get(), "role.enabled.", ConfigHelper::readDisabledRoles, ConfigHelper::setDisabledRoles);
      registerMembers(ModifiersId.get(), "modifier.enabled.", ConfigHelper::readDisabledModifiers, ConfigHelper::setDisabledModifiers);
      ConfigEntries.registerChances(dynamicSettings);
      refreshCommands(CommandSettings.snapshot(server.getOverworld()).keySet());
    });
    ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
      dynamicSettings.forEach(SCHEMA::unregister);
      dynamicSettings.clear();
      refreshCommands(Set.of());
    });
  }

  private static ServerWorld world(ServerPlayerEntity player) {
    return player.getServerWorld().getServer().getOverworld();
  }

  private static boolean canManage(ServerPlayerEntity player) {
    return player.hasPermissionLevel(2);
  }

  public static <T> Optional<Codec<T>> codec(SettingKey<T> key) {
    return SCHEMA.codec(key);
  }

  public static <T> void global(RuntimeSetting<T> setting, Supplier<T> read, Consumer<T> write) {
    bind(setting, true, world -> read.get(), (world, value) -> write.accept(value));
  }

  public static <T> void editorGlobal(RuntimeSetting<T> setting, Supplier<T> read, Consumer<T> write) {
    bind(setting, false, world -> read.get(), (world, value) -> write.accept(value));
  }

  public static <T> void world(RuntimeSetting<T> setting, Function<World, T> read, BiConsumer<World, T> write) {
    bind(setting, true, read, write);
  }

  public static <T> void editorWorld(RuntimeSetting<T> setting, Function<World, T> read, BiConsumer<World, T> write) {
    bind(setting, false, read, write);
  }

  static <T> void bind(RuntimeSetting<T> setting, boolean gameplay, Function<World, T> read, BiConsumer<World, T> write) {
    Function<ServerPlayerEntity, T> reader = player -> read.apply(world(player));
    BiConsumer<ServerPlayerEntity, T> writer = (player, value) -> write.accept(world(player), value);
    if (gameplay) {
      SCHEMA.register(setting, p -> true, ConfigSchema::canManage, reader, (p, v) -> Validation.accepted(v), writer);
    } else {
      SCHEMA.register(setting.key(), setting.codec(), p -> true, ConfigSchema::canManage, reader,
          (p, v) -> Validation.accepted(v), writer);
    }
  }

  public static void membership(RuntimeSetting<List<String>> setting, Supplier<List<String>> read) {
    SCHEMA.registerRuntime(setting, p -> true, p -> read.get());
  }

  static List<String> disabledRoles(ServerWorld world) {
    return ConfigHelper.readDisabledRoles();
  }

  static List<String> disabledModifiers(ServerWorld world) {
    return ConfigHelper.readDisabledModifiers();
  }

  private static void registerMembers(List<String> ids, String prefix, Supplier<List<String>> read,
      Consumer<List<String>> write) {
    for (String id : ids) {
      if (!dynamicSettings.add(prefix + id)) continue;
      SCHEMA.register(
          SettingKey.of(prefix + id, Boolean.class),
          Codec.BOOL,
          p -> true,
          ConfigSchema::canManage,
          p -> !read.get().contains(id),
          (p, enabled) -> Validation.accepted(enabled),
          (p, enabled) -> {
            var disabled = new ArrayList<>(read.get());
            if (enabled) disabled.removeIf(id::equals);
            else if (!disabled.contains(id)) disabled.add(id);
            write.accept(disabled);
          });
    }
  }

  static void refreshCommands(Set<String> keys) {
    commands.removeIf(key -> !keys.contains(key) && SCHEMA.unregister(key));
    for (String key : keys) {
      if (!commands.add(key)) continue;
      SCHEMA.register(
          SettingKey.of(key, String.class),
          Codec.STRING,
          p -> true,
          ConfigSchema::canManage,
          p -> CommandSettings.read(world(p), key),
          (p, raw) -> Validation.accepted(CommandSettings.normalize(key, raw)),
          (p, normalized) -> {
            var level = world(p);
            var source = p.getCommandSource().withWorld(level).withLevel(4).withSilent();
            try {
              if (level
                      .getServer()
                      .getCommandManager()
                      .getDispatcher()
                      .execute(CommandSettings.command(key, normalized), source)
                  <= 0)
                throw new IllegalArgumentException("The command did not apply this setting.");
            } catch (CommandSyntaxException exception) {
              throw new IllegalArgumentException(exception.getMessage(), exception);
            }
          });
    }
  }
}
