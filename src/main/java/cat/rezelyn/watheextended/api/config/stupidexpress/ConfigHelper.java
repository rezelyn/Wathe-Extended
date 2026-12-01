package cat.rezelyn.watheextended.api.config.stupidexpress;

import cat.rezelyn.watheextended.WatheExtendedServerConfig;
import cat.rezelyn.watheextended.game.utils.ConfigUtils;
import cat.rezelyn.watheextended.network.ConfigSchema;
import cat.rezelyn.watheextended.network.ConfigSettings;
import net.fabricmc.loader.api.FabricLoader;

public final class ConfigHelper {

  private static final String CONFIG_CLASS = "pro.fazeclan.river.stupid_express.StupidExpress";

  private ConfigHelper() {}

  public static boolean isLoaded() {
    return FabricLoader.getInstance().isModLoaded("stupid_express");
  }

  private static boolean readBoolServer(
      String topSection, String subSection, String field, boolean def) {
    try {
      Object cfg = ConfigUtils.getStaticField(CONFIG_CLASS, "CONFIG");
      Object section = ConfigUtils.getField(ConfigUtils.getField(cfg, topSection), subSection);
      return (boolean) ConfigUtils.getField(section, field);
    } catch (Throwable t) {
      return def;
    }
  }

  private static void writeBoolServer(
      String topSection, String subSection, String field, boolean value) throws Exception {
    Object cfg = ConfigUtils.getStaticField(CONFIG_CLASS, "CONFIG");
    Object section = ConfigUtils.getField(ConfigUtils.getField(cfg, topSection), subSection);
    ConfigUtils.setField(section, field, value);
    try {
      ConfigUtils.invoke(cfg, "save");
    } catch (Throwable ignored) {
    }
  }

  public static void registerEntries() {
    if (!isLoaded()) return;

    ConfigSchema.global(
        ConfigSettings.STUPIDEXPRESS_NECROMANCER_HAS_SHOP,
        () -> readBoolServer("rolesSection", "necromancerSection", "necromancerHasShop", false),
        ConfigHelper::setNecromancerHasShop);
    ConfigSchema.global(
        ConfigSettings.STUPIDEXPRESS_ARSONIST_KEEPS_GAME_GOING,
        () -> readBoolServer("rolesSection", "arsonistSection", "arsonistKeepsGameGoing", true),
        ConfigHelper::setArsonistKeepsGameGoing);
    ConfigSchema.global(
        ConfigSettings.STUPIDEXPRESS_AMNESIAC_KEEPS_GAME_GOING,
        () -> WatheExtendedServerConfig.amnesiacKeepsGameGoing,
        ConfigHelper::setAmnesiacKeepsGameGoing);
    ConfigSchema.global(
        ConfigSettings.STUPIDEXPRESS_BODIES_GLOW_TO_AMNESIAC,
        () -> readBoolServer("rolesSection", "amnesiacSection", "bodiesGlowToAmnesiac", true),
        ConfigHelper::setBodiesGlowToAmnesiac);
    ConfigSchema.global(
        ConfigSettings.STUPIDEXPRESS_AMNESIAC_GLOWS_DIFFERENTLY,
        () ->
            readBoolServer(
                "rolesSection", "amnesiacSection", "amnesiacGlowsDifferently", false),
        ConfigHelper::setAmnesiacGlowsDifferently);
    ConfigSchema.global(
        ConfigSettings.STUPIDEXPRESS_LOVERS_KNOW_IMMEDIATELY,
        () ->
            readBoolServer("modifiersSection", "loversSection", "loversKnowImmediately", true),
        ConfigHelper::setLoversKnowImmediately);
    ConfigSchema.global(
        ConfigSettings.STUPIDEXPRESS_LOVERS_WIN_WITH_KILLERS,
        () ->
            readBoolServer("modifiersSection", "loversSection", "loversWinWithKillers", false),
        ConfigHelper::setLoversWinWithKillers);
    ConfigSchema.global(
        ConfigSettings.STUPIDEXPRESS_LOVERS_WIN_WITH_CIVILIANS,
        () ->
            readBoolServer("modifiersSection", "loversSection", "loversWinWithCivilians", true),
        ConfigHelper::setLoversWinWithCivilians);
    ConfigSchema.global(
        ConfigSettings.STUPIDEXPRESS_LOVERS_GLOW_TO_EACHOTHER,
        () ->
            readBoolServer("modifiersSection", "loversSection", "loversGlowToEachother", true),
        ConfigHelper::setLoversGlowToEachother);
  }

  public static boolean getNecromancerHasShop() {
    return ConfigSettings.STUPIDEXPRESS_NECROMANCER_HAS_SHOP.get();
  }

  public static void setNecromancerHasShop(boolean v) {
    if (!isLoaded()) return;
    try {
      writeBoolServer("rolesSection", "necromancerSection", "necromancerHasShop", v);
    } catch (Throwable ignored) {
    }
  }

  public static boolean getArsonistKeepsGameGoing() {
    return ConfigSettings.STUPIDEXPRESS_ARSONIST_KEEPS_GAME_GOING.get();
  }

  public static void setArsonistKeepsGameGoing(boolean v) {
    if (!isLoaded()) return;
    try {
      writeBoolServer("rolesSection", "arsonistSection", "arsonistKeepsGameGoing", v);
    } catch (Throwable ignored) {
    }
  }

  public static boolean getAmnesiacKeepsGameGoing() {
    return ConfigSettings.STUPIDEXPRESS_AMNESIAC_KEEPS_GAME_GOING.get();
  }

  public static void setAmnesiacKeepsGameGoing(boolean v) {
    if (!isLoaded()) return;
    WatheExtendedServerConfig.amnesiacKeepsGameGoing = v;
    WatheExtendedServerConfig.save();
  }

  public static boolean getBodiesGlowToAmnesiac() {
    return ConfigSettings.STUPIDEXPRESS_BODIES_GLOW_TO_AMNESIAC.get();
  }

  public static void setBodiesGlowToAmnesiac(boolean v) {
    if (!isLoaded()) return;
    try {
      writeBoolServer("rolesSection", "amnesiacSection", "bodiesGlowToAmnesiac", v);
    } catch (Throwable ignored) {
    }
  }

  public static boolean getAmnesiacGlowsDifferently() {
    return ConfigSettings.STUPIDEXPRESS_AMNESIAC_GLOWS_DIFFERENTLY.get();
  }

  public static void setAmnesiacGlowsDifferently(boolean v) {
    if (!isLoaded()) return;
    try {
      writeBoolServer("rolesSection", "amnesiacSection", "amnesiacGlowsDifferently", v);
    } catch (Throwable ignored) {
    }
  }

  public static boolean getLoversKnowImmediately() {
    return ConfigSettings.STUPIDEXPRESS_LOVERS_KNOW_IMMEDIATELY.get();
  }

  public static void setLoversKnowImmediately(boolean v) {
    if (!isLoaded()) return;
    try {
      writeBoolServer("modifiersSection", "loversSection", "loversKnowImmediately", v);
    } catch (Throwable ignored) {
    }
  }

  public static boolean getLoversWinWithKillers() {
    return ConfigSettings.STUPIDEXPRESS_LOVERS_WIN_WITH_KILLERS.get();
  }

  public static void setLoversWinWithKillers(boolean v) {
    if (!isLoaded()) return;
    try {
      writeBoolServer("modifiersSection", "loversSection", "loversWinWithKillers", v);
    } catch (Throwable ignored) {
    }
  }

  public static boolean getLoversWinWithCivilians() {
    return ConfigSettings.STUPIDEXPRESS_LOVERS_WIN_WITH_CIVILIANS.get();
  }

  public static void setLoversWinWithCivilians(boolean v) {
    if (!isLoaded()) return;
    try {
      writeBoolServer("modifiersSection", "loversSection", "loversWinWithCivilians", v);
    } catch (Throwable ignored) {
    }
  }

  public static boolean getLoversGlowToEachother() {
    return ConfigSettings.STUPIDEXPRESS_LOVERS_GLOW_TO_EACHOTHER.get();
  }

  public static void setLoversGlowToEachother(boolean v) {
    if (!isLoaded()) return;
    try {
      writeBoolServer("modifiersSection", "loversSection", "loversGlowToEachother", v);
    } catch (Throwable ignored) {
    }
  }
}
