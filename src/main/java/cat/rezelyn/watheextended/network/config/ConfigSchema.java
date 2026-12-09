package cat.rezelyn.watheextended.network.config;

import cat.rezelyn.orelib.api.network.RuntimeSetting;
import cat.rezelyn.orelib.api.network.ServerConfigSchema;
import cat.rezelyn.orelib.api.network.ServerConfigs;
import cat.rezelyn.orelib.api.network.ServerPresetProvider;
import cat.rezelyn.orelib.api.setting.SettingKey;
import cat.rezelyn.orelib.api.setting.Validation;
import cat.rezelyn.watheextended.WatheExtendedServerConfig;
import cat.rezelyn.watheextended.api.ModifiersId;
import cat.rezelyn.watheextended.api.RolesId;
import cat.rezelyn.watheextended.api.config.AddonOption;
import cat.rezelyn.watheextended.api.config.AddonSources;
import cat.rezelyn.watheextended.game.ItemCooldowns;
import cat.rezelyn.watheextended.game.ItemPrices;
import cat.rezelyn.watheextended.network.*;
import cat.rezelyn.watheextended.network.config.preset.PresetManager;
import cat.rezelyn.watheextended.network.config.preset.PresetSlots;
import cat.rezelyn.watheextended.network.config.pronouns.PronounsManager;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.serialization.Codec;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.world.World;

import java.util.*;
import java.util.function.*;

public final class ConfigSchema {

    static final ServerConfigSchema<ServerPlayerEntity> SCHEMA = new ServerConfigSchema<>(WatheExtendedServerConfig.ID);
    private static final Set<String> DYNAMIC = new HashSet<>();
    private static final Set<String> COMMANDS = new HashSet<>();

    private static final Map<String, Predicate<World>> ADDON = new LinkedHashMap<>();

    private static final Consumer<ServerPlayerEntity> REFRESH_PRESET_SHOP = player -> {
        ItemPrices.applyAll();
        ItemCooldowns.applyAll();
    };
    private static final ThreadLocal<Boolean> shopRefreshDeferred = new ThreadLocal<>();

    public static <T> T applyPresetEntry(ServerPresetProvider<?> provider, Supplier<T> apply) {
        if (provider.afterLoad() != REFRESH_PRESET_SHOP || shopRefreshDeferred.get() != null) return apply.get();
        shopRefreshDeferred.set(true);
        try {
            return apply.get();
        } finally {
            shopRefreshDeferred.remove();
        }
    }

    public static boolean isShopRefreshDeferred() {
        return shopRefreshDeferred.get() != null;
    }
    private ConfigSchema() {
    }

    public static void register() {
        SCHEMA.register(WatheExtendedServerConfig.PRONOUNS.key(), Codec.STRING, player -> true, player -> true, player ->
                WatheExtendedServerConfig.PRONOUNS.serverValue(player.getUuid()), (player, pronouns) -> {

            String trimmedPronouns = pronouns.strip();
            return trimmedPronouns.length() <= PronounsManager.MAX_LENGTH
                    ? Validation.accepted(trimmedPronouns)
                    : Validation.rejected(Text.literal("Pronouns are too long."));
        }, ServerNetworking::setPronouns);

        SCHEMA.registerRuntime(WatheExtendedServerConfig.UNAVAILABLE_ADDON_SETTINGS, player -> true, player ->
                unavailableAddon(world(player)));

        SCHEMA.register(PresetSlots.KEY, PresetSlots.CODEC, ConfigSchema::canManage, ConfigSchema::canManage,
                player -> PresetSlots.snapshot(world(player)), (player, patch) -> patch.merge(world(player)),
                (player, slots) -> slots.apply(world(player)));
        ServerConfigs.register(SCHEMA);

        var presetDir = FabricLoader.getInstance().getConfigDir().resolve("watheextended").resolve("presets");
        ServerConfigs.registerPresets(presetProvider(presetDir));

        ServerLifecycleEvents.SERVER_STARTED.register(server -> {
            registerMembers(RolesId.get(), WatheExtendedServerConfig::roleEnabledKey,
                    WatheExtendedServerConfig.HML_DISABLED_ROLES, AddonSources.DISABLED_ROLES);
            registerMembers(ModifiersId.get(), WatheExtendedServerConfig::modifierEnabledKey,
                    WatheExtendedServerConfig.HML_DISABLED_MODIFIERS, AddonSources.DISABLED_MODIFIERS);

            ConfigEntries.registerChances(DYNAMIC);

            refreshCommands(CommandSettings.snapshot(server.getOverworld()).keySet());
        });

        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            DYNAMIC.forEach(SCHEMA::unregister);
            DYNAMIC.clear();
            refreshCommands(Set.of());
        });
    }

    static ServerPresetProvider<ServerPlayerEntity> presetProvider(java.nio.file.Path directory) {
        return new ServerPresetProvider<>(SCHEMA.id(),
                player -> new PresetManager(directory, player.getGameProfile().getName(), player.getUuid(),
                        Set.copyOf(RolesId.get()), Set.copyOf(ModifiersId.get())),
                ConfigSchema::canManage, player -> player.getGameProfile().getName(),
                REFRESH_PRESET_SHOP, (player, key) -> !key.equals(WatheExtendedServerConfig.PRONOUNS.key().id()));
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

    public static <T> void global(WatheExtendedServerConfig.FileSetting<T> setting) {
        global(setting.runtime(), setting::serverValue, setting::save);
    }

    public static <T> void global(WatheExtendedServerConfig.FileSetting<T> setting, Runnable afterSave) {
        global(setting.runtime(), setting::serverValue, value -> {
            setting.save(value);
            afterSave.run();
        });
    }

    public static <T> void editorGlobal(WatheExtendedServerConfig.FileSetting<T> setting) {
        editorGlobal(setting.runtime(), setting::serverValue, setting::save);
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

    public static <T> void bind(RuntimeSetting<T> setting, boolean gameplay, Function<World, T> read, BiConsumer<World, T> write) {
        Function<ServerPlayerEntity, T> reader = player -> read.apply(world(player));
        BiConsumer<ServerPlayerEntity, T> writer = (player, value) -> write.accept(world(player), value);
        if (gameplay) {
            SCHEMA.register(setting, player -> true, ConfigSchema::canManage, reader, (player, value) -> Validation.accepted(value), writer);
        } else {
            SCHEMA.register(setting.key(), setting.codec(), player -> true, ConfigSchema::canManage, reader,
                    (player, value) -> Validation.accepted(value), writer);
        }
    }

    public static <T> void registerAddon(RuntimeSetting<T> setting,
                                         Predicate<World> available,
                                         Function<World, T> read,
                                         BiConsumer<World, T> write) {
        SCHEMA.register(setting, player -> true, player -> canManage(player) && available.test(world(player)),
                player -> read.apply(world(player)), (player, value) -> Validation.accepted(value),
                (player, value) -> write.accept(world(player), value));
        ADDON.put(setting.key().id(), available);
    }

    static void unregisterAddon(String id) {
        SCHEMA.unregister(id);
        ADDON.remove(id);
    }

    static List<String> unavailableAddon(World world) {
        return ADDON.entrySet().stream().filter(entry -> !entry.getValue().test(world))
                .map(Map.Entry::getKey).toList();
    }

    public static void membership(RuntimeSetting<List<String>> setting, AddonOption<List<String>> binding) {
        ADDON.put(setting.key().id(), world -> binding.available(world, setting.key().type()));
        SCHEMA.registerRuntime(setting, player -> true, player -> AddonSources.members(setting, binding));
    }

    private static void registerMembers(List<String> ids,
                                        Function<String, SettingKey<Boolean>> keyFor,
                                        RuntimeSetting<List<String>> setting,
                                        AddonOption<List<String>> binding) {
        for (String id : ids) {
            var key = keyFor.apply(id);
            if (!DYNAMIC.add(key.id())) continue;
            SCHEMA.register(key, Codec.BOOL, player -> true,
                    player -> canManage(player) && binding.available(world(player), setting.key().type()),
                    player -> !AddonSources.members(setting, binding).contains(id),
                    (player, enabled) -> Validation.accepted(enabled),
                    (player, enabled) -> {
                        var current = binding.read(world(player), setting.key().type(), null);
                        if (current == null) throw new IllegalStateException("Could not read the disabled list for " + id);
                        if (enabled == !current.contains(id)) return;
                        var disabled = new ArrayList<>(current);
                        if (enabled) disabled.removeIf(id::equals);
                        else disabled.add(id);
                        binding.write(world(player), setting.key().type(), disabled);
                    });
        }
    }

    public static void refreshCommands(Set<String> keys) {
        COMMANDS.removeIf(key -> !keys.contains(key) && SCHEMA.unregister(key));
        for (String key : keys) {
            if (!COMMANDS.add(key)) continue;
            SCHEMA.register(WatheExtendedServerConfig.commandWireKey(key), Codec.STRING, player -> true,
                    ConfigSchema::canManage,
                    player -> CommandSettings.read(world(player), key),
                    (player, raw) -> Validation.accepted(CommandSettings.normalize(key, raw)),
                    (player, normalized) -> {
                        var level = world(player);
                        var source = player.getCommandSource().withWorld(level).withLevel(4).withSilent();
                        try {
                            if (level.getServer()
                                    .getCommandManager()
                                    .getDispatcher()
                                    .execute(CommandSettings.command(key, normalized), source) <= 0)
                                throw new IllegalArgumentException("The command did not apply this setting.");
                        } catch (CommandSyntaxException exception) {
                            throw new IllegalArgumentException(exception.getMessage(), exception);
                        }
                    });
        }
    }
}
