package cat.rezelyn.watheextended.api.config.starexpress;

import cat.rezelyn.watheextended.WatheExtendedServerConfig;
import cat.rezelyn.watheextended.game.ItemCooldowns;
import cat.rezelyn.watheextended.game.utils.ConfigUtils;
import cat.rezelyn.watheextended.network.ConfigSchema;
import cat.rezelyn.watheextended.network.ConfigSettings;
import dev.doctor4t.wathe.api.Role;
import net.fabricmc.loader.api.FabricLoader;

public final class ConfigHelper {

  private static final String CONFIG_CLASS = "org.aussiebox.starexpress.StarryExpress";
  private static Role cachedStarstruckRole;
  private static boolean starstruckRoleCached = false;

  private ConfigHelper() {}

  public static boolean isLoaded() {
    return FabricLoader.getInstance().isModLoaded("starexpress");
  }

  private static Role getStarstruckRole() {
    if (!starstruckRoleCached) {
      starstruckRoleCached = true;
      if (!isLoaded()) return null;
      try {
        cachedStarstruckRole =
            (Role)
                ConfigUtils.getStaticField(
                    "org.aussiebox.starexpress.StarryExpressRoles", "STARSTRUCK");
      } catch (Throwable ignored) {
      }
    }
    return cachedStarstruckRole;
  }

  public static boolean isStarstruckRole(Role role) {
    if (role == null) return false;
    Role starstruck = getStarstruckRole();
    return starstruck != null && role == starstruck;
  }

  private static Object getSection(String sectionField) throws Exception {
    return ConfigUtils.getField(ConfigUtils.getStaticField(CONFIG_CLASS, "CONFIG"), sectionField);
  }

  private static boolean readBoolServer(String section, String method, boolean def) {
    try {
      return (boolean) ConfigUtils.invoke(getSection(section), method);
    } catch (Throwable t) {
      return def;
    }
  }

  private static void writeBoolServer(String section, String method, boolean value)
      throws Exception {
    ConfigUtils.invokeWith(getSection(section), method, boolean.class, value);
  }

  private static int readIntServer(String section, String method, int def) {
    try {
      return (int) ConfigUtils.invoke(getSection(section), method);
    } catch (Throwable t) {
      return def;
    }
  }

  private static void writeIntServer(String section, String method, int value) throws Exception {
    ConfigUtils.invokeWith(getSection(section), method, int.class, value);
  }

  private static float readFloatServer(String string, String method, float def) {
    try {
      Object result = ConfigUtils.invoke(getSection(string), method);
      if (result instanceof Float f) return f;
      if (result instanceof Double d) return d.floatValue();
      return def;
    } catch (Throwable t) {
      return def;
    }
  }

  private static void writeFloatServer(String string, String method, float value) throws Exception {
    Object section = getSection(string);
    try {
      ConfigUtils.invokeWith(section, method, float.class, value);
    } catch (NoSuchMethodException e) {
      ConfigUtils.invokeWith(section, method, double.class, (double) value);
    }
  }

  public static void registerEntries() {
    if (!isLoaded()) return;

    // Starstruck
    ConfigSchema.global(
        ConfigSettings.STAREXPRESS_TASK_REDUCES_COOLDOWN,
        () -> readBoolServer("starstruckConfig", "taskReducesCooldown", true),
        ConfigHelper::setStarstruckTaskReducesCooldown);
    ConfigSchema.global(
        ConfigSettings.STAREXPRESS_TASK_COOLDOWN_REDUCTION,
        () -> readIntServer("starstruckConfig", "taskCooldownReduction", 5),
        ConfigHelper::setStarstruckTaskCooldownReduction);
    ConfigSchema.global(
        ConfigSettings.STAREXPRESS_ABILITY_COOLDOWN,
        () -> readIntServer("starstruckConfig", "abilityCooldown", 90),
        ConfigHelper::setStarstruckAbilityCooldown);
    ConfigSchema.global(
        ConfigSettings.STAREXPRESS_ABILITY_DURATION,
        () -> readIntServer("starstruckConfig", "abilityDuration", 15),
        ConfigHelper::setStarstruckAbilityDuration);
    ConfigSchema.global(
        ConfigSettings.STAREXPRESS_ABILITY_AFFECTS_MOVEMENT_SPEED,
        () -> readBoolServer("starstruckConfig", "abilityAffectsMovementSpeed", true),
        ConfigHelper::setStarstruckAbilityAffectsMovementSpeed);
    ConfigSchema.global(
        ConfigSettings.STAREXPRESS_ABILITY_WALK_SPEED,
        () -> readFloatServer("starstruckConfig", "abilityWalkSpeed", 0.12f),
        ConfigHelper::setStarstruckAbilityWalkSpeed);
    ConfigSchema.global(
        ConfigSettings.STAREXPRESS_ABILITY_SPRINT_SPEED,
        () -> readFloatServer("starstruckConfig", "abilitySprintSpeed", 0.15f),
        ConfigHelper::setStarstruckAbilitySprintSpeed);

    // Muzzler
    ConfigSchema.global(
        ConfigSettings.STAREXPRESS_SUFFOCATION_TIME,
        () -> readIntServer("muzzlerConfig", "suffocationTime", 60),
        ConfigHelper::setMuzzlerSuffocationTime);
    ConfigSchema.global(
        ConfigSettings.STAREXPRESS_TAPE_TEAR_CHECK_COUNT,
        () -> readIntServer("muzzlerConfig", "tapeTearCheckCount", 5),
        ConfigHelper::setMuzzlerTapeTearCheckCount);
    ConfigSchema.global(
        ConfigSettings.STAREXPRESS_TAPE_TEAR_MOOD_CHANGE,
        () -> readFloatServer("muzzlerConfig", "tapeTearMoodChange", 0.1f),
        ConfigHelper::setMuzzlerTapeTearMoodChange);
    ConfigSchema.global(
        ConfigSettings.STAREXPRESS_KILL_IF_CHECKED_AT_ZERO,
        () -> readBoolServer("muzzlerConfig", "killIfCheckedAtZero", true),
        ConfigHelper::setMuzzlerKillIfCheckedAtZero);
    ConfigSchema.global(
        ConfigSettings.STAREXPRESS_DISPLAY_SILENCED_TIP_DELAY,
        () -> readIntServer("muzzlerConfig", "displaySilencedTipDelay", 120),
        ConfigHelper::setMuzzlerDisplaySilencedTipDelay);

    // Allergic
    ConfigSchema.global(
        ConfigSettings.STAREXPRESS_NOTHING_CHANCE,
        () -> readIntServer("allergicConfig", "nothingChance", 3),
        ConfigHelper::setAllergicNothingChance);
    ConfigSchema.global(
        ConfigSettings.STAREXPRESS_INSTINCT_CHANCE,
        () -> readIntServer("allergicConfig", "instinctChance", 1),
        ConfigHelper::setAllergicInstinctChance);
    ConfigSchema.global(
        ConfigSettings.STAREXPRESS_ARMOR_CHANCE,
        () -> readIntServer("allergicConfig", "armorChance", 1),
        ConfigHelper::setAllergicArmorChance);
    ConfigSchema.global(
        ConfigSettings.STAREXPRESS_POISON_CHANCE,
        () -> readIntServer("allergicConfig", "poisonChance", 1),
        ConfigHelper::setAllergicPoisonChance);
    ConfigSchema.global(
        ConfigSettings.STAREXPRESS_INSTINCT_DURATION,
        () -> readIntServer("allergicConfig", "instinctDuration", 3),
        ConfigHelper::setAllergicInstinctDuration);
  }

  public static boolean getStarstruckTaskReducesCooldown() {
    return ConfigSettings.STAREXPRESS_TASK_REDUCES_COOLDOWN.get();
  }

  public static void setStarstruckTaskReducesCooldown(boolean value) {
    if (!isLoaded()) return;
    try {
      writeBoolServer("starstruckConfig", "taskReducesCooldown", value);
    } catch (Throwable ignored) {
    }
  }

  public static int getStarstruckTaskCooldownReduction() {
    return ConfigSettings.STAREXPRESS_TASK_COOLDOWN_REDUCTION.get();
  }

  public static void setStarstruckTaskCooldownReduction(int value) {
    if (!isLoaded()) return;
    try {
      writeIntServer("starstruckConfig", "taskCooldownReduction", value);
    } catch (Throwable ignored) {
    }
  }

  public static int getStarstruckAbilityCooldown() {
    return ConfigSettings.STAREXPRESS_ABILITY_COOLDOWN.get();
  }

  public static void setStarstruckAbilityCooldown(int value) {
    if (!isLoaded()) return;
    try {
      writeIntServer("starstruckConfig", "abilityCooldown", value);
    } catch (Throwable ignored) {
    }
  }

  public static int getStarstruckAbilityDuration() {
    return ConfigSettings.STAREXPRESS_ABILITY_DURATION.get();
  }

  public static void setStarstruckAbilityDuration(int value) {
    if (!isLoaded()) return;
    try {
      writeIntServer("starstruckConfig", "abilityDuration", value);
    } catch (Throwable ignored) {
    }
  }

  public static boolean getStarstruckAbilityAffectsMovementSpeed() {
    return ConfigSettings.STAREXPRESS_ABILITY_AFFECTS_MOVEMENT_SPEED.get();
  }

  public static void setStarstruckAbilityAffectsMovementSpeed(boolean value) {
    if (!isLoaded()) return;
    try {
      writeBoolServer("starstruckConfig", "abilityAffectsMovementSpeed", value);
    } catch (Throwable ignored) {
    }
  }

  public static float getStarstruckAbilityWalkSpeed() {
    return ConfigSettings.STAREXPRESS_ABILITY_WALK_SPEED.get();
  }

  public static void setStarstruckAbilityWalkSpeed(float value) {
    if (!isLoaded()) return;
    try {
      writeFloatServer("starstruckConfig", "abilityWalkSpeed", value);
    } catch (Throwable ignored) {
    }
  }

  public static float getStarstruckAbilitySprintSpeed() {
    return ConfigSettings.STAREXPRESS_ABILITY_SPRINT_SPEED.get();
  }

  public static void setStarstruckAbilitySprintSpeed(float value) {
    if (!isLoaded()) return;
    try {
      writeFloatServer("starstruckConfig", "abilitySprintSpeed", value);
    } catch (Throwable ignored) {
    }
  }

  public static int getMuzzlerTapeCooldown() {
    return ConfigSettings.STAREXPRESS_TAPE_COOLDOWN.get();
  }

  public static void setMuzzlerTapeCooldown(int value) {
    if (!isLoaded()) return;
    WatheExtendedServerConfig.set("tapeCooldown", value);
    ItemCooldowns.applyAll();
  }

  public static void applyMuzzlerTapeCooldown(int value) {
    try {
      writeIntServer("muzzlerConfig", "tapeCooldown", value);
    } catch (Throwable ignored) {
    }
  }

  public static int getMuzzlerSuffocationTime() {
    return ConfigSettings.STAREXPRESS_SUFFOCATION_TIME.get();
  }

  public static void setMuzzlerSuffocationTime(int value) {
    if (!isLoaded()) return;
    try {
      writeIntServer("muzzlerConfig", "suffocationTime", value);
    } catch (Throwable ignored) {
    }
  }

  public static int getMuzzlerTapeTearCheckCount() {
    return ConfigSettings.STAREXPRESS_TAPE_TEAR_CHECK_COUNT.get();
  }

  public static void setMuzzlerTapeTearCheckCount(int value) {
    if (!isLoaded()) return;
    try {
      writeIntServer("muzzlerConfig", "tapeTearCheckCount", value);
    } catch (Throwable ignored) {
    }
  }

  public static float getMuzzlerTapeTearMoodChange() {
    return ConfigSettings.STAREXPRESS_TAPE_TEAR_MOOD_CHANGE.get();
  }

  public static void setMuzzlerTapeTearMoodChange(float value) {
    if (!isLoaded()) return;
    try {
      writeFloatServer("muzzlerConfig", "tapeTearMoodChange", value);
    } catch (Throwable ignored) {
    }
  }

  public static boolean getMuzzlerKillIfCheckedAtZero() {
    return ConfigSettings.STAREXPRESS_KILL_IF_CHECKED_AT_ZERO.get();
  }

  public static void setMuzzlerKillIfCheckedAtZero(boolean value) {
    if (!isLoaded()) return;
    try {
      writeBoolServer("muzzlerConfig", "killIfCheckedAtZero", value);
    } catch (Throwable ignored) {
    }
  }

  public static int getMuzzlerDisplaySilencedTipDelay() {
    return ConfigSettings.STAREXPRESS_DISPLAY_SILENCED_TIP_DELAY.get();
  }

  public static void setMuzzlerDisplaySilencedTipDelay(int value) {
    if (!isLoaded()) return;
    try {
      writeIntServer("muzzlerConfig", "displaySilencedTipDelay", value);
    } catch (Throwable ignored) {
    }
  }

  public static int getAllergicNothingChance() {
    return ConfigSettings.STAREXPRESS_NOTHING_CHANCE.get();
  }

  public static void setAllergicNothingChance(int value) {
    if (!isLoaded()) return;
    try {
      writeIntServer("allergicConfig", "nothingChance", value);
    } catch (Throwable ignored) {
    }
  }

  public static int getAllergicInstinctChance() {
    return ConfigSettings.STAREXPRESS_INSTINCT_CHANCE.get();
  }

  public static void setAllergicInstinctChance(int value) {
    if (!isLoaded()) return;
    try {
      writeIntServer("allergicConfig", "instinctChance", value);
    } catch (Throwable ignored) {
    }
  }

  public static int getAllergicArmorChance() {
    return ConfigSettings.STAREXPRESS_ARMOR_CHANCE.get();
  }

  public static void setAllergicArmorChance(int value) {
    if (!isLoaded()) return;
    try {
      writeIntServer("allergicConfig", "armorChance", value);
    } catch (Throwable ignored) {
    }
  }

  public static int getAllergicPoisonChance() {
    return ConfigSettings.STAREXPRESS_POISON_CHANCE.get();
  }

  public static void setAllergicPoisonChance(int value) {
    if (!isLoaded()) return;
    try {
      writeIntServer("allergicConfig", "poisonChance", value);
    } catch (Throwable ignored) {
    }
  }

  public static int getAllergicInstinctDuration() {
    return ConfigSettings.STAREXPRESS_INSTINCT_DURATION.get();
  }

  public static void setAllergicInstinctDuration(int value) {
    if (!isLoaded()) return;
    try {
      writeIntServer("allergicConfig", "instinctDuration", value);
    } catch (Throwable ignored) {
    }
  }
}
