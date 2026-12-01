package cat.rezelyn.watheextended.network;

import cat.rezelyn.orelib.api.network.RuntimeSetting;
import cat.rezelyn.watheextended.WatheExtendedServerConfig;
import cat.rezelyn.watheextended.api.AbilityCue;
import cat.rezelyn.watheextended.api.ModifiersId;
import cat.rezelyn.watheextended.api.RolesId;
import cat.rezelyn.watheextended.component.WatheExtendedWorldComponent;
import cat.rezelyn.watheextended.game.ItemPrices;
import dev.doctor4t.wathe.cca.GameWorldComponent;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Predicate;

/**
 * Exposes every setting of this mod through {@link ConfigSchema}
 *
 * <p>Two kinds of entries exist:
 *
 * <ul>
 *   <li><b>world</b> entries live in {@link WatheExtendedWorldComponent} and are stored per world
 *   <li><b>global</b> entries live in {@link WatheExtendedServerConfig} and are stored in the
 *       config file
 * </ul>
 *
 * Registry keys are part of the wire/preset format, so renaming one breaks saved presets
 */
public final class ConfigEntries {

  private ConfigEntries() {}

  public static void register() {
    registerWorldEntries();
    registerGlobalEntries();

    WatheExtendedServerConfig.ROLEPLAY_ITEM_DEFAULTS.forEach(
        (id, def) ->
            ConfigSchema.editorGlobal(
                ConfigSettings.roleplayItem(id, def),
                () -> WatheExtendedServerConfig.isRoleplayItemEnabled(id),
                value -> WatheExtendedServerConfig.setRoleplayItemEnabled(id, value)));
  }

  static void registerChances(Set<String> dynamicKeys) {
    for (String id : RolesId.get()) {
      var setting = ConfigSettings.roleChance(id);
      if (!dynamicKeys.add(setting.key().id())) continue;
      ConfigSchema.global(setting, () -> WatheExtendedServerConfig.getRoleChance(id),
          value -> WatheExtendedServerConfig.setRoleChance(id, value));
    }
    for (String id : ModifiersId.get()) {
      var setting = ConfigSettings.modifierChance(id);
      if (!dynamicKeys.add(setting.key().id())) continue;
      ConfigSchema.global(setting, () -> WatheExtendedServerConfig.getModifierChance(id),
          value -> WatheExtendedServerConfig.setModifierChance(id, value));
    }
  }

  /** Registers the per-world entries (map setup and game rule toggles) */
  private static void registerWorldEntries() {
    // Map Effect
    ConfigSchema.editorWorld(
        ConfigSettings.MAP_GAME_MODE,
        world -> WatheExtendedWorldComponent.KEY.get(world).getGameModeSelection(),
        (world, value) ->
            WatheExtendedWorldComponent.KEY.get(world).setConfiguredGameMode(value));
    ConfigSchema.editorWorld(
        ConfigSettings.MAP_GAME_TIME,
        world -> WatheExtendedWorldComponent.KEY.get(world).getGameTimeOfDay(),
        (world, value) -> WatheExtendedWorldComponent.KEY.get(world).setGameTimeOfDay(value));
    ConfigSchema.editorWorld(
        ConfigSettings.MAP_GENERIC,
        world -> WatheExtendedWorldComponent.KEY.get(world).isGenericMapEffectEnabled(),
        (world, value) ->
            WatheExtendedWorldComponent.KEY.get(world).setGenericMapEffectEnabled(value));
    ConfigSchema.editorWorld(
        ConfigSettings.MAP_LOBBY_TIME,
        world -> WatheExtendedWorldComponent.KEY.get(world).getLobbyTimeOfDay(),
        (world, value) -> WatheExtendedWorldComponent.KEY.get(world).setLobbyTimeOfDay(value));
    ConfigSchema.editorWorld(
        ConfigSettings.MAP_DURATION,
        world -> WatheExtendedWorldComponent.KEY.get(world).getGameDurationMinutes(),
        (world, value) ->
            WatheExtendedWorldComponent.KEY.get(world).setGameDurationMinutes(value));
    ConfigSchema.editorWorld(
        ConfigSettings.SECRET_MURDER_CHANCE,
        world ->
            Math.round(GameWorldComponent.KEY.get(world).getSecretMurderRoundChance() * 100),
        (world, value) ->
            GameWorldComponent.KEY
                .get(world)
                .setSecretMurderRoundChance(Math.clamp(value, 0, 100) / 100.0f));

    // Gamerules
    registerWorldFlag(
        ConfigSettings.PLAYER_COLLISIONS, true,
        WatheExtendedWorldComponent::isPlayerCollisionsEnabled,
        WatheExtendedWorldComponent::setPlayerCollisionsEnabled);
    registerWorldFlag(
        ConfigSettings.RTP_ENABLED, false,
        WatheExtendedWorldComponent::isRtpEnabled,
        WatheExtendedWorldComponent::setRtpEnabled);
    registerWorldFlag(
        ConfigSettings.BLOCK_PROTECTION, false,
        WatheExtendedWorldComponent::isBlockInteractionsProtected,
        WatheExtendedWorldComponent::setBlockInteractionsProtected);
    registerWorldFlag(
        ConfigSettings.ITEM_BOUNDS_CHECK, false,
        WatheExtendedWorldComponent::isItemBoundsCheckEnabled,
        WatheExtendedWorldComponent::setItemBoundsCheckEnabled);
    registerWorldFlag(
        ConfigSettings.FORBIDDEN_LOVERS, false,
        WatheExtendedWorldComponent::isForbiddenLoversEnabled,
        WatheExtendedWorldComponent::setForbiddenLoversEnabled);
  }

  /** Registers the global entries, grouped by feature */
  private static void registerGlobalEntries() {
    // General
    ConfigSchema.global(
        ConfigSettings.JUMP_MODE,
        () -> WatheExtendedServerConfig.jumpMode,
        value -> WatheExtendedServerConfig.set("jumpMode", value));
    ConfigSchema.editorGlobal(
        ConfigSettings.FORBIDDEN_LOVERS_CHANCE,
        () -> WatheExtendedServerConfig.forbiddenLoversChance,
        value -> WatheExtendedServerConfig.set("forbiddenLoversChance", value));
    ConfigSchema.global(
        ConfigSettings.SUPPRESS_ABILITY_VFX_SFX,
        () -> WatheExtendedServerConfig.suppressAbilityVfxSfx,
        value -> WatheExtendedServerConfig.set("suppressAbilityVfxSfx", value));
    ConfigSchema.global(
        ConfigSettings.PLACED_TRAPS_VISIBLE,
        () -> WatheExtendedServerConfig.placedTrapsVisible,
        value -> WatheExtendedServerConfig.set("placedTrapsVisible", value));
    for (AbilityCue cue : AbilityCue.values()) {
      ConfigSchema.editorGlobal(ConfigSettings.audibleAbilityCue(cue.role), cue::isPublic, value -> {
        WatheExtendedServerConfig.audibleAbilityCues.put(cue.role.toString(), value);
        WatheExtendedServerConfig.save();
      });
    }

    ConfigSchema.editorGlobal(
        ConfigSettings.SHOOT_INNOCENT_PUNISHMENT_MODE,
        () -> WatheExtendedServerConfig.shootInnocentPunishmentMode,
        value -> WatheExtendedServerConfig.set("shootInnocentPunishmentMode", value));
    ConfigSchema.editorGlobal(
        ConfigSettings.KILL_INCREASE_TIME,
        () -> WatheExtendedServerConfig.killIncreaseTime,
        value -> WatheExtendedServerConfig.set("killIncreaseTime", value));

    // Introverted Modifier
    ConfigSchema.global(
        ConfigSettings.INTROVERTED_CROWD_COUNT,
        () -> WatheExtendedServerConfig.introvertedCrowdCount,
        value -> WatheExtendedServerConfig.set("introvertedCrowdCount", value));
    ConfigSchema.global(
        ConfigSettings.INTROVERTED_CROWD_RANGE,
        () -> WatheExtendedServerConfig.introvertedCrowdRange,
        value -> WatheExtendedServerConfig.set("introvertedCrowdRange", value));
    ConfigSchema.editorGlobal(
        ConfigSettings.INTROVERTED_CROWD_DRAIN_MULTIPLIER,
        () -> WatheExtendedServerConfig.introvertedCrowdDrainMultiplier,
        value -> WatheExtendedServerConfig.set("introvertedCrowdDrainMultiplier", value));
    ConfigSchema.editorGlobal(
        ConfigSettings.INTROVERTED_ALONE_DRAIN_MULTIPLIER,
        () -> WatheExtendedServerConfig.introvertedAloneDrainMultiplier,
        value -> WatheExtendedServerConfig.set("introvertedAloneDrainMultiplier", value));

    // Taxed Modifier
    ConfigSchema.global(
        ConfigSettings.TAXED_COIN_REDUCTION,
        () -> WatheExtendedServerConfig.taxedCoinReduction,
        value -> WatheExtendedServerConfig.set("taxedCoinReduction", value));
    ConfigSchema.global(
        ConfigSettings.TAXED_KILL_THRESHOLD,
        () -> WatheExtendedServerConfig.taxedKillThreshold,
        value -> WatheExtendedServerConfig.set("taxedKillThreshold", value));
    ConfigSchema.global(
        ConfigSettings.TAXED_KILL_WINDOW_SECONDS,
        () -> WatheExtendedServerConfig.taxedKillWindowSeconds,
        value -> WatheExtendedServerConfig.set("taxedKillWindowSeconds", value));

    // Adaptive Modifier
    ConfigSchema.global(
        ConfigSettings.ADAPTIVE_PENALTY_REDUCTION,
        () -> WatheExtendedServerConfig.adaptivePenaltyReduction,
        value -> WatheExtendedServerConfig.set("adaptivePenaltyReduction", value));
    ConfigSchema.global(
        ConfigSettings.ADAPTIVE_BONUS_MULTIPLIER,
        () -> WatheExtendedServerConfig.adaptiveBonusMultiplier,
        value -> WatheExtendedServerConfig.set("adaptiveBonusMultiplier", value));

    // Cleaner
    ConfigSchema.global(
        ConfigSettings.CLEANER_PLAYER_LIMIT,
        () -> WatheExtendedServerConfig.cleanerPlayerLimit,
        value -> WatheExtendedServerConfig.set("cleanerPlayerLimit", value));
    ConfigSchema.editorGlobal(
        ConfigSettings.CLEANER_ACID_BARREL_COINS,
        () -> WatheExtendedServerConfig.cleanerAcidBarrelCoins,
        value -> {
          WatheExtendedServerConfig.set("cleanerAcidBarrelCoins", value);
          ItemPrices.applyAll();
        });
    ConfigSchema.editorGlobal(
        ConfigSettings.CLEANER_ACID_BARREL_COIN_BONUS_ENABLED,
        () -> WatheExtendedServerConfig.cleanerAcidBarrelCoinBonusEnabled,
        value -> {
          WatheExtendedServerConfig.set("cleanerAcidBarrelCoinBonusEnabled", value);
          ItemPrices.applyAll();
        });

    // Morphling
    ConfigSchema.global(
        ConfigSettings.MORPHLING_CAN_CANCEL_ABILITY,
        () -> WatheExtendedServerConfig.morphlingCanCancelAbility,
        value -> WatheExtendedServerConfig.set("morphlingCanCancelAbility", value));
    ConfigSchema.editorGlobal(
        ConfigSettings.MORPHLING_ABILITY_DURATION,
        () -> WatheExtendedServerConfig.morphlingAbilityDuration,
        value -> WatheExtendedServerConfig.set("morphlingAbilityDuration", value));
    ConfigSchema.editorGlobal(
        ConfigSettings.MORPHLING_ABILITY_COOLDOWN,
        () -> WatheExtendedServerConfig.morphlingAbilityCooldown,
        value -> WatheExtendedServerConfig.set("morphlingAbilityCooldown", value));

    // Avaricious
    ConfigSchema.editorGlobal(
        ConfigSettings.AVARICIOUS_ABILITY_COOLDOWN,
        () -> WatheExtendedServerConfig.avariciousAbilityCooldown,
        value -> WatheExtendedServerConfig.set("avariciousAbilityCooldown", value));
    ConfigSchema.editorGlobal(
        ConfigSettings.AVARICIOUS_BASE_INCOME,
        () -> WatheExtendedServerConfig.avariciousBaseIncome,
        value -> WatheExtendedServerConfig.set("avariciousBaseIncome", value));
    ConfigSchema.editorGlobal(
        ConfigSettings.AVARICIOUS_MAX_DISTANCE,
        () -> WatheExtendedServerConfig.avariciousMaxDistance,
        value -> WatheExtendedServerConfig.set("avariciousMaxDistance", value));
    ConfigSchema.editorGlobal(
        ConfigSettings.AVARICIOUS_INCOME_STEP,
        () -> WatheExtendedServerConfig.avariciousIncomeStep,
        value -> WatheExtendedServerConfig.set("avariciousIncomeStep", value));

    // Necromancer
    ConfigSchema.editorGlobal(
        ConfigSettings.NECROMANCER_ABILITY_COOLDOWN,
        () -> WatheExtendedServerConfig.necromancerAbilityCooldown,
        value -> WatheExtendedServerConfig.set("necromancerAbilityCooldown", value));

    // Phantom
    ConfigSchema.global(
        ConfigSettings.PHANTOM_CAN_CANCEL_ABILITY,
        () -> WatheExtendedServerConfig.phantomCanCancelAbility,
        value -> WatheExtendedServerConfig.set("phantomCanCancelAbility", value));
    ConfigSchema.editorGlobal(
        ConfigSettings.PHANTOM_ABILITY_DURATION,
        () -> WatheExtendedServerConfig.phantomAbilityDuration,
        value -> WatheExtendedServerConfig.set("phantomAbilityDuration", value));
    ConfigSchema.editorGlobal(
        ConfigSettings.PHANTOM_ABILITY_COOLDOWN,
        () -> WatheExtendedServerConfig.phantomAbilityCooldown,
        value -> WatheExtendedServerConfig.set("phantomAbilityCooldown", value));

    // Mood
    ConfigSchema.global(
        ConfigSettings.MOOD_DEPRESSED_ABILITY_DISABLE_ENABLED,
        () -> WatheExtendedServerConfig.moodDisableAbilityWhenDepressed,
        value -> WatheExtendedServerConfig.set("moodDisableAbilityWhenDepressed", value));
    ConfigSchema.global(
        ConfigSettings.MOOD_DEPRESSED_ABILITY_DISABLE_TIME,
        () -> WatheExtendedServerConfig.moodDisableAbilityWhenDepressedDelay,
        value -> WatheExtendedServerConfig.set("moodDisableAbilityWhenDepressedDelay", value));
    ConfigSchema.editorGlobal(
        ConfigSettings.MOOD_DEPRESSED_PREVENT_SPRINT_ENABLED,
        () -> WatheExtendedServerConfig.moodDisableSprintingWhenDepressed,
        value -> WatheExtendedServerConfig.set("moodDisableSprintingWhenDepressed", value));

    // Instinct
    ConfigSchema.global(
        ConfigSettings.INSTINCT_CAPACITY,
        () -> WatheExtendedServerConfig.instinctCapacity,
        value -> WatheExtendedServerConfig.set("instinctCapacity", value));
    ConfigSchema.global(
        ConfigSettings.INSTINCT_DRAIN_RATE,
        () -> WatheExtendedServerConfig.instinctDrainRate,
        value -> WatheExtendedServerConfig.set("instinctDrainRate", value));
    ConfigSchema.global(
        ConfigSettings.INSTINCT_RELOAD_RATE,
        () -> WatheExtendedServerConfig.instinctReloadRate,
        value -> WatheExtendedServerConfig.set("instinctReloadRate", value));

    // Passive Income Balance
    ConfigSchema.editorGlobal(
        ConfigSettings.BALANCE_BASE_PASSIVE_INCOME,
        () -> WatheExtendedServerConfig.basePassiveIncome,
        value -> WatheExtendedServerConfig.set("basePassiveIncome", value));
    ConfigSchema.editorGlobal(
        ConfigSettings.BALANCE_ADJUST_PASSIVE_INCOME,
        () -> WatheExtendedServerConfig.adjustPassiveIncome,
        value -> WatheExtendedServerConfig.set("adjustPassiveIncome", value));
    ConfigSchema.editorGlobal(
        ConfigSettings.BALANCE_MAX_PASSIVE_INCOME_DISTANCE,
        () -> WatheExtendedServerConfig.maxPassiveIncomeDistance,
        value -> WatheExtendedServerConfig.set("maxPassiveIncomeDistance", value));
    ConfigSchema.editorGlobal(
        ConfigSettings.BALANCE_MIN_PASSIVE_INCOME,
        () -> WatheExtendedServerConfig.minPassiveIncome,
        value -> WatheExtendedServerConfig.set("minPassiveIncome", value));

    // Last Stand
    ConfigSchema.global(
        ConfigSettings.LAST_STAND_ENABLED,
        () -> WatheExtendedServerConfig.lastStandEnabled,
        value -> WatheExtendedServerConfig.set("lastStandEnabled", value));
    ConfigSchema.editorGlobal(
        ConfigSettings.LAST_STAND_COOLDOWN,
        () -> WatheExtendedServerConfig.lastStandCooldown,
        value -> WatheExtendedServerConfig.set("lastStandCooldown", value));

    // Notifications
    ConfigSchema.global(
        ConfigSettings.DREAMER_IMPRINT_NOTIFICATION_ENABLED,
        () -> WatheExtendedServerConfig.dreamerImprintNotificationEnabled,
        value -> WatheExtendedServerConfig.set("dreamerImprintNotificationEnabled", value));
    ConfigSchema.editorGlobal(
        ConfigSettings.ARSONIST_DOUSED_NOTIFICATION_ENABLED,
        () -> WatheExtendedServerConfig.arsonistDousedNotificationEnabled,
        value -> WatheExtendedServerConfig.set("arsonistDousedNotificationEnabled", value));
    ConfigSchema.editorGlobal(
        ConfigSettings.ARSONIST_DOUSED_NOTIFICATION_DELAY,
        () -> WatheExtendedServerConfig.arsonistDousedNotificationDelay,
        value -> WatheExtendedServerConfig.set("arsonistDousedNotificationDelay", value));
  }

  private static void registerWorldFlag(
      RuntimeSetting<Boolean> setting, boolean gameplay,
      Predicate<WatheExtendedWorldComponent> getter,
      BiConsumer<WatheExtendedWorldComponent, Boolean> setter) {
    ConfigSchema.bind(setting, gameplay,
        world -> {
          try {
            return getter.test(WatheExtendedWorldComponent.KEY.get(world));
          } catch (RuntimeException unavailable) {
            return setting.fallback();
          }
        },
        (world, value) -> setter.accept(WatheExtendedWorldComponent.KEY.get(world), value));
  }
}
