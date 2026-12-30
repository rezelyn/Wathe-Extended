package cat.rezelyn.watheextended.client;

import cat.rezelyn.orelib.api.config.ConfigFile;
import cat.rezelyn.orelib.api.config.StaticFieldConfig;
import cat.rezelyn.orelib.api.setting.SettingKey;
import cat.rezelyn.watheextended.api.config.AddonOption;
import cat.rezelyn.watheextended.client.api.InstinctClient;
import cat.rezelyn.watheextended.client.api.ProneClient;
import cat.rezelyn.watheextended.client.network.ClientNetworking;
import cat.rezelyn.watheextended.network.ServerNetworking.isLoaded;

import java.util.LinkedHashSet;
import java.util.Set;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Supplier;

import static cat.rezelyn.watheextended.api.config.AddonSources.*;

/** Client preferences and persistence in watheextended/client.json. */
public final class WatheExtendedClientConfig {

    private static final StaticFieldConfig CONFIG = ConfigFile.inConfigDir("watheextended/client.json").bindStaticFields(WatheExtendedClientConfig.class);

    private static boolean streamerMode = false;
    public static final LocalSetting<Boolean> STREAMER_MODE = file(
            "client.streamermode", Boolean.class, "streamerMode", () -> streamerMode);

    private static boolean showChatDuringGame = true;
    public static final LocalSetting<Boolean> SHOW_CHAT_DURING_GAME = file(
            "client.showchat", Boolean.class, "showChatDuringGame", () -> showChatDuringGame);

    public static final LocalSetting<Boolean> STAMINA_BAR = addon(
            "client.staminabar", Boolean.class, false, KINS_WATHE.field("EnableStaminaBar"));

    private static String instinctHudStyle = "HALF_LEFT";
    public static final LocalSetting<String> INSTINCT_HUD_STYLE = file(
            "client.instinct.hudstyle", String.class, "instinctHudStyle", () -> instinctHudStyle);

    private static float instinctHudOpacity = 0.25f;
    public static final LocalSetting<Float> INSTINCT_HUD_OPACITY = file(
            "client.instinct.hudopacity", Float.class, "instinctHudOpacity", () -> instinctHudOpacity);

    private static boolean alwaysShowInstinctHud = false;
    public static final LocalSetting<Boolean> ALWAYS_SHOW_INSTINCT_HUD = file(
            "client.instinct.hudalwaysshow", Boolean.class, "alwaysShowInstinctHud", () -> alwaysShowInstinctHud);

    private static String instinctMode = "HOLD";
    public static final LocalSetting<String> INSTINCT_MODE = file(
            "client.instinctmode", String.class, "instinctMode", () -> instinctMode);

    private static String proneMode = "TOGGLE";
    public static final LocalSetting<String> PRONE_MODE = file(
            "client.pronemode", String.class, "proneMode", () -> proneMode);

    public static final LocalSetting<Boolean> SCREEN_SHAKE = addon(
            "client.screenshake", Boolean.class, true, inverted(WATHE.field("disableScreenShake")));

    private static boolean showFog = true;
    public static final LocalSetting<Boolean> SHOW_FOG = file(
            "client.fog", Boolean.class, "showFog", () -> showFog);

    private static boolean showWatheHud = true;
    public static final LocalSetting<Boolean> SHOW_WATHE_HUD = file(
            "client.hud", Boolean.class, "showWatheHud", () -> showWatheHud);

    private static boolean showSnowflakes = true;
    public static final LocalSetting<Boolean> SHOW_SNOWFLAKES = file(
            "client.snowflakes", Boolean.class, "showSnowflakes", () -> showSnowflakes);

    public static final LocalSetting<Boolean> ULTRA_PERF_MODE = addon(
            "client.ultraperfmode", Boolean.class, false, WATHE.field("ultraPerfMode"));

    private static boolean showBoxBoundaries = false;
    public static final LocalSetting<Boolean> SHOW_BOX_BOUNDARIES = new LocalSetting<>(
            SettingKey.of("client.showboxboundaries", Boolean.class), showBoxBoundaries, () -> showBoxBoundaries, value -> showBoxBoundaries = value, () -> true);

    private static boolean showSpawnPositions = false;
    public static final LocalSetting<Boolean> SHOW_SPAWN_POSITIONS = new LocalSetting<>(
            SettingKey.of("client.showspawnpositions", Boolean.class), showSpawnPositions, () -> showSpawnPositions, value -> showSpawnPositions = value, () -> true);

    private static boolean showRtpSlots = false;
    public static final LocalSetting<Boolean> SHOW_RTP_SLOTS = new LocalSetting<>(
            SettingKey.of("client.showrtpslots", Boolean.class), showRtpSlots, () -> showRtpSlots, value -> showRtpSlots = value, () -> true);

    private static boolean showKeyAssignments = false;
    public static final LocalSetting<Boolean> SHOW_KEY_ASSIGNMENTS = new LocalSetting<>(
            SettingKey.of("client.showkeyassignments", Boolean.class), showKeyAssignments, () -> showKeyAssignments, value -> showKeyAssignments = value, () -> true);

    public static final SettingKey<Boolean> EMPTY_RTP_SLOTS = SettingKey.of("client.rtpSlotsEmpty", Boolean.class);

    private WatheExtendedClientConfig() {
    }

    public static void load() {
        CONFIG.load();
    }

    public record LocalSetting<T>(SettingKey<T> key, T defaultValue, Supplier<T> reader,
                                  Consumer<T> writer, BooleanSupplier availability) {
        public T get() {
            return reader.get();
        }

        public void set(T value) {
            writer.accept(value);
        }

        public boolean available() {
            return availability.getAsBoolean();
        }
    }

    private static <T> LocalSetting<T> file(String id, Class<T> type, String field, Supplier<T> read) {
        return new LocalSetting<>(SettingKey.of(id, type), read.get(), read, value -> {
            if (!CONFIG.set(field, value)) throw new IllegalArgumentException("Invalid value for " + field);
            if ("streamerMode".equals(field)) ClientNetworking.syncStreamerMode((Boolean) value);
            if ("instinctMode".equals(field)) InstinctClient.resetToggle();
            if ("proneMode".equals(field)) ProneClient.resetToggle();
        }, () -> true);
    }

    private static <T> LocalSetting<T> addon(String id, Class<T> type, T fallback, AddonOption<T> binding) {
        return new LocalSetting<>(SettingKey.of(id, type), fallback,
                () -> binding.read(null, type, fallback), value -> binding.write(null, type, value),
                () -> binding.available(null, type));
    }

    public static Set<String> unavailableAddonSettings() {
        var missing = new LinkedHashSet<String>();
        for (var option : java.util.List.of(SCREEN_SHAKE, ULTRA_PERF_MODE)) {
            if (!option.available()) missing.add(option.key().id());
        }
        if (isLoaded.KinsWathe && !STAMINA_BAR.available()) missing.add(STAMINA_BAR.key().id());
        return missing;
    }
}
