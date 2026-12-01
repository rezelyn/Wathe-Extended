package cat.rezelyn.watheextended.api.config.noellesroles;

import cat.rezelyn.watheextended.WatheExtendedServerConfig;
import cat.rezelyn.watheextended.game.ItemPrices;
import cat.rezelyn.watheextended.game.utils.ConfigUtils;
import cat.rezelyn.watheextended.network.ConfigSchema;
import cat.rezelyn.watheextended.network.ConfigSettings;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.world.World;

public final class ConfigHelper {

  private static final String CONFIG_CLASS = "org.agmas.noellesroles.config.NoellesRolesConfig";

  private ConfigHelper() {}

  public static boolean isLoaded() {
    return FabricLoader.getInstance().isModLoaded("noellesroles");
  }

  public static void registerEntries() {
    if (!isLoaded()) return;

    ConfigSchema.global(
        ConfigSettings.NOELLESROLES_INSANE_PLAYERS_SEE_MORPHS,
        () -> ConfigUtils.readBool(CONFIG_CLASS, "insanePlayersSeeMorphs", false),
        value -> ConfigHelper.setInsanePlayersSeeMorphs(null, value));
    ConfigSchema.global(
        ConfigSettings.NOELLESROLES_VOODOO_NON_KILLER_DEATHS,
        () -> ConfigUtils.readBool(CONFIG_CLASS, "voodooNonKillerDeaths", false),
        ConfigHelper::setVoodooNonKillerDeaths);
    ConfigSchema.global(
        ConfigSettings.NOELLESROLES_VOODOO_SHOT_LIKE_EVIL,
        () -> ConfigUtils.readBool(CONFIG_CLASS, "voodooShotLikeEvil", true),
        ConfigHelper::setVoodooShotLikeEvil);
    ConfigSchema.global(
        ConfigSettings.NOELLESROLES_ALLOW_CIVILLIAN_GUESSERS,
        () -> ConfigUtils.readBool(CONFIG_CLASS, "allowCivillianGuessers", false),
        ConfigHelper::setAllowCivillianGuessers);
    ConfigSchema.global(
        ConfigSettings.NOELLESROLES_PLAYER_COUNT_TO_MAKE_CONDUCTER_KEY_VISIBLE,
        () -> ConfigUtils.readInt(CONFIG_CLASS, "playerCountToMakeConducterKeyVisible", 10),
        ConfigHelper::setPlayerCountToMakeConducterKeyVisible);
    ConfigSchema.global(
        ConfigSettings.NOELLESROLES_MAXIMUM_DEFENSE_VIALS,
        () -> ConfigUtils.readInt(CONFIG_CLASS, "maximumDefenseVials", 1),
        ConfigHelper::setMaximumDefenseVials);
    ConfigSchema.global(
        ConfigSettings.NOELLESROLES_GUESSER_DIES_AFTER_INCORRECT_GUESS,
        () -> ConfigUtils.readString(CONFIG_CLASS, "guesserDiesAfterIncorrectGuess", "none"),
        ConfigHelper::setGuesserDiesAfterIncorrectGuess);
    ConfigSchema.global(
        ConfigSettings.NOELLESROLES_SHITPOST_ROLES,
        () -> ConfigUtils.readBool(CONFIG_CLASS, "shitpostRoles", false),
        ConfigHelper::setShitpostRoles);
    ConfigSchema.global(
        ConfigSettings.NOELLESROLES_GENERAL_COOLDOWN_TICKS,
        () -> ConfigUtils.readInt(CONFIG_CLASS, "generalCooldownTicks", 600),
        ConfigHelper::setGeneralCooldownTicks);
    ConfigSchema.global(
        ConfigSettings.NOELLESROLES_DEFENSE_MAXIMUM_TIME,
        () -> ConfigUtils.readInt(CONFIG_CLASS, "defenseMaximumTime", -1),
        ConfigHelper::setDefenseMaximumTime);
    ConfigSchema.global(
        ConfigSettings.NOELLESROLES_INTROVERT_DISABLE_RANGE,
        () -> ConfigUtils.readInt(CONFIG_CLASS, "introvertDisableRange", 20),
        ConfigHelper::setIntrovertDisableRange);
    ConfigSchema.global(
        ConfigSettings.NOELLESROLES_INFECTED_KILL_TIME,
        () -> ConfigUtils.readInt(CONFIG_CLASS, "infectedKillTime", 1100),
        ConfigHelper::setInfectedKillTime);
    ConfigSchema.global(
        ConfigSettings.NOELLESROLES_INFECTED_COUGH_CHANCE,
        () -> ConfigUtils.readInt(CONFIG_CLASS, "infectedCoughChance", 5),
        ConfigHelper::setInfectedCoughChance);
    ConfigSchema.global(
        ConfigSettings.NOELLESROLES_GUESSER_CAN_USE_INSTINCT,
        () -> ConfigUtils.readBool(CONFIG_CLASS, "guesserCanUseInstinct", true),
        ConfigHelper::setGuesserCanUseInstinct);
    ConfigSchema.global(
        ConfigSettings.NOELLESROLES_TRAPPER_SEES_NAMES,
        () -> ConfigUtils.readBool(CONFIG_CLASS, "trapperSeesNames", false),
        ConfigHelper::setTrapperSeesNames);
    ConfigSchema.global(
        ConfigSettings.NOELLESROLES_RECONS_SEE_NAMES,
        () -> ConfigUtils.readBool(CONFIG_CLASS, "reconsSeeNames", false),
        ConfigHelper::setReconsSeeNames);
    ConfigSchema.global(
        ConfigSettings.NOELLESROLES_EXECUTION_CAN_PICK_UP_GUN,
        () -> ConfigUtils.readBool(CONFIG_CLASS, "executionCanPickUpGun", true),
        ConfigHelper::setExecutionCanPickUpGun);
  }

  public static boolean getInsanePlayersSeeMorphs(World world) {
    return ConfigSettings.NOELLESROLES_INSANE_PLAYERS_SEE_MORPHS.get();
  }

  public static void setInsanePlayersSeeMorphs(World world, boolean value) {
    if (!isLoaded()) return;
    try {
      ConfigUtils.writeBool(CONFIG_CLASS, "insanePlayersSeeMorphs", value);
    } catch (Throwable ignored) {
    }
  }

  public static boolean getVoodooNonKillerDeaths() {
    return ConfigSettings.NOELLESROLES_VOODOO_NON_KILLER_DEATHS.get();
  }

  public static void setVoodooNonKillerDeaths(boolean value) {
    if (!isLoaded()) return;
    try {
      ConfigUtils.writeBool(CONFIG_CLASS, "voodooNonKillerDeaths", value);
    } catch (Throwable ignored) {
    }
  }

  public static boolean getVoodooShotLikeEvil() {
    return ConfigSettings.NOELLESROLES_VOODOO_SHOT_LIKE_EVIL.get();
  }

  public static void setVoodooShotLikeEvil(boolean value) {
    if (!isLoaded()) return;
    try {
      ConfigUtils.writeBool(CONFIG_CLASS, "voodooShotLikeEvil", value);
    } catch (Throwable ignored) {
    }
  }

  public static int getPlayerCountToMakeConducterKeyVisible() {
    return ConfigSettings.NOELLESROLES_PLAYER_COUNT_TO_MAKE_CONDUCTER_KEY_VISIBLE.get();
  }

  public static void setPlayerCountToMakeConducterKeyVisible(int value) {
    if (!isLoaded()) return;
    try {
      ConfigUtils.writeInt(CONFIG_CLASS, "playerCountToMakeConducterKeyVisible", value);
    } catch (Throwable ignored) {
    }
  }

  public static int getMaximumDefenseVials() {
    return ConfigSettings.NOELLESROLES_MAXIMUM_DEFENSE_VIALS.get();
  }

  public static void setMaximumDefenseVials(int v) {
    if (!isLoaded()) return;
    try {
      ConfigUtils.writeInt(CONFIG_CLASS, "maximumDefenseVials", v);
    } catch (Throwable ignored) {
    }
  }

  public static int getDefenseVialPrice() {
    return ConfigSettings.NOELLESROLES_DEFENSE_VIAL_PRICE.get();
  }

  public static void setDefenseVialPrice(int v) {
    if (!isLoaded()) return;
    WatheExtendedServerConfig.set("defenseVialPrice", v);
    ItemPrices.applyAll();
  }

  public static int getRoleMinePrice() {
    return ConfigSettings.NOELLESROLES_ROLE_MINE_PRICE.get();
  }

  public static void setRoleMinePrice(int v) {
    if (!isLoaded()) return;
    WatheExtendedServerConfig.set("roleMinePrice", v);
    ItemPrices.applyAll();
  }

  public static boolean getAllowCivillianGuessers() {
    return ConfigSettings.NOELLESROLES_ALLOW_CIVILLIAN_GUESSERS.get();
  }

  public static void setAllowCivillianGuessers(boolean v) {
    if (!isLoaded()) return;
    try {
      ConfigUtils.writeBool(CONFIG_CLASS, "allowCivillianGuessers", v);
    } catch (Throwable ignored) {
    }
  }

  public static String getGuesserDiesAfterIncorrectGuess() {
    return ConfigSettings.NOELLESROLES_GUESSER_DIES_AFTER_INCORRECT_GUESS.get("death");
  }

  public static void setGuesserDiesAfterIncorrectGuess(String v) {
    if (!isLoaded()) return;
    try {
      ConfigUtils.writeString(CONFIG_CLASS, "guesserDiesAfterIncorrectGuess", v);
    } catch (Throwable ignored) {
    }
  }

  public static int getDelusionVialPrice() {
    return ConfigSettings.NOELLESROLES_DELUSION_VIAL_PRICE.get();
  }

  public static void setDelusionVialPrice(int v) {
    if (!isLoaded()) return;
    WatheExtendedServerConfig.set("delusionVialPrice", v);
    ItemPrices.applyAll();
  }

  public static boolean getShitpostRoles() {
    return ConfigSettings.NOELLESROLES_SHITPOST_ROLES.get();
  }

  public static void setShitpostRoles(boolean v) {
    if (!isLoaded()) return;
    try {
      ConfigUtils.writeBool(CONFIG_CLASS, "shitpostRoles", v);
    } catch (Throwable ignored) {
    }
  }

  public static int getGeneralCooldownTicks() {
    return ConfigSettings.NOELLESROLES_GENERAL_COOLDOWN_TICKS.get();
  }

  public static void setGeneralCooldownTicks(int v) {
    if (!isLoaded()) return;
    try {
      ConfigUtils.writeInt(CONFIG_CLASS, "generalCooldownTicks", v);
    } catch (Throwable ignored) {
    }
  }

  public static int getDefenseMaximumTime() {
    return ConfigSettings.NOELLESROLES_DEFENSE_MAXIMUM_TIME.get();
  }

  public static void setDefenseMaximumTime(int v) {
    if (!isLoaded()) return;
    try {
      ConfigUtils.writeInt(CONFIG_CLASS, "defenseMaximumTime", v);
    } catch (Throwable ignored) {
    }
  }

  public static int getIntrovertDisableRange() {
    return ConfigSettings.NOELLESROLES_INTROVERT_DISABLE_RANGE.get();
  }

  public static void setIntrovertDisableRange(int v) {
    if (!isLoaded()) return;
    try {
      ConfigUtils.writeInt(CONFIG_CLASS, "introvertDisableRange", v);
    } catch (Throwable ignored) {
    }
  }

  public static int getInfectedKillTime() {
    return ConfigSettings.NOELLESROLES_INFECTED_KILL_TIME.get();
  }

  public static void setInfectedKillTime(int v) {
    if (!isLoaded()) return;
    try {
      ConfigUtils.writeInt(CONFIG_CLASS, "infectedKillTime", v);
    } catch (Throwable ignored) {
    }
  }

  public static int getInfectedCoughChance() {
    return ConfigSettings.NOELLESROLES_INFECTED_COUGH_CHANCE.get();
  }

  public static void setInfectedCoughChance(int v) {
    if (!isLoaded()) return;
    try {
      ConfigUtils.writeInt(CONFIG_CLASS, "infectedCoughChance", v);
    } catch (Throwable ignored) {
    }
  }

  public static boolean getGuesserCanUseInstinct() {
    return ConfigSettings.NOELLESROLES_GUESSER_CAN_USE_INSTINCT.get();
  }

  public static void setGuesserCanUseInstinct(boolean v) {
    if (!isLoaded()) return;
    try {
      ConfigUtils.writeBool(CONFIG_CLASS, "guesserCanUseInstinct", v);
    } catch (Throwable ignored) {
    }
  }

  public static boolean getTrapperSeesNames() {
    return ConfigSettings.NOELLESROLES_TRAPPER_SEES_NAMES.get();
  }

  public static void setTrapperSeesNames(boolean v) {
    if (!isLoaded()) return;
    try {
      ConfigUtils.writeBool(CONFIG_CLASS, "trapperSeesNames", v);
    } catch (Throwable ignored) {
    }
  }

  public static boolean getReconsSeeNames() {
    return ConfigSettings.NOELLESROLES_RECONS_SEE_NAMES.get();
  }

  public static void setReconsSeeNames(boolean v) {
    if (!isLoaded()) return;
    try {
      ConfigUtils.writeBool(CONFIG_CLASS, "reconsSeeNames", v);
    } catch (Throwable ignored) {
    }
  }

  public static boolean getExecutionCanPickUpGun() {
    return ConfigSettings.NOELLESROLES_EXECUTION_CAN_PICK_UP_GUN.get();
  }

  public static void setExecutionCanPickUpGun(boolean v) {
    if (!isLoaded()) return;
    try {
      ConfigUtils.writeBool(CONFIG_CLASS, "executionCanPickUpGun", v);
    } catch (Throwable ignored) {
    }
  }
}
