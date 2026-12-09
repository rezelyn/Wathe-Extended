package cat.rezelyn.watheextended.client.screen;

import cat.rezelyn.watheextended.client.WatheExtendedClientConfig;
import cat.rezelyn.watheextended.WatheExtendedServerConfig;


import cat.rezelyn.orelib.api.config.ConfigBuilder;
import cat.rezelyn.orelib.api.config.ConfigCatalogue;
import cat.rezelyn.orelib.api.config.OreConfig;
import cat.rezelyn.orelib.api.config.OreScreen;
import cat.rezelyn.orelib.api.model.CategoryDefinition;
import cat.rezelyn.orelib.api.model.GroupDefinition;
import cat.rezelyn.orelib.api.model.EntryDefinition;
import cat.rezelyn.orelib.api.network.ClientConfigEditor;
import cat.rezelyn.orelib.api.network.ClientConfigNetwork;
import cat.rezelyn.orelib.api.setting.SettingKey;
import cat.rezelyn.watheextended.client.render.icon.IconRenderer;
import cat.rezelyn.watheextended.client.screen.config.*;
import cat.rezelyn.watheextended.network.config.ConfigSchema;
import com.mojang.serialization.Codec;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

import java.math.BigDecimal;
import java.util.*;

public final class ConfigScreen {

    private static final Set<String> BASE_ROLES = Set.of(
            "civilian",
            "killer",
            "vigilante",
            "discovery_civilian",
            "loose_end",
            "secret_killer");

    private static final Set<String> INSTINCT = Set.of(
            WatheExtendedServerConfig.INSTINCT_CAPACITY.key().id(),
            WatheExtendedServerConfig.INSTINCT_DRAIN_RATE.key().id(),
            WatheExtendedServerConfig.INSTINCT_RELOAD_RATE.key().id());

    private static final Set<String> PRESET_IGNORED = Set.of(
            WatheExtendedServerConfig.PRONOUNS.key().id(),
            WatheExtendedServerConfig.HML_DISABLED_ROLES.key().id(),
            WatheExtendedServerConfig.HML_DISABLED_MODIFIERS.key().id());

    private ConfigScreen() {
    }

    private static boolean isOp() {
        var player = MinecraftClient.getInstance().player;
        return player != null && player.hasPermissionLevel(2);
    }

    public static Screen create(Screen parent) {
        boolean op = isOp();

        Text title = Text.translatable("gui.watheextended.config.title");
        ConfigBuilder builder = OreConfig.builder(parent, title)
                .category("client", category -> ClientCategory.build(category, op));

        if (op) {
            builder.category("game", GameCategory::build)
                    .category("map", MapCategory::build)
                    .category("items", ItemsCategory::build)
                    .category("roles", category -> RolesCategory.build(category, BASE_ROLES))
                    .category("modifiers", ModifiersCategory::build);
        }

        var catalogue = builder.catalogue();
        var network = new ClientConfigNetwork(WatheExtendedServerConfig.ID);
        catalogue.settings().forEach(setting -> registerRemote(network, setting.key()));

        var editor = network.open(catalogue, capability -> capability.equals("op") && isOp());

        try {
            var screen = OreConfig
                    .advanced(parent, title)
                    .categories(catalogue.categories())
                    .factoryDefaults(catalogue.factoryDefaults())
                    .session(editor.session())
                    .presets(editor.presetConfiguration(id -> !PRESET_IGNORED.contains(id))).build();

            var presentation = new Presentation(catalogue, editor, screen);
            presentation.update();
            screen.setTickAction(presentation::update);
            screen.setCloseCallback(editor::close);

            return screen.asScreen();
        } catch (RuntimeException failure) {
            editor.close();
            throw failure;
        }
    }

    private static <T> void registerRemote(ClientConfigNetwork network, SettingKey<T> key) {
        String id = key.id();
        if (id.startsWith("client.")) {
            return;
        }

        var shared = ConfigSchema.codec(key);
        if (shared.isPresent() && !INSTINCT.contains(id)) {
            network.remote(key, shared.get());
            return;
        }

        Codec<?> codec;
        if (WatheExtendedServerConfig.isMembershipKey(id)) {
            codec = Codec.BOOL;
        } else if (INSTINCT.contains(id)) {
            codec = Codec.STRING.xmap(raw -> Float.parseFloat(raw) / 20f, seconds -> Float.toString(seconds * 20f));
        } else if (key.type() == Float.class) {
            codec = Codec.STRING.xmap(Float::valueOf, Object::toString);
        } else if (key.type() == Integer.class) {
            codec = Codec.STRING.xmap(raw -> new BigDecimal(raw).intValueExact(), Object::toString);
        } else if (key.type() == Boolean.class) {
            codec = Codec.STRING.xmap(ConfigScreen::parseBoolean, Object::toString);
        } else {
            codec = Codec.STRING;
        }

        bind(network, key, codec);
    }

    private static boolean parseBoolean(String value) {
        if ("true".equalsIgnoreCase(value)) {
            return true;
        }
        if ("false".equalsIgnoreCase(value)) {
            return false;
        }

        throw new IllegalArgumentException("Invalid boolean " + value);
    }

    @SuppressWarnings("unchecked")
    private static <T> void bind(ClientConfigNetwork network, SettingKey<T> key, Codec<?> codec) {
        network.remote(key, (Codec<T>) codec);
    }

    static EntryDefinition explainUnavailable(EntryDefinition entry, Set<String> missing) {
        if (entry instanceof EntryDefinition.Value<?> value) {
            var reason = WatheExtendedServerConfig.unavailableAddonReason(value.setting().key().id(), missing);
            if (reason.isPresent()) return disabledRow(value, reason.get());
        }
        return entry;
    }

    private static <T> EntryDefinition.Value<T> disabledRow(EntryDefinition.Value<T> row, Text reason) {
        return new EntryDefinition.Value<>(row.id(), row.title(), reason, row.setting(), context -> false, row.controller());
    }

    private static final class Presentation {
        private final ConfigCatalogue catalogue;
        private final ClientConfigEditor editor;
        private final OreScreen screen;
        private final Map<String, Boolean> indicators = new HashMap<>();
        private Set<String> unavailable = Set.of();

        private long version = -1;
        private Boolean operator, supported, presets;

        Presentation(ConfigCatalogue catalogue, ClientConfigEditor editor, OreScreen screen) {
            this.catalogue = catalogue;
            this.editor = editor;
            this.screen = screen;
        }

        void update() {
            boolean op = isOp();
            boolean server = editor.supported();
            boolean hasPresets = editor.presetsSupported();

            if (!Objects.equals(operator, op) || !Objects.equals(presets, hasPresets)) {
                screen.setCategoryVisibility(id -> id.equals("client")
                        || (op && (!id.equals("orelib:presets")
                        || hasPresets)));

                if (operator != null && operator != op) {
                    editor.refresh();
                }

                operator = op;
                presets = hasPresets;
            }

            if (!Objects.equals(supported, server)) {
                supported = server;
                screen.setHostNotice(server
                        || MinecraftClient.getInstance().player == null
                        ? Text.empty() : Text.literal("Server configuration unavailable."));
            }

            var missing = new HashSet<>(WatheExtendedServerConfig.UNAVAILABLE_ADDON_SETTINGS.get());
            missing.addAll(WatheExtendedClientConfig.unavailableAddonSettings());
            boolean changed = !unavailable.equals(missing);
            if (!changed && version == editor.session().version()) return;
            version = editor.session().version();
            unavailable = missing;

            var categories = new ArrayList<CategoryDefinition>();
            for (var category : catalogue.categories()) {
                var items = new ArrayList<CategoryDefinition.PageItem>();
                for (var item : category.items()) {
                    if (item instanceof CategoryDefinition.GroupItem(GroupDefinition group)) {
                        Text label = group.title();
                        if (category.id().equals("roles") || category.id().equals("modifiers")) {
                            String id = group.id().substring(category.id().length() + 1);
                            var key = category.id().equals("roles") ? WatheExtendedServerConfig.roleEnabledKey(id) : WatheExtendedServerConfig.modifierEnabledKey(id);
                            boolean enabled = Boolean.TRUE.equals(editor.session().value(key).value());
                            if (!Objects.equals(indicators.put(group.id(), enabled), enabled)) changed = true;
                            label = Text.empty().append(IconRenderer.Bool(enabled)).append("  ").append(label);
                        }
                        var entries = group.entries().stream().map(entry -> explainUnavailable(entry, unavailable)).toList();
                        item = new CategoryDefinition.GroupItem(new GroupDefinition(group.id(), label,
                                group.description(), group.initiallyCollapsed(), entries));
                    } else if (item instanceof CategoryDefinition.EntryItem(var entry)) {
                        item = new CategoryDefinition.EntryItem(explainUnavailable(entry, unavailable));
                    }
                    items.add(item);
                }
                categories.add(CategoryDefinition.ordered(category.id(), category.title(), category.description(), items));
            }
            if (changed) {
                screen.replaceSettingCategories(categories, catalogue.factoryDefaults());
            }
        }
    }
}
