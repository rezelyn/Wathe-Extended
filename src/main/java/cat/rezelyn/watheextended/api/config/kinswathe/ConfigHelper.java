package cat.rezelyn.watheextended.api.config.kinswathe;

import cat.rezelyn.watheextended.WatheExtendedServerConfig;
import cat.rezelyn.watheextended.game.utils.ConfigUtils;
import cat.rezelyn.watheextended.network.ConfigSchema;
import cat.rezelyn.watheextended.network.ConfigSettings;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.world.World;

public final class ConfigHelper {

  private static final String CONFIG_CLASS = "org.BsXinQin.kinswathe.KinsWatheConfig";
  private static final String WORLD_COMPONENT_CLASS =
      "org.BsXinQin.kinswathe.component.ConfigWorldComponent";

  private ConfigHelper() {}

  public static boolean isLoaded() {
    return FabricLoader.getInstance().isModLoaded("kinswathe");
  }

  private static boolean readWorldBoolServer(World world, String field, boolean def) {
    if (world != null) {
      try {
        Object comp = getWorldComponent(world);
        if (comp != null) return (boolean) ConfigUtils.getField(comp, field);
      } catch (Throwable ignored) {
      }
    }
    return ConfigUtils.readBool(CONFIG_CLASS, field, def);
  }

  private static int readWorldIntServer(World world, String field, int def) {
    if (world != null) {
      try {
        Object comp = getWorldComponent(world);
        if (comp != null) return (int) ConfigUtils.getField(comp, field);
      } catch (Throwable ignored) {
      }
    }
    return ConfigUtils.readInt(CONFIG_CLASS, field, def);
  }

  private static void writeWorldBoolServer(World world, String field, boolean value)
      throws Exception {
    Object comp = getWorldComponent(world);
    if (comp != null) ConfigUtils.setField(comp, field, value);
    ConfigUtils.writeBool(CONFIG_CLASS, field, value);
  }

  private static void writeWorldIntServer(World world, String field, int value) throws Exception {
    Object comp = getWorldComponent(world);
    if (comp != null) ConfigUtils.setField(comp, field, value);
    ConfigUtils.writeInt(CONFIG_CLASS, field, value);
  }

  private static Object getWorldComponent(World world) throws Exception {
    Object key = ConfigUtils.getStaticField(WORLD_COMPONENT_CLASS, "KEY");
    return key.getClass().getMethod("get", Object.class).invoke(key, world);
  }

  public static void registerEntries() {
    if (!isLoaded()) return;
    ConfigSchema.editorWorld(
        ConfigSettings.KINSWATHE_ENABLE_JUMP_NOT_IN_GAME,
        world -> readWorldBoolServer(world, "EnableJumpNotInGame", false),
        ConfigHelper::setEnableJumpNotInGame);
    ConfigSchema.world(
        ConfigSettings.KINSWATHE_ENABLE_START_SAFE_TIME,
        world -> readWorldBoolServer(world, "EnableStartSafeTime", false),
        ConfigHelper::setEnableStartSafeTime);
    ConfigSchema.world(
        ConfigSettings.KINSWATHE_ENABLE_NOELLES_ROLES_MODIFY,
        world -> readWorldBoolServer(world, "EnableNoellesRolesModify", false),
        ConfigHelper::setEnableNoellesRolesModify);
    ConfigSchema.world(
        ConfigSettings.KINSWATHE_BODYMAKER_ABILITY_FAKE_ROLE,
        world -> readWorldBoolServer(world, "BodymakerAbilityFakeRole", true),
        ConfigHelper::setBodymakerAbilityFakeRole);
    ConfigSchema.world(
        ConfigSettings.KINSWATHE_CONDUCTOR_INSTINCT_MODIFY,
        world -> readWorldBoolServer(world, "ConductorInstinctModify", false),
        ConfigHelper::setConductorInstinctModify);
    ConfigSchema.world(
        ConfigSettings.KINSWATHE_CORONER_INSTINCT_MODIFY,
        world -> readWorldBoolServer(world, "CoronerInstinctModify", false),
        ConfigHelper::setCoronerInstinctModify);

    // config booleans
    ConfigSchema.global(
        ConfigSettings.KINSWATHE_ENABLE_WATHE_MODIFY,
        () -> ConfigUtils.readBool(CONFIG_CLASS, "EnableWatheModify", false),
        value -> ConfigHelper.setEnableWatheModify(null, value));
    ConfigSchema.global(
        ConfigSettings.KINSWATHE_PREVENT_KILLER_DROP_REVOLVER,
        () -> ConfigUtils.readBool(CONFIG_CLASS, "PreventKillerDropRevolver", false),
        value -> ConfigHelper.setPreventKillerDropRevolver(null, value));
    ConfigSchema.global(
        ConfigSettings.KINSWATHE_HACKER_GENERATE_WITH_MIMIC,
        () -> ConfigUtils.readBool(CONFIG_CLASS, "HackerGenerateWithMimic", false),
        value -> ConfigHelper.setHackerGenerateWithMimic(null, value));
    ConfigSchema.global(
        ConfigSettings.KINSWATHE_HACKER_HAS_SHOP,
        () -> ConfigUtils.readBool(CONFIG_CLASS, "HackerHasShop", true),
        value -> ConfigHelper.setHackerHasShop(null, value));
    ConfigSchema.global(
        ConfigSettings.KINSWATHE_PHYSICIAN_SELF_HEAL,
        () -> WatheExtendedServerConfig.physicianSelfHeal,
        ConfigHelper::setPhysicianSelfHeal);
    ConfigSchema.global(
        ConfigSettings.KINSWATHE_DISABLE_PHYSICIAN_DEATH_REASON,
        () -> WatheExtendedServerConfig.disablePhysicianDeathReason,
        ConfigHelper::setDisablePhysicianDeathReason);
    ConfigSchema.world(
        ConfigSettings.KINSWATHE_STARTING_COOLDOWN,
        world -> readWorldIntServer(world, "StartingCooldown", 30),
        ConfigHelper::setStartingCooldown);
    ConfigSchema.world(
        ConfigSettings.KINSWATHE_BELLRINGER_ABILITY_PRICE,
        world -> readWorldIntServer(world, "BellringerAbilityPrice", 200),
        ConfigHelper::setBellringerAbilityPrice);
    ConfigSchema.world(
        ConfigSettings.KINSWATHE_CLEANER_ABILITY_PRICE,
        world -> readWorldIntServer(world, "CleanerAbilityPrice", 200),
        ConfigHelper::setCleanerAbilityPrice);
    ConfigSchema.world(
        ConfigSettings.KINSWATHE_COOK_PAN_PRICE,
        world -> readWorldIntServer(world, "CookPanPrice", 250),
        ConfigHelper::setCookPanPrice);
    ConfigSchema.world(
        ConfigSettings.KINSWATHE_DETECTIVE_ABILITY_PRICE,
        world -> readWorldIntServer(world, "DetectiveAbilityPrice", 200),
        ConfigHelper::setDetectiveAbilityPrice);
    ConfigSchema.world(
        ConfigSettings.KINSWATHE_DRUGMAKER_GET_COINS,
        world -> readWorldIntServer(world, "DrugmakerGetCoins", 50),
        ConfigHelper::setDrugmakerGetCoins);
    ConfigSchema.world(
        ConfigSettings.KINSWATHE_DRUGMAKER_POISON_INJECTOR_PRICE,
        world -> readWorldIntServer(world, "DrugmakerPoisonInjectorPrice", 125),
        ConfigHelper::setDrugmakerPoisonInjectorPrice);
    ConfigSchema.world(
        ConfigSettings.KINSWATHE_DRUGMAKER_BLOWGUN_PRICE,
        world -> readWorldIntServer(world, "DrugmakerBlowgunPrice", 175),
        ConfigHelper::setDrugmakerBlowgunPrice);
    ConfigSchema.world(
        ConfigSettings.KINSWATHE_HUNTER_ABILITY_PRICE,
        world -> readWorldIntServer(world, "HunterAbilityPrice", 125),
        ConfigHelper::setHunterAbilityPrice);
    ConfigSchema.world(
        ConfigSettings.KINSWATHE_JUDGE_ABILITY_PRICE,
        world -> readWorldIntServer(world, "JudgeAbilityPrice", 300),
        ConfigHelper::setJudgeAbilityPrice);
    ConfigSchema.world(
        ConfigSettings.KINSWATHE_KIDNAPPER_KNOCKOUT_DRUG_PRICE,
        world -> readWorldIntServer(world, "KidnapperKnockoutDrugPrice", 75),
        ConfigHelper::setKidnapperKnockoutDrugPrice);
    ConfigSchema.world(
        ConfigSettings.KINSWATHE_LICENSED_VILLAIN_REVOLVER_PRICE,
        world -> readWorldIntServer(world, "LicensedVillainRevolverPrice", 300),
        ConfigHelper::setLicensedVillainRevolverPrice);
    ConfigSchema.world(
        ConfigSettings.KINSWATHE_PHYSICIAN_PILL_PRICE,
        world -> readWorldIntServer(world, "PhysicianPillPrice", 300),
        ConfigHelper::setPhysicianPillPrice);
    ConfigSchema.global(
        ConfigSettings.KINSWATHE_INITIAL_CIVILIAN_INCOME,
        () -> ConfigUtils.readInt(CONFIG_CLASS, "InitialCivilianIncome", 0),
        value -> ConfigHelper.setInitialCivilianIncome(null, value));
    ConfigSchema.global(
        ConfigSettings.KINSWATHE_INITIAL_NEUTRAL_INCOME,
        () -> ConfigUtils.readInt(CONFIG_CLASS, "InitialNeutralIncome", 0),
        value -> ConfigHelper.setInitialNeutralIncome(null, value));
    ConfigSchema.global(
        ConfigSettings.KINSWATHE_INITIAL_KILLER_INCOME,
        () -> ConfigUtils.readInt(CONFIG_CLASS, "InitialKillerIncome", 100),
        value -> ConfigHelper.setInitialKillerIncome(null, value));
    ConfigSchema.global(
        ConfigSettings.KINSWATHE_INCREASE_MONEY_WHEN_KILL,
        () -> ConfigUtils.readInt(CONFIG_CLASS, "IncreaseMoneyWhenKill", 100),
        value -> ConfigHelper.setIncreaseMoneyWhenKill(null, value));
    ConfigSchema.global(
        ConfigSettings.KINSWATHE_BELLRINGER_ABILITY_COOLDOWN,
        () -> ConfigUtils.readInt(CONFIG_CLASS, "BellringerAbilityCooldown", 120),
        value -> ConfigHelper.setBellringerAbilityCooldown(null, value));
    ConfigSchema.global(
        ConfigSettings.KINSWATHE_BODYMAKER_ABILITY_COOLDOWN,
        () -> ConfigUtils.readInt(CONFIG_CLASS, "BodymakerAbilityCooldown", 90),
        value -> ConfigHelper.setBodymakerAbilityCooldown(null, value));
    ConfigSchema.global(
        ConfigSettings.KINSWATHE_CLEANER_ABILITY_COOLDOWN,
        () -> ConfigUtils.readInt(CONFIG_CLASS, "CleanerAbilityCooldown", 150),
        value -> ConfigHelper.setCleanerAbilityCooldown(null, value));
    ConfigSchema.global(
        ConfigSettings.KINSWATHE_DETECTIVE_ABILITY_COOLDOWN,
        () -> ConfigUtils.readInt(CONFIG_CLASS, "DetectiveAbilityCooldown", 90),
        value -> ConfigHelper.setDetectiveAbilityCooldown(null, value));
    ConfigSchema.global(
        ConfigSettings.KINSWATHE_DREAMER_INITIAL_ITEM_QUANTITY,
        () -> ConfigUtils.readInt(CONFIG_CLASS, "DreamerInitialItemQuantity", 1),
        value -> ConfigHelper.setDreamerInitialItemQuantity(null, value));
    ConfigSchema.global(
        ConfigSettings.KINSWATHE_DRUGMAKER_PLAYER_LIMIT,
        () -> ConfigUtils.readInt(CONFIG_CLASS, "DrugmakerPlayerLimit", 10),
        value -> ConfigHelper.setDrugmakerPlayerLimit(null, value));
    ConfigSchema.global(
        ConfigSettings.KINSWATHE_HACKER_PLAYER_LIMIT,
        () -> ConfigUtils.readInt(CONFIG_CLASS, "HackerPlayerLimit", 10),
        value -> ConfigHelper.setHackerPlayerLimit(null, value));
    ConfigSchema.global(
        ConfigSettings.KINSWATHE_HACKER_HACKING_TIME,
        () -> ConfigUtils.readInt(CONFIG_CLASS, "HackerHackingTime", 30),
        value -> ConfigHelper.setHackerHackingTime(null, value));
    ConfigSchema.global(
        ConfigSettings.KINSWATHE_HUNTER_ABILITY_COOLDOWN,
        () -> ConfigUtils.readInt(CONFIG_CLASS, "HunterAbilityCooldown", 5),
        value -> ConfigHelper.setHunterAbilityCooldown(null, value));
    ConfigSchema.global(
        ConfigSettings.KINSWATHE_JUDGE_ABILITY_GLOWING,
        () -> ConfigUtils.readInt(CONFIG_CLASS, "JudgeAbilityGlowing", 90),
        value -> ConfigHelper.setJudgeAbilityGlowing(null, value));
    ConfigSchema.global(
        ConfigSettings.KINSWATHE_JUDGE_ABILITY_COOLDOWN,
        () -> ConfigUtils.readInt(CONFIG_CLASS, "JudgeAbilityCooldown", 180),
        value -> ConfigHelper.setJudgeAbilityCooldown(null, value));
    ConfigSchema.global(
        ConfigSettings.KINSWATHE_LICENSED_VILLAIN_PLAYER_LIMIT,
        () -> ConfigUtils.readInt(CONFIG_CLASS, "LicensedVillainPlayerLimit", 10),
        value -> ConfigHelper.setLicensedVillainPlayerLimit(null, value));
    ConfigSchema.global(
        ConfigSettings.KINSWATHE_ROBOT_ABILITY_DURATION,
        () -> ConfigUtils.readInt(CONFIG_CLASS, "RobotAbilityDuration", 10),
        value -> ConfigHelper.setRobotAbilityDuration(null, value));
    ConfigSchema.global(
        ConfigSettings.KINSWATHE_ROBOT_ABILITY_COOLDOWN,
        () -> ConfigUtils.readInt(CONFIG_CLASS, "RobotAbilityCooldown", 90),
        value -> ConfigHelper.setRobotAbilityCooldown(null, value));
  }

  // getters

  public static boolean getEnableStaminaBar() {
    return ConfigUtils.readBool(CONFIG_CLASS, "EnableStaminaBar", false);
  }

  public static void setEnableStaminaBar(boolean value) {
    try {
      ConfigUtils.writeBool(CONFIG_CLASS, "EnableStaminaBar", value);
    } catch (Throwable ignored) {
    }
  }

  public static int getStartingCooldown(World world) {
    return ConfigSettings.KINSWATHE_STARTING_COOLDOWN.get();
  }

  public static boolean getEnableStartSafeTime(World world) {
    return ConfigSettings.KINSWATHE_ENABLE_START_SAFE_TIME.get();
  }

  public static boolean getEnableNoellesRolesModify(World world) {
    return ConfigSettings.KINSWATHE_ENABLE_NOELLES_ROLES_MODIFY.get();
  }

  public static boolean getEnableWatheModify(World world) {
    return ConfigSettings.KINSWATHE_ENABLE_WATHE_MODIFY.get();
  }

  public static int getInitialCivilianIncome(World world) {
    return ConfigSettings.KINSWATHE_INITIAL_CIVILIAN_INCOME.get();
  }

  public static int getInitialNeutralIncome(World world) {
    return ConfigSettings.KINSWATHE_INITIAL_NEUTRAL_INCOME.get();
  }

  public static int getInitialKillerIncome(World world) {
    return ConfigSettings.KINSWATHE_INITIAL_KILLER_INCOME.get();
  }

  public static int getIncreaseMoneyWhenKill(World world) {
    return ConfigSettings.KINSWATHE_INCREASE_MONEY_WHEN_KILL.get();
  }

  public static boolean getPreventKillerDropRevolver(World world) {
    return ConfigSettings.KINSWATHE_PREVENT_KILLER_DROP_REVOLVER.get();
  }

  public static int getBellringerAbilityPrice(World world) {
    return ConfigSettings.KINSWATHE_BELLRINGER_ABILITY_PRICE.get();
  }

  public static int getBellringerAbilityCooldown(World world) {
    return ConfigSettings.KINSWATHE_BELLRINGER_ABILITY_COOLDOWN.get();
  }

  public static int getBodymakerAbilityCooldown(World world) {
    return ConfigSettings.KINSWATHE_BODYMAKER_ABILITY_COOLDOWN.get();
  }

  public static boolean getBodymakerAbilityFakeRole(World world) {
    return ConfigSettings.KINSWATHE_BODYMAKER_ABILITY_FAKE_ROLE.get();
  }

  public static int getCleanerAbilityPrice(World world) {
    return ConfigSettings.KINSWATHE_CLEANER_ABILITY_PRICE.get();
  }

  public static int getCleanerAbilityCooldown(World world) {
    return ConfigSettings.KINSWATHE_CLEANER_ABILITY_COOLDOWN.get();
  }

  public static int getCookPanPrice(World world) {
    return ConfigSettings.KINSWATHE_COOK_PAN_PRICE.get();
  }

  public static int getDetectiveAbilityPrice(World world) {
    return ConfigSettings.KINSWATHE_DETECTIVE_ABILITY_PRICE.get();
  }

  public static int getDetectiveAbilityCooldown(World world) {
    return ConfigSettings.KINSWATHE_DETECTIVE_ABILITY_COOLDOWN.get();
  }

  public static int getDreamerInitialItemQuantity(World world) {
    return ConfigSettings.KINSWATHE_DREAMER_INITIAL_ITEM_QUANTITY.get();
  }

  public static int getDrugmakerPlayerLimit(World world) {
    return ConfigSettings.KINSWATHE_DRUGMAKER_PLAYER_LIMIT.get();
  }

  public static int getDrugmakerGetCoins(World world) {
    return ConfigSettings.KINSWATHE_DRUGMAKER_GET_COINS.get();
  }

  public static int getDrugmakerPoisonInjectorPrice(World world) {
    return ConfigSettings.KINSWATHE_DRUGMAKER_POISON_INJECTOR_PRICE.get();
  }

  public static int getDrugmakerBlowgunPrice(World world) {
    return ConfigSettings.KINSWATHE_DRUGMAKER_BLOWGUN_PRICE.get();
  }

  public static int getHackerPlayerLimit(World world) {
    return ConfigSettings.KINSWATHE_HACKER_PLAYER_LIMIT.get();
  }

  public static boolean getHackerGenerateWithMimic(World world) {
    return ConfigSettings.KINSWATHE_HACKER_GENERATE_WITH_MIMIC.get();
  }

  public static int getHackerHackingTime(World world) {
    return ConfigSettings.KINSWATHE_HACKER_HACKING_TIME.get();
  }

  public static boolean getHackerHasShop(World world) {
    return ConfigSettings.KINSWATHE_HACKER_HAS_SHOP.get();
  }

  public static int getHunterAbilityPrice(World world) {
    return ConfigSettings.KINSWATHE_HUNTER_ABILITY_PRICE.get();
  }

  public static int getHunterAbilityCooldown(World world) {
    return ConfigSettings.KINSWATHE_HUNTER_ABILITY_COOLDOWN.get();
  }

  public static int getJudgeAbilityPrice(World world) {
    return ConfigSettings.KINSWATHE_JUDGE_ABILITY_PRICE.get();
  }

  public static int getJudgeAbilityGlowing(World world) {
    return ConfigSettings.KINSWATHE_JUDGE_ABILITY_GLOWING.get();
  }

  public static int getJudgeAbilityCooldown(World world) {
    return ConfigSettings.KINSWATHE_JUDGE_ABILITY_COOLDOWN.get();
  }

  public static int getKidnapperKnockoutDrugPrice(World world) {
    return ConfigSettings.KINSWATHE_KIDNAPPER_KNOCKOUT_DRUG_PRICE.get();
  }

  public static int getLicensedVillainPlayerLimit(World world) {
    return ConfigSettings.KINSWATHE_LICENSED_VILLAIN_PLAYER_LIMIT.get();
  }

  public static int getLicensedVillainRevolverPrice(World world) {
    return ConfigSettings.KINSWATHE_LICENSED_VILLAIN_REVOLVER_PRICE.get();
  }

  public static int getPhysicianPillPrice(World world) {
    return ConfigSettings.KINSWATHE_PHYSICIAN_PILL_PRICE.get();
  }

  public static void setPhysicianSelfHeal(boolean value) {
    if (!isLoaded()) return;
    WatheExtendedServerConfig.set("physicianSelfHeal", value);
  }

  public static boolean getDisablePhysicianDeathReason() {
    return ConfigSettings.KINSWATHE_DISABLE_PHYSICIAN_DEATH_REASON.get();
  }

  public static void setDisablePhysicianDeathReason(boolean value) {
    if (!isLoaded()) return;
    WatheExtendedServerConfig.set("disablePhysicianDeathReason", value);
  }

  public static int getRobotAbilityDuration(World world) {
    return ConfigSettings.KINSWATHE_ROBOT_ABILITY_DURATION.get();
  }

  public static int getRobotAbilityCooldown(World world) {
    return ConfigSettings.KINSWATHE_ROBOT_ABILITY_COOLDOWN.get();
  }

  public static boolean getConductorInstinctModify(World world) {
    return ConfigSettings.KINSWATHE_CONDUCTOR_INSTINCT_MODIFY.get();
  }

  // setters

  public static boolean getCoronerInstinctModify(World world) {
    return ConfigSettings.KINSWATHE_CORONER_INSTINCT_MODIFY.get();
  }

  public static void setStartingCooldown(World world, int value) {
    if (!isLoaded()) return;
    try {
      writeWorldIntServer(world, "StartingCooldown", value);
    } catch (Throwable ignored) {
    }
  }

  public static void setEnableJumpNotInGame(World world, boolean value) {
    if (!isLoaded()) return;
    try {
      writeWorldBoolServer(world, "EnableJumpNotInGame", value);
    } catch (Throwable ignored) {
    }
  }

  public static void setEnableStartSafeTime(World world, boolean value) {
    if (!isLoaded()) return;
    try {
      writeWorldBoolServer(world, "EnableStartSafeTime", value);
    } catch (Throwable ignored) {
    }
  }

  public static void setEnableNoellesRolesModify(World world, boolean value) {
    if (!isLoaded()) return;
    try {
      writeWorldBoolServer(world, "EnableNoellesRolesModify", value);
    } catch (Throwable ignored) {
    }
  }

  public static void setEnableWatheModify(World world, boolean value) {
    if (!isLoaded()) return;
    try {
      ConfigUtils.writeBool(CONFIG_CLASS, "EnableWatheModify", value);
    } catch (Throwable ignored) {
    }
  }

  public static void setInitialCivilianIncome(World world, int value) {
    if (!isLoaded()) return;
    try {
      ConfigUtils.writeInt(CONFIG_CLASS, "InitialCivilianIncome", value);
    } catch (Throwable ignored) {
    }
  }

  public static void setInitialNeutralIncome(World world, int value) {
    if (!isLoaded()) return;
    try {
      ConfigUtils.writeInt(CONFIG_CLASS, "InitialNeutralIncome", value);
    } catch (Throwable ignored) {
    }
  }

  public static void setInitialKillerIncome(World world, int value) {
    if (!isLoaded()) return;
    try {
      ConfigUtils.writeInt(CONFIG_CLASS, "InitialKillerIncome", value);
    } catch (Throwable ignored) {
    }
  }

  public static void setIncreaseMoneyWhenKill(World world, int value) {
    if (!isLoaded()) return;
    try {
      ConfigUtils.writeInt(CONFIG_CLASS, "IncreaseMoneyWhenKill", value);
    } catch (Throwable ignored) {
    }
  }

  public static void setPreventKillerDropRevolver(World world, boolean value) {
    if (!isLoaded()) return;
    try {
      ConfigUtils.writeBool(CONFIG_CLASS, "PreventKillerDropRevolver", value);
    } catch (Throwable ignored) {
    }
  }

  public static void setBellringerAbilityPrice(World world, int value) {
    if (!isLoaded()) return;
    try {
      writeWorldIntServer(world, "BellringerAbilityPrice", value);
    } catch (Throwable ignored) {
    }
  }

  public static void setBellringerAbilityCooldown(World world, int value) {
    if (!isLoaded()) return;
    try {
      ConfigUtils.writeInt(CONFIG_CLASS, "BellringerAbilityCooldown", value);
    } catch (Throwable ignored) {
    }
  }

  public static void setBodymakerAbilityCooldown(World world, int value) {
    if (!isLoaded()) return;
    try {
      ConfigUtils.writeInt(CONFIG_CLASS, "BodymakerAbilityCooldown", value);
    } catch (Throwable ignored) {
    }
  }

  public static void setBodymakerAbilityFakeRole(World world, boolean value) {
    if (!isLoaded()) return;
    try {
      writeWorldBoolServer(world, "BodymakerAbilityFakeRole", value);
    } catch (Throwable ignored) {
    }
  }

  public static void setCleanerAbilityPrice(World world, int value) {
    if (!isLoaded()) return;
    try {
      writeWorldIntServer(world, "CleanerAbilityPrice", value);
    } catch (Throwable ignored) {
    }
  }

  public static void setCleanerAbilityCooldown(World world, int value) {
    if (!isLoaded()) return;
    try {
      ConfigUtils.writeInt(CONFIG_CLASS, "CleanerAbilityCooldown", value);
    } catch (Throwable ignored) {
    }
  }

  public static void setCookPanPrice(World world, int value) {
    if (!isLoaded()) return;
    try {
      writeWorldIntServer(world, "CookPanPrice", value);
    } catch (Throwable ignored) {
    }
  }

  public static void setDetectiveAbilityPrice(World world, int value) {
    if (!isLoaded()) return;
    try {
      writeWorldIntServer(world, "DetectiveAbilityPrice", value);
    } catch (Throwable ignored) {
    }
  }

  public static void setDetectiveAbilityCooldown(World world, int value) {
    if (!isLoaded()) return;
    try {
      ConfigUtils.writeInt(CONFIG_CLASS, "DetectiveAbilityCooldown", value);
    } catch (Throwable ignored) {
    }
  }

  public static void setDreamerInitialItemQuantity(World world, int value) {
    if (!isLoaded()) return;
    try {
      ConfigUtils.writeInt(CONFIG_CLASS, "DreamerInitialItemQuantity", value);
    } catch (Throwable ignored) {
    }
  }

  public static void setDrugmakerPlayerLimit(World world, int value) {
    if (!isLoaded()) return;
    try {
      ConfigUtils.writeInt(CONFIG_CLASS, "DrugmakerPlayerLimit", value);
    } catch (Throwable ignored) {
    }
  }

  public static void setDrugmakerGetCoins(World world, int value) {
    if (!isLoaded()) return;
    try {
      writeWorldIntServer(world, "DrugmakerGetCoins", value);
    } catch (Throwable ignored) {
    }
  }

  public static void setDrugmakerPoisonInjectorPrice(World world, int value) {
    if (!isLoaded()) return;
    try {
      writeWorldIntServer(world, "DrugmakerPoisonInjectorPrice", value);
    } catch (Throwable ignored) {
    }
  }

  public static void setDrugmakerBlowgunPrice(World world, int value) {
    if (!isLoaded()) return;
    try {
      writeWorldIntServer(world, "DrugmakerBlowgunPrice", value);
    } catch (Throwable ignored) {
    }
  }

  public static void setHackerPlayerLimit(World world, int value) {
    if (!isLoaded()) return;
    try {
      ConfigUtils.writeInt(CONFIG_CLASS, "HackerPlayerLimit", value);
    } catch (Throwable ignored) {
    }
  }

  public static void setHackerGenerateWithMimic(World world, boolean value) {
    if (!isLoaded()) return;
    try {
      ConfigUtils.writeBool(CONFIG_CLASS, "HackerGenerateWithMimic", value);
    } catch (Throwable ignored) {
    }
  }

  public static void setHackerHackingTime(World world, int value) {
    if (!isLoaded()) return;
    try {
      ConfigUtils.writeInt(CONFIG_CLASS, "HackerHackingTime", value);
    } catch (Throwable ignored) {
    }
  }

  public static void setHackerHasShop(World world, boolean value) {
    if (!isLoaded()) return;
    try {
      ConfigUtils.writeBool(CONFIG_CLASS, "HackerHasShop", value);
    } catch (Throwable ignored) {
    }
  }

  public static void setHunterAbilityPrice(World world, int value) {
    if (!isLoaded()) return;
    try {
      writeWorldIntServer(world, "HunterAbilityPrice", value);
    } catch (Throwable ignored) {
    }
  }

  public static void setHunterAbilityCooldown(World world, int value) {
    if (!isLoaded()) return;
    try {
      ConfigUtils.writeInt(CONFIG_CLASS, "HunterAbilityCooldown", value);
    } catch (Throwable ignored) {
    }
  }

  public static void setJudgeAbilityPrice(World world, int value) {
    if (!isLoaded()) return;
    try {
      writeWorldIntServer(world, "JudgeAbilityPrice", value);
    } catch (Throwable ignored) {
    }
  }

  public static void setJudgeAbilityGlowing(World world, int value) {
    if (!isLoaded()) return;
    try {
      ConfigUtils.writeInt(CONFIG_CLASS, "JudgeAbilityGlowing", value);
    } catch (Throwable ignored) {
    }
  }

  public static void setJudgeAbilityCooldown(World world, int value) {
    if (!isLoaded()) return;
    try {
      ConfigUtils.writeInt(CONFIG_CLASS, "JudgeAbilityCooldown", value);
    } catch (Throwable ignored) {
    }
  }

  public static void setKidnapperKnockoutDrugPrice(World world, int value) {
    if (!isLoaded()) return;
    try {
      writeWorldIntServer(world, "KidnapperKnockoutDrugPrice", value);
    } catch (Throwable ignored) {
    }
  }

  public static void setLicensedVillainPlayerLimit(World world, int value) {
    if (!isLoaded()) return;
    try {
      ConfigUtils.writeInt(CONFIG_CLASS, "LicensedVillainPlayerLimit", value);
    } catch (Throwable ignored) {
    }
  }

  public static void setLicensedVillainRevolverPrice(World world, int value) {
    if (!isLoaded()) return;
    try {
      writeWorldIntServer(world, "LicensedVillainRevolverPrice", value);
    } catch (Throwable ignored) {
    }
  }

  public static void setPhysicianPillPrice(World world, int value) {
    if (!isLoaded()) return;
    try {
      writeWorldIntServer(world, "PhysicianPillPrice", value);
    } catch (Throwable ignored) {
    }
  }

  public static void setRobotAbilityDuration(World world, int value) {
    if (!isLoaded()) return;
    try {
      ConfigUtils.writeInt(CONFIG_CLASS, "RobotAbilityDuration", value);
    } catch (Throwable ignored) {
    }
  }

  public static void setRobotAbilityCooldown(World world, int value) {
    if (!isLoaded()) return;
    try {
      ConfigUtils.writeInt(CONFIG_CLASS, "RobotAbilityCooldown", value);
    } catch (Throwable ignored) {
    }
  }

  public static void setConductorInstinctModify(World world, boolean value) {
    if (!isLoaded()) return;
    try {
      writeWorldBoolServer(world, "ConductorInstinctModify", value);
    } catch (Throwable ignored) {
    }
  }

  public static void setCoronerInstinctModify(World world, boolean value) {
    if (!isLoaded()) return;
    try {
      writeWorldBoolServer(world, "CoronerInstinctModify", value);
    } catch (Throwable ignored) {
    }
  }
}
