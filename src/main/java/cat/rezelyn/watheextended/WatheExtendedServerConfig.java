package cat.rezelyn.watheextended;

import cat.rezelyn.orelib.api.network.RuntimeSetting;
import cat.rezelyn.orelib.api.setting.SettingKey;
import cat.rezelyn.orelib.api.config.ConfigFile;
import cat.rezelyn.orelib.api.config.StaticFieldConfig;
import cat.rezelyn.watheextended.network.config.CommandSettings;
import cat.rezelyn.watheextended.network.config.ConfigSchema;
import cat.rezelyn.watheextended.network.config.pronouns.PronounsManager;
import cat.rezelyn.watheextended.api.MapVariables;
import cat.rezelyn.watheextended.api.config.AddonConfig;
import cat.rezelyn.watheextended.api.config.AddonSources;
import cat.rezelyn.watheextended.component.WatheExtendedWorldComponent;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import dev.doctor4t.wathe.cca.AutoStartComponent;
import dev.doctor4t.wathe.cca.GameWorldComponent;
import dev.doctor4t.wathe.cca.MapVariablesWorldComponent.PosWithOrientation;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.World;

import java.util.*;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.stream.Stream;

/** Server settings, their synchronized keys, and persistence in watheextended/server.json. */
public final class WatheExtendedServerConfig {

    private static final StaticFieldConfig CONFIG = ConfigFile.inConfigDir("watheextended/server.json").bindStaticFields(WatheExtendedServerConfig.class);
    public static final Identifier ID = WatheExtended.id("config");

    private static final Codec<Integer> INTEGER = Codec.STRING.comapFlatMap(raw -> {
        try {
            return DataResult.success(Integer.parseInt(raw));
        } catch (NumberFormatException e) {
            return DataResult.error(() -> "Expected an integer");
        }
    }, Object::toString);

    private static final Codec<Float> DECIMAL = Codec.STRING.comapFlatMap(raw -> {
        try {
            float value = Float.parseFloat(raw);
            if (Float.isFinite(value)) return DataResult.success(value);
        } catch (NumberFormatException ignored) {
        }
        return DataResult.error(() -> "Expected a finite number");
    }, Object::toString);

    private static final Codec<Boolean> BOOLEAN = Codec.STRING.comapFlatMap(raw -> switch (raw) {
        case "true" -> DataResult.success(true);
        case "false" -> DataResult.success(false);

        default -> DataResult.error(() -> "Expected true or false");
    }, Object::toString);

    public static final RuntimeSetting<List<String>> UNAVAILABLE_ADDON_SETTINGS = list("compat.unavailableSettings");

    /**
     * <h1>Wathe (+ Extended)
     */
    public static final FileSetting<Float> ADAPTIVE_BONUS_MULTIPLIER = new FileSetting<>(
            decimal("watheextended.adaptive.bonusMultiplier", 0.50f), "adaptiveBonusMultiplier");
    private static float adaptiveBonusMultiplier = ADAPTIVE_BONUS_MULTIPLIER.fileDefault();

    public static final FileSetting<Float> ADAPTIVE_PENALTY_REDUCTION = new FileSetting<>(
            decimal("watheextended.adaptive.penaltyReduction", 0.50f), "adaptivePenaltyReduction");
    private static float adaptivePenaltyReduction = ADAPTIVE_PENALTY_REDUCTION.fileDefault();

    public static final FileSetting<Integer> ARSONIST_DOUSED_NOTIFICATION_DELAY = new FileSetting<>(
            integer("watheextended.arsonist.dousedNotificationDelay", 10), "arsonistDousedNotificationDelay");
    private static int arsonistDousedNotificationDelay = ARSONIST_DOUSED_NOTIFICATION_DELAY.fileDefault();

    public static final FileSetting<Boolean> ARSONIST_DOUSED_NOTIFICATION_ENABLED = new FileSetting<>(
            bool("watheextended.arsonist.dousedNotificationEnabled", true), "arsonistDousedNotificationEnabled");
    private static boolean arsonistDousedNotificationEnabled = ARSONIST_DOUSED_NOTIFICATION_ENABLED.fileDefault();

    public static final FileSetting<Integer> AVARICIOUS_ABILITY_COOLDOWN = new FileSetting<>(
            integer("watheextended.avaricious.abilityCooldown", 60), "avariciousAbilityCooldown");
    private static int avariciousAbilityCooldown = AVARICIOUS_ABILITY_COOLDOWN.fileDefault();

    public static final FileSetting<Integer> AVARICIOUS_BASE_INCOME = new FileSetting<>(
            integer("watheextended.avaricious.baseIncome", 30), "avariciousBaseIncome");
    private static int avariciousBaseIncome = AVARICIOUS_BASE_INCOME.fileDefault();

    public static final FileSetting<Float> AVARICIOUS_MAX_DISTANCE = new FileSetting<>(
            decimal("watheextended.avaricious.maxDistance", 5.5f), "avariciousMaxDistance");
    private static float avariciousMaxDistance = AVARICIOUS_MAX_DISTANCE.fileDefault();

    public static final FileSetting<Float> AVARICIOUS_INCOME_STEP = new FileSetting<>(
            decimal("watheextended.avaricious.incomeStep", 0.5f), "avariciousIncomeStep");
    private static float avariciousIncomeStep = AVARICIOUS_INCOME_STEP.fileDefault();

    public static final FileSetting<Boolean> BALANCE_ADJUST_PASSIVE_INCOME = new FileSetting<>(
            bool("watheextended.balance.adjustPassiveIncome", false), "adjustPassiveIncome");
    private static boolean adjustPassiveIncome = BALANCE_ADJUST_PASSIVE_INCOME.fileDefault();

    public static final FileSetting<Integer> BALANCE_BASE_PASSIVE_INCOME = new FileSetting<>(
            integer("watheextended.balance.basePassiveIncome", 5), "basePassiveIncome");
    private static int basePassiveIncome = BALANCE_BASE_PASSIVE_INCOME.fileDefault();

    public static final FileSetting<Integer> BALANCE_MAX_PASSIVE_INCOME_DISTANCE = new FileSetting<>(
            integer("watheextended.balance.maxPassiveIncomeDistance", 10), "maxPassiveIncomeDistance");
    private static int maxPassiveIncomeDistance = BALANCE_MAX_PASSIVE_INCOME_DISTANCE.fileDefault();

    public static final FileSetting<Integer> BALANCE_MIN_PASSIVE_INCOME = new FileSetting<>(
            integer("watheextended.balance.minPassiveIncome", 0), "minPassiveIncome");
    private static int minPassiveIncome = BALANCE_MIN_PASSIVE_INCOME.fileDefault();

    public static final FileSetting<Integer> BLACKOUT_COOLDOWN = new FileSetting<>(
            integer("watheextended.blackout.cooldown", 300), "blackoutCooldown");
    private static int blackoutCooldown = BLACKOUT_COOLDOWN.fileDefault();

    public static final FileSetting<Integer> BLACKOUT_PRICE = new FileSetting<>(
            integer("watheextended.blackout.price", 200), "blackoutPrice");
    private static int blackoutPrice = BLACKOUT_PRICE.fileDefault();

    public static final FileSetting<Integer> BLOWGUN_COOLDOWN = new FileSetting<>(
            integer("watheextended.blowgun.cooldown", 60), "blowgunCooldown");
    private static int blowgunCooldown = BLOWGUN_COOLDOWN.fileDefault();

    public static final FileSetting<Integer> BLOWGUN_PRICE = new FileSetting<>(
            integer("watheextended.blowgun.price", 175), "blowgunPrice");
    private static int blowgunPrice = BLOWGUN_PRICE.fileDefault();

    public static final FileSetting<Integer> BODY_BAG_COOLDOWN = new FileSetting<>(
            integer("watheextended.bodyBag.cooldown", 300), "bodyBagCooldown");
    private static int bodyBagCooldown = BODY_BAG_COOLDOWN.fileDefault();

    public static final FileSetting<Integer> BODY_BAG_PRICE = new FileSetting<>(
            integer("watheextended.bodyBag.price", 200), "bodyBagPrice");
    private static int bodyBagPrice = BODY_BAG_PRICE.fileDefault();

    public static final FileSetting<Integer> CAPTURE_DEVICE_COOLDOWN = new FileSetting<>(
            integer("watheextended.captureDevice.cooldown", 60), "captureDeviceCooldown");
    private static int captureDeviceCooldown = CAPTURE_DEVICE_COOLDOWN.fileDefault();

    public static final FileSetting<Integer> CAPTURE_DEVICE_PRICE = new FileSetting<>(
            integer("watheextended.captureDevice.price", 100), "captureDevicePrice");
    private static int captureDevicePrice = CAPTURE_DEVICE_PRICE.fileDefault();

    public static final FileSetting<Boolean> CLEANER_ACID_BARREL_COIN_BONUS_ENABLED = new FileSetting<>(
            bool("watheextended.cleaner.acidBarrelCoinBonusEnabled", false), "cleanerAcidBarrelCoinBonusEnabled");
    private static boolean cleanerAcidBarrelCoinBonusEnabled = CLEANER_ACID_BARREL_COIN_BONUS_ENABLED.fileDefault();

    public static final FileSetting<Integer> CLEANER_ACID_BARREL_COINS = new FileSetting<>(
            integer("watheextended.cleaner.acidBarrelCoins", 50), "cleanerAcidBarrelCoins");
    private static int cleanerAcidBarrelCoins = CLEANER_ACID_BARREL_COINS.fileDefault();

    public static final FileSetting<Integer> CLEANER_PLAYER_LIMIT = new FileSetting<>(
            integer("watheextended.cleaner.playerLimit", 10), "cleanerPlayerLimit");
    private static int cleanerPlayerLimit = CLEANER_PLAYER_LIMIT.fileDefault();

    public static final FileSetting<Integer> CROWBAR_COOLDOWN = new FileSetting<>(
            integer("watheextended.crowbar.cooldown", 10), "crowbarCooldown");
    private static int crowbarCooldown = CROWBAR_COOLDOWN.fileDefault();

    public static final FileSetting<Integer> CROWBAR_PRICE = new FileSetting<>(
            integer("watheextended.crowbar.price", 25), "crowbarPrice");
    private static int crowbarPrice = CROWBAR_PRICE.fileDefault();

    public static final FileSetting<Boolean> DREAMER_IMPRINT_NOTIFICATION_ENABLED = new FileSetting<>(
            bool("watheextended.dreamer.imprintNotificationEnabled", true), "dreamerImprintNotificationEnabled");
    private static boolean dreamerImprintNotificationEnabled = DREAMER_IMPRINT_NOTIFICATION_ENABLED.fileDefault();

    public static final FileSetting<Integer> FIRECRACKER_PRICE = new FileSetting<>(
            integer("watheextended.firecracker.price", 10), "firecrackerPrice");
    private static int firecrackerPrice = FIRECRACKER_PRICE.fileDefault();

    public static final FileSetting<Float> FORBIDDEN_LOVERS_CHANCE = new FileSetting<>(
            decimal("watheextended.forbiddenLovers.chance", 0.25f), "forbiddenLoversChance");
    private static float forbiddenLoversChance = FORBIDDEN_LOVERS_CHANCE.fileDefault();

    public static final FileSetting<Integer> GRENADE_COOLDOWN = new FileSetting<>(
            integer("watheextended.grenade.cooldown", 90), "grenadeCooldown");
    private static int grenadeCooldown = GRENADE_COOLDOWN.fileDefault();

    public static final FileSetting<Integer> GRENADE_PRICE = new FileSetting<>(
            integer("watheextended.grenade.price", 350), "grenadePrice");
    private static int grenadePrice = GRENADE_PRICE.fileDefault();

    public static final FileSetting<Boolean> HAUNTED_ALLOW_KILLERS_TO_HAUNT = new FileSetting<>(
            bool("watheextended.haunted.allowKillersToHaunt", true), "hauntedAllowKillersToHaunt");
    private static boolean hauntedAllowKillersToHaunt = HAUNTED_ALLOW_KILLERS_TO_HAUNT.fileDefault();

    public static final FileSetting<Float> HAUNTED_VOICES_MAX_DISTANCE_MULTIPLIER = new FileSetting<>(
            decimal("watheextended.haunted.voicesMaxDistanceMultiplier", 0.5f), "hauntedVoicesMaxDistanceMultiplier");
    private static float hauntedVoicesMaxDistanceMultiplier = HAUNTED_VOICES_MAX_DISTANCE_MULTIPLIER.fileDefault();

    public static final FileSetting<Integer> HUNTING_KNIFE_COOLDOWN = new FileSetting<>(
            integer("watheextended.huntingKnife.cooldown", 45), "huntingKnifeCooldown");
    private static int huntingKnifeCooldown = HUNTING_KNIFE_COOLDOWN.fileDefault();

    public static final FileSetting<Integer> HUNTING_KNIFE_PRICE = new FileSetting<>(
            integer("watheextended.huntingKnife.price", 100), "huntingKnifePrice");
    private static int huntingKnifePrice = HUNTING_KNIFE_PRICE.fileDefault();

    public static final FileSetting<Float> INSTINCT_CAPACITY = new FileSetting<>(
            decimal("watheextended.instinct.capacity", 1200.0f), "instinctCapacity");
    private static float instinctCapacity = INSTINCT_CAPACITY.fileDefault();

    public static final FileSetting<Float> INSTINCT_DRAIN_RATE = new FileSetting<>(
            decimal("watheextended.instinct.drainRate", 60.0f), "instinctDrainRate");
    private static float instinctDrainRate = INSTINCT_DRAIN_RATE.fileDefault();

    public static final FileSetting<Float> INSTINCT_RELOAD_RATE = new FileSetting<>(
            decimal("watheextended.instinct.reloadRate", 20.0f), "instinctReloadRate");
    private static float instinctReloadRate = INSTINCT_RELOAD_RATE.fileDefault();

    public static final FileSetting<Float> INTROVERTED_ALONE_DRAIN_MULTIPLIER = new FileSetting<>(
            decimal("watheextended.introverted.aloneDrainMultiplier", 0.5f), "introvertedAloneDrainMultiplier");
    private static float introvertedAloneDrainMultiplier = INTROVERTED_ALONE_DRAIN_MULTIPLIER.fileDefault();

    public static final FileSetting<Integer> INTROVERTED_CROWD_COUNT = new FileSetting<>(
            integer("watheextended.introverted.crowdCount", 3), "introvertedCrowdCount");
    private static int introvertedCrowdCount = INTROVERTED_CROWD_COUNT.fileDefault();

    public static final FileSetting<Float> INTROVERTED_CROWD_DRAIN_MULTIPLIER = new FileSetting<>(
            decimal("watheextended.introverted.crowdDrainMultiplier", 2.0f), "introvertedCrowdDrainMultiplier");
    private static float introvertedCrowdDrainMultiplier = INTROVERTED_CROWD_DRAIN_MULTIPLIER.fileDefault();

    public static final FileSetting<Float> INTROVERTED_CROWD_RANGE = new FileSetting<>(
            decimal("watheextended.introverted.crowdRange", 5.0f), "introvertedCrowdRange");
    private static float introvertedCrowdRange = INTROVERTED_CROWD_RANGE.fileDefault();

    public static final FileSetting<String> JUMP_MODE = new FileSetting<>(
            string("watheextended.jumpMode", "LOBBY"), "jumpMode");
    private static String jumpMode = JUMP_MODE.fileDefault();

    public static final FileSetting<Integer> KILL_INCREASE_TIME = new FileSetting<>(
            integer("watheextended.killIncreaseTime", 60), "killIncreaseTime");
    private static int killIncreaseTime = KILL_INCREASE_TIME.fileDefault();

    public static final FileSetting<Integer> KNIFE_COOLDOWN = new FileSetting<>(
            integer("watheextended.knife.cooldown", 60), "knifeCooldown");
    private static int knifeCooldown = KNIFE_COOLDOWN.fileDefault();

    public static final FileSetting<Integer> KNIFE_PRICE = new FileSetting<>(
            integer("watheextended.knife.price", 100), "knifePrice");
    private static int knifePrice = KNIFE_PRICE.fileDefault();

    public static final FileSetting<Integer> KNOCKOUT_DRUG_COOLDOWN = new FileSetting<>(
            integer("watheextended.knockoutDrug.cooldown", 60), "knockoutDrugCooldown");
    private static int knockoutDrugCooldown = KNOCKOUT_DRUG_COOLDOWN.fileDefault();

    public static final FileSetting<Integer> KNOCKOUT_DRUG_PRICE = new FileSetting<>(
            integer("watheextended.knockoutDrug.price", 75), "knockoutDrugPrice");
    private static int knockoutDrugPrice = KNOCKOUT_DRUG_PRICE.fileDefault();

    public static final FileSetting<Integer> LAST_STAND_COOLDOWN = new FileSetting<>(
            integer("watheextended.lastStand.cooldown", 30), "lastStandCooldown");
    private static int lastStandCooldown = LAST_STAND_COOLDOWN.fileDefault();

    public static final FileSetting<Boolean> LAST_STAND_ENABLED = new FileSetting<>(
            bool("watheextended.lastStand.enabled", false), "lastStandEnabled");
    private static boolean lastStandEnabled = LAST_STAND_ENABLED.fileDefault();

    public static final FileSetting<Integer> LOCKPICK_COOLDOWN = new FileSetting<>(
            integer("watheextended.lockpick.cooldown", 180), "lockpickCooldown");
    private static int lockpickCooldown = LOCKPICK_COOLDOWN.fileDefault();

    public static final FileSetting<Integer> LOCKPICK_PRICE = new FileSetting<>(
            integer("watheextended.lockpick.price", 50), "lockpickPrice");
    private static int lockpickPrice = LOCKPICK_PRICE.fileDefault();

    public static final FileSetting<Integer> MEDICAL_KIT_COOLDOWN = new FileSetting<>(
            integer("watheextended.medicalKit.cooldown", 60), "medicalKitCooldown");
    private static int medicalKitCooldown = MEDICAL_KIT_COOLDOWN.fileDefault();

    public static final FileSetting<Integer> MEDICAL_KIT_VISIBLE_PLAYER_COUNT = new FileSetting<>(
            integer("watheextended.medicalKit.visiblePlayerCount", 10), "medicalKitVisiblePlayerCount");
    private static int medicalKitVisiblePlayerCount = MEDICAL_KIT_VISIBLE_PLAYER_COUNT.fileDefault();

    public static final FileSetting<Boolean> MOOD_DEPRESSED_ABILITY_DISABLE_ENABLED = new FileSetting<>(
            bool("watheextended.mood.depressedAbilityDisableEnabled", false), "moodDisableAbilityWhenDepressed", true);
    private static boolean moodDisableAbilityWhenDepressed = MOOD_DEPRESSED_ABILITY_DISABLE_ENABLED.fileDefault();

    public static final FileSetting<Integer> MOOD_DEPRESSED_ABILITY_DISABLE_TIME = new FileSetting<>(
            integer("watheextended.mood.depressedAbilityDisableTime", 30), "moodDisableAbilityWhenDepressedDelay", 0);
    private static int moodDisableAbilityWhenDepressedDelay = MOOD_DEPRESSED_ABILITY_DISABLE_TIME.fileDefault();

    public static final FileSetting<Boolean> MOOD_DEPRESSED_PREVENT_SPRINT_ENABLED = new FileSetting<>(
            bool("watheextended.mood.depressedPreventSprintEnabled", true), "moodDisableSprintingWhenDepressed");
    private static boolean moodDisableSprintingWhenDepressed = MOOD_DEPRESSED_PREVENT_SPRINT_ENABLED.fileDefault();

    public static final FileSetting<Integer> MORPHLING_ABILITY_COOLDOWN = new FileSetting<>(
            integer("watheextended.morphling.abilityCooldown", 60), "morphlingAbilityCooldown");
    private static int morphlingAbilityCooldown = MORPHLING_ABILITY_COOLDOWN.fileDefault();

    public static final FileSetting<Integer> MORPHLING_ABILITY_DURATION = new FileSetting<>(
            integer("watheextended.morphling.abilityDuration", 35), "morphlingAbilityDuration");
    private static int morphlingAbilityDuration = MORPHLING_ABILITY_DURATION.fileDefault();

    public static final FileSetting<Boolean> MORPHLING_CAN_CANCEL_ABILITY = new FileSetting<>(
            bool("watheextended.morphling.canCancelAbility", true), "morphlingCanCancelAbility");
    private static boolean morphlingCanCancelAbility = MORPHLING_CAN_CANCEL_ABILITY.fileDefault();

    public static final FileSetting<Integer> NECROMANCER_ABILITY_COOLDOWN = new FileSetting<>(
            integer("watheextended.necromancer.abilityCooldown", 180), "necromancerAbilityCooldown");
    private static int necromancerAbilityCooldown = NECROMANCER_ABILITY_COOLDOWN.fileDefault();

    public static final FileSetting<Integer> NOTE_PRICE = new FileSetting<>(
            integer("watheextended.note.price", 10), "notePrice");
    private static int notePrice = NOTE_PRICE.fileDefault();

    public static final FileSetting<Integer> PAN_COOLDOWN = new FileSetting<>(
            integer("watheextended.pan.cooldown", 45), "panCooldown");
    private static int panCooldown = PAN_COOLDOWN.fileDefault();

    public static final FileSetting<Integer> PAN_PRICE = new FileSetting<>(
            integer("watheextended.pan.price", 250), "panPrice");
    private static int panPrice = PAN_PRICE.fileDefault();

    public static final FileSetting<Integer> PHANTOM_ABILITY_COOLDOWN = new FileSetting<>(
            integer("watheextended.phantom.abilityCooldown", 0), "phantomAbilityCooldown", 60);
    private static int phantomAbilityCooldown = PHANTOM_ABILITY_COOLDOWN.fileDefault();

    public static final FileSetting<Integer> PHANTOM_ABILITY_DURATION = new FileSetting<>(
            integer("watheextended.phantom.abilityDuration", 30), "phantomAbilityDuration");
    private static int phantomAbilityDuration = PHANTOM_ABILITY_DURATION.fileDefault();

    public static final FileSetting<Boolean> PHANTOM_CAN_CANCEL_ABILITY = new FileSetting<>(
            bool("watheextended.phantom.canCancelAbility", true), "phantomCanCancelAbility");
    private static boolean phantomCanCancelAbility = PHANTOM_CAN_CANCEL_ABILITY.fileDefault();

    public static final FileSetting<Integer> PILL_COOLDOWN = new FileSetting<>(
            integer("watheextended.pill.cooldown", 180), "pillCooldown");
    private static int pillCooldown = PILL_COOLDOWN.fileDefault();

    public static final FileSetting<Integer> PILL_PRICE = new FileSetting<>(
            integer("watheextended.pill.price", 300), "pillPrice");
    private static int pillPrice = PILL_PRICE.fileDefault();

    public static final FileSetting<Integer> POISON_INJECTOR_COOLDOWN = new FileSetting<>(
            integer("watheextended.poisonInjector.cooldown", 60), "poisonInjectorCooldown");
    private static int poisonInjectorCooldown = POISON_INJECTOR_COOLDOWN.fileDefault();

    public static final FileSetting<Integer> POISON_INJECTOR_PRICE = new FileSetting<>(
            integer("watheextended.poisonInjector.price", 125), "poisonInjectorPrice");
    private static int poisonInjectorPrice = POISON_INJECTOR_PRICE.fileDefault();

    public static final FileSetting<Integer> POISON_VIAL_PRICE = new FileSetting<>(
            integer("watheextended.poisonVial.price", 100), "poisonVialPrice");
    private static int poisonVialPrice = POISON_VIAL_PRICE.fileDefault();

    public static final FileSetting<Integer> POWER_RESTORATION_COOLDOWN = new FileSetting<>(
            integer("watheextended.powerRestoration.cooldown", 180), "powerRestorationCooldown");
    private static int powerRestorationCooldown = POWER_RESTORATION_COOLDOWN.fileDefault();

    public static final FileSetting<Integer> POWER_RESTORATION_PRICE = new FileSetting<>(
            integer("watheextended.powerRestoration.price", 300), "powerRestorationPrice");
    private static int powerRestorationPrice = POWER_RESTORATION_PRICE.fileDefault();

    public static final FileSetting<Integer> PSYCHO_MODE_COOLDOWN = new FileSetting<>(
            integer("watheextended.psychoMode.cooldown", 300), "psychoModeCooldown");
    private static int psychoModeCooldown = PSYCHO_MODE_COOLDOWN.fileDefault();

    public static final FileSetting<Integer> PSYCHO_MODE_PRICE = new FileSetting<>(
            integer("watheextended.psychoMode.price", 300), "psychoModePrice");
    private static int psychoModePrice = PSYCHO_MODE_PRICE.fileDefault();

    public static final FileSetting<Integer> REFRESH_ABILITY_COOLDOWN_COOLDOWN = new FileSetting<>(
            integer("watheextended.refreshAbilityCooldown.cooldown", 300), "refreshAbilityCooldownCooldown");
    private static int refreshAbilityCooldownCooldown = REFRESH_ABILITY_COOLDOWN_COOLDOWN.fileDefault();

    public static final FileSetting<Integer> REFRESH_ABILITY_COOLDOWN_PRICE = new FileSetting<>(
            integer("watheextended.refreshAbilityCooldown.price", 400), "refreshAbilityCooldownPrice");
    private static int refreshAbilityCooldownPrice = REFRESH_ABILITY_COOLDOWN_PRICE.fileDefault();

    public static final FileSetting<Integer> REFRESH_POTION_EFFECT_COOLDOWN = new FileSetting<>(
            integer("watheextended.refreshPotionEffect.cooldown", 180), "refreshPotionEffectCooldown");
    private static int refreshPotionEffectCooldown = REFRESH_POTION_EFFECT_COOLDOWN.fileDefault();

    public static final FileSetting<Integer> REFRESH_POTION_EFFECT_PRICE = new FileSetting<>(
            integer("watheextended.refreshPotionEffect.price", 200), "refreshPotionEffectPrice");
    private static int refreshPotionEffectPrice = REFRESH_POTION_EFFECT_PRICE.fileDefault();

    public static final FileSetting<Integer> REFRESH_WEAPON_COOLDOWN_COOLDOWN = new FileSetting<>(
            integer("watheextended.refreshWeaponCooldown.cooldown", 180), "refreshWeaponCooldownCooldown");
    private static int refreshWeaponCooldownCooldown = REFRESH_WEAPON_COOLDOWN_COOLDOWN.fileDefault();

    public static final FileSetting<Integer> REFRESH_WEAPON_COOLDOWN_PRICE = new FileSetting<>(
            integer("watheextended.refreshWeaponCooldown.price", 300), "refreshWeaponCooldownPrice");
    private static int refreshWeaponCooldownPrice = REFRESH_WEAPON_COOLDOWN_PRICE.fileDefault();

    public static final FileSetting<Integer> REVOLVER_COOLDOWN = new FileSetting<>(
            integer("watheextended.revolver.cooldown", 10), "revolverCooldown");
    private static int revolverCooldown = REVOLVER_COOLDOWN.fileDefault();

    public static final FileSetting<Integer> REVOLVER_PRICE = new FileSetting<>(
            integer("watheextended.revolver.price", 300), "revolverPrice");
    private static int revolverPrice = REVOLVER_PRICE.fileDefault();

    public static final FileSetting<Integer> SCORPION_PRICE = new FileSetting<>(
            integer("watheextended.scorpion.price", 50), "scorpionPrice");
    private static int scorpionPrice = SCORPION_PRICE.fileDefault();

    public static final FileSetting<String> SHOOT_INNOCENT_PUNISHMENT_MODE = new FileSetting<>(
            string("watheextended.shootInnocentPunishmentMode", "DEFAULT"), "shootInnocentPunishmentMode");
    private static String shootInnocentPunishmentMode = SHOOT_INNOCENT_PUNISHMENT_MODE.fileDefault();

    public static final FileSetting<Integer> SULFURIC_ACID_BARREL_COOLDOWN = new FileSetting<>(
            integer("watheextended.sulfuricAcidBarrel.cooldown", 60), "sulfuricAcidBarrelCooldown");
    private static int sulfuricAcidBarrelCooldown = SULFURIC_ACID_BARREL_COOLDOWN.fileDefault();

    public static final FileSetting<Boolean> SUPPRESS_ABILITY_VFX_SFX = new FileSetting<>(
            bool("watheextended.suppressAbilityVfxSfx", false), "suppressAbilityVfxSfx");
    private static boolean suppressAbilityVfxSfx = SUPPRESS_ABILITY_VFX_SFX.fileDefault();

    public static final FileSetting<Boolean> PLACED_TRAPS_VISIBLE = new FileSetting<>(
            bool("watheextended.placedTrapsVisible", true), "placedTrapsVisible");
    private static boolean placedTrapsVisible = PLACED_TRAPS_VISIBLE.fileDefault();

    public static final FileSetting<Float> TAXED_COIN_REDUCTION = new FileSetting<>(
            decimal("watheextended.taxed.coinReduction", 0.50f), "taxedCoinReduction");
    private static float taxedCoinReduction = TAXED_COIN_REDUCTION.fileDefault();

    public static final FileSetting<Integer> TAXED_KILL_THRESHOLD = new FileSetting<>(
            integer("watheextended.taxed.killThreshold", 1), "taxedKillThreshold");
    private static int taxedKillThreshold = TAXED_KILL_THRESHOLD.fileDefault();

    public static final FileSetting<Integer> TAXED_KILL_WINDOW_SECONDS = new FileSetting<>(
            integer("watheextended.taxed.killWindowSeconds", 60), "taxedKillWindowSeconds");
    private static int taxedKillWindowSeconds = TAXED_KILL_WINDOW_SECONDS.fileDefault();

    public static final FileSetting<Integer> THIEF_ABILITY_COOLDOWN = new FileSetting<>(
            integer("watheextended.thief.abilityCooldown", 90), "thiefAbilityCooldown");
    private static int thiefAbilityCooldown = THIEF_ABILITY_COOLDOWN.fileDefault();

    public static final FileSetting<Integer> WRENCH_COOLDOWN = new FileSetting<>(
            integer("watheextended.wrench.cooldown", 120), "wrenchCooldown");
    private static int wrenchCooldown = WRENCH_COOLDOWN.fileDefault();

    public static final FileSetting<Integer> WRENCH_PRICE = new FileSetting<>(
            integer("watheextended.wrench.price", 100), "wrenchPrice");
    private static int wrenchPrice = WRENCH_PRICE.fileDefault();

    public static final RuntimeSetting<Integer> SECRET_MURDER_CHANCE =
            integer("watheextended.secretMurderChance", 0);

    public static final WorldSetting<Boolean> RTP_ENABLED = new WorldSetting<>(new FileSetting<>(
            bool("watheextended.rtpEnabled", false), "rtpEnabled", false),
            WatheExtendedWorldComponent::isRtpEnabled, WatheExtendedWorldComponent::setRtpEnabled);
    private static boolean rtpEnabled = RTP_ENABLED.file().fileDefault();

    public static final WorldSetting<Boolean> BLOCK_PROTECTION = new WorldSetting<>(new FileSetting<>(
            bool("watheextended.blockProtection", false), "blockProtectionEnabled", false),
            WatheExtendedWorldComponent::isBlockInteractionsProtected, WatheExtendedWorldComponent::setBlockInteractionsProtected);
    private static boolean blockProtectionEnabled = BLOCK_PROTECTION.file().fileDefault();

    public static final WorldSetting<Boolean> PLAYER_COLLISIONS = new WorldSetting<>(new FileSetting<>(
            bool("watheextended.playerCollisions", true), "playerCollisionsEnabled"),
            WatheExtendedWorldComponent::isPlayerCollisionsEnabled, WatheExtendedWorldComponent::setPlayerCollisionsEnabled);
    private static boolean playerCollisionsEnabled = PLAYER_COLLISIONS.file().fileDefault();

    public static final WorldSetting<Integer> MAP_DURATION = new WorldSetting<>(
            integer("watheextended.map.duration", 10), null,
            WatheExtendedWorldComponent::getGameDurationMinutes, WatheExtendedWorldComponent::setGameDurationMinutes);
    public static final WorldSetting<String> MAP_GAME_MODE = new WorldSetting<>(
            string("watheextended.map.gameMode", "MODDED_MURDER"), null,
            WatheExtendedWorldComponent::getGameModeSelection, WatheExtendedWorldComponent::setConfiguredGameMode);
    public static final WorldSetting<String> MAP_GAME_TIME = new WorldSetting<>(
            string("watheextended.map.gameTime", "NIGHT"), null,
            WatheExtendedWorldComponent::getGameTimeOfDay, WatheExtendedWorldComponent::setGameTimeOfDay);
    public static final WorldSetting<Boolean> MAP_GENERIC = new WorldSetting<>(
            bool("watheextended.map.generic", false), null,
            WatheExtendedWorldComponent::isGenericMapEffectEnabled, WatheExtendedWorldComponent::setGenericMapEffectEnabled);
    public static final WorldSetting<String> MAP_LOBBY_TIME = new WorldSetting<>(
            string("watheextended.map.lobbyTime", "DAY"), null,
            WatheExtendedWorldComponent::getLobbyTimeOfDay, WatheExtendedWorldComponent::setLobbyTimeOfDay);
    public static final WorldSetting<Boolean> ITEM_BOUNDS_CHECK = new WorldSetting<>(new FileSetting<>(
            bool("watheextended.itemBoundsCheck", true), "itemBoundsCheckEnabled"),
            WatheExtendedWorldComponent::isItemBoundsCheckEnabled, WatheExtendedWorldComponent::setItemBoundsCheckEnabled);
    private static boolean itemBoundsCheckEnabled = ITEM_BOUNDS_CHECK.file().fileDefault();

    public static final WorldSetting<Boolean> FORBIDDEN_LOVERS = new WorldSetting<>(new FileSetting<>(
            bool("watheextended.forbiddenLovers", false), "forbiddenLoversEnabled"),
            WatheExtendedWorldComponent::isForbiddenLoversEnabled, WatheExtendedWorldComponent::setForbiddenLoversEnabled);
    private static boolean forbiddenLoversEnabled = FORBIDDEN_LOVERS.file().fileDefault();

    /**
     * <h1>HarpyModLoader
     */
    public static final RuntimeSetting<List<String>> HML_DISABLED_ROLES =
            list("hml.disabled");
    public static final RuntimeSetting<List<String>> HML_DISABLED_MODIFIERS =
            list("hml.disabledModifiers");
    public static final RuntimeSetting<Integer> HML_MODIFIER_MAXIMUM =
            integer("hml.modifierMaximum", 1);
    public static final RuntimeSetting<Integer> HML_MODIFIER_MULTIPLIER =
            integer("hml.modifierMultiplier", 1);

    /**
     * <h1>Kin's Wathe
     */
    public static final RuntimeSetting<Integer> KINSWATHE_BELLRINGER_ABILITY_COOLDOWN =
            integer("kinswathe.BellringerAbilityCooldown", 120);
    public static final RuntimeSetting<Integer> KINSWATHE_BELLRINGER_ABILITY_PRICE =
            integer("kinswathe.BellringerAbilityPrice", 200);
    public static final RuntimeSetting<Integer> KINSWATHE_BODYMAKER_ABILITY_COOLDOWN =
            integer("kinswathe.BodymakerAbilityCooldown", 90);
    public static final RuntimeSetting<Boolean> KINSWATHE_BODYMAKER_ABILITY_FAKE_ROLE =
            bool("kinswathe.BodymakerAbilityFakeRole", true);
    public static final RuntimeSetting<Integer> KINSWATHE_CLEANER_ABILITY_COOLDOWN =
            integer("kinswathe.CleanerAbilityCooldown", 150);
    public static final RuntimeSetting<Integer> KINSWATHE_CLEANER_ABILITY_PRICE =
            integer("kinswathe.CleanerAbilityPrice", 200);
    public static final RuntimeSetting<Boolean> KINSWATHE_CONDUCTOR_INSTINCT_MODIFY =
            bool("kinswathe.ConductorInstinctModify", false);
    public static final RuntimeSetting<Integer> KINSWATHE_COOK_PAN_PRICE =
            integer("kinswathe.CookPanPrice", 250);
    public static final RuntimeSetting<Boolean> KINSWATHE_CORONER_INSTINCT_MODIFY =
            bool("kinswathe.CoronerInstinctModify", false);
    public static final RuntimeSetting<Integer> KINSWATHE_DETECTIVE_ABILITY_COOLDOWN =
            integer("kinswathe.DetectiveAbilityCooldown", 90);
    public static final RuntimeSetting<Integer> KINSWATHE_DETECTIVE_ABILITY_PRICE =
            integer("kinswathe.DetectiveAbilityPrice", 200);
    public static final RuntimeSetting<Integer> KINSWATHE_DREAMER_INITIAL_ITEM_QUANTITY =
            integer("kinswathe.DreamerInitialItemQuantity", 1);
    public static final RuntimeSetting<Integer> KINSWATHE_DRUGMAKER_BLOWGUN_PRICE =
            integer("kinswathe.DrugmakerBlowgunPrice", 175);
    public static final RuntimeSetting<Integer> KINSWATHE_DRUGMAKER_GET_COINS =
            integer("kinswathe.DrugmakerGetCoins", 50);
    public static final RuntimeSetting<Integer> KINSWATHE_DRUGMAKER_PLAYER_LIMIT =
            integer("kinswathe.DrugmakerPlayerLimit", 10);
    public static final RuntimeSetting<Integer> KINSWATHE_DRUGMAKER_POISON_INJECTOR_PRICE =
            integer("kinswathe.DrugmakerPoisonInjectorPrice", 125);
    public static final RuntimeSetting<Boolean> KINSWATHE_ENABLE_NOELLES_ROLES_MODIFY =
            bool("kinswathe.EnableNoellesRolesModify", false);
    public static final RuntimeSetting<Boolean> KINSWATHE_ENABLE_START_SAFE_TIME =
            bool("kinswathe.EnableStartSafeTime", false);
    public static final RuntimeSetting<Boolean> KINSWATHE_ENABLE_WATHE_MODIFY =
            bool("kinswathe.EnableWatheModify", false);
    public static final RuntimeSetting<Boolean> KINSWATHE_HACKER_GENERATE_WITH_MIMIC =
            bool("kinswathe.HackerGenerateWithMimic", false);
    public static final RuntimeSetting<Integer> KINSWATHE_HACKER_HACKING_TIME =
            integer("kinswathe.HackerHackingTime", 30);
    public static final RuntimeSetting<Boolean> KINSWATHE_HACKER_HAS_SHOP =
            bool("kinswathe.HackerHasShop", true);
    public static final RuntimeSetting<Integer> KINSWATHE_HACKER_PLAYER_LIMIT =
            integer("kinswathe.HackerPlayerLimit", 10);
    public static final RuntimeSetting<Integer> KINSWATHE_HUNTER_ABILITY_COOLDOWN =
            integer("kinswathe.HunterAbilityCooldown", 120);
    public static final RuntimeSetting<Integer> KINSWATHE_HUNTER_ABILITY_PRICE =
            integer("kinswathe.HunterAbilityPrice", 200);
    public static final RuntimeSetting<Integer> KINSWATHE_INCREASE_MONEY_WHEN_KILL =
            integer("kinswathe.IncreaseMoneyWhenKill", 100);
    public static final RuntimeSetting<Integer> KINSWATHE_INITIAL_CIVILIAN_INCOME =
            integer("kinswathe.InitialCivilianIncome", 0);
    public static final RuntimeSetting<Integer> KINSWATHE_INITIAL_KILLER_INCOME =
            integer("kinswathe.InitialKillerIncome", 100);
    public static final RuntimeSetting<Integer> KINSWATHE_INITIAL_NEUTRAL_INCOME =
            integer("kinswathe.InitialNeutralIncome", 0);
    public static final RuntimeSetting<Integer> KINSWATHE_JUDGE_ABILITY_COOLDOWN =
            integer("kinswathe.JudgeAbilityCooldown", 180);
    public static final RuntimeSetting<Integer> KINSWATHE_JUDGE_ABILITY_GLOWING =
            integer("kinswathe.JudgeAbilityGlowing", 90);
    public static final RuntimeSetting<Integer> KINSWATHE_JUDGE_ABILITY_PRICE =
            integer("kinswathe.JudgeAbilityPrice", 300);
    public static final RuntimeSetting<Integer> KINSWATHE_KIDNAPPER_KNOCKOUT_DRUG_PRICE =
            integer("kinswathe.KidnapperKnockoutDrugPrice", 75);
    public static final RuntimeSetting<Integer> KINSWATHE_LICENSED_VILLAIN_PLAYER_LIMIT =
            integer("kinswathe.LicensedVillainPlayerLimit", 10);
    public static final RuntimeSetting<Integer> KINSWATHE_LICENSED_VILLAIN_REVOLVER_PRICE =
            integer("kinswathe.LicensedVillainRevolverPrice", 300);
    public static final RuntimeSetting<Integer> KINSWATHE_PHYSICIAN_PILL_PRICE =
            integer("kinswathe.PhysicianPillPrice", 300);
    public static final RuntimeSetting<Boolean> KINSWATHE_PREVENT_KILLER_DROP_REVOLVER =
            bool("kinswathe.PreventKillerDropRevolver", false);
    public static final RuntimeSetting<Integer> KINSWATHE_ROBOT_ABILITY_COOLDOWN =
            integer("kinswathe.RobotAbilityCooldown", 90);
    public static final RuntimeSetting<Integer> KINSWATHE_ROBOT_ABILITY_DURATION =
            integer("kinswathe.RobotAbilityDuration", 10);
    public static final RuntimeSetting<Integer> KINSWATHE_STARTING_COOLDOWN =
            integer("kinswathe.StartingCooldown", 30);

    public static final FileSetting<Boolean> KINSWATHE_PHYSICIAN_SELF_HEAL = new FileSetting<>(
            bool("kinswathe.PhysicianSelfHeal", true), "physicianSelfHeal");
    private static boolean physicianSelfHeal = KINSWATHE_PHYSICIAN_SELF_HEAL.fileDefault();

    public static final FileSetting<Boolean> KINSWATHE_DISABLE_PHYSICIAN_DEATH_REASON = new FileSetting<>(
            bool("kinswathe.DisablePhysicianDeathReason", false), "disablePhysicianDeathReason");
    private static boolean disablePhysicianDeathReason = KINSWATHE_DISABLE_PHYSICIAN_DEATH_REASON.fileDefault();

    /**
     * <h1>Noelle's Roles
     */
    public static final RuntimeSetting<Boolean> NOELLESROLES_ALLOW_CIVILLIAN_GUESSERS =
            bool("noellesroles.allowCivillianGuessers", false);
    public static final RuntimeSetting<Integer> NOELLESROLES_DEFENSE_MAXIMUM_TIME =
            integer("noellesroles.defenseMaximumTime", -1);
    public static final RuntimeSetting<Boolean> NOELLESROLES_EXECUTION_CAN_PICK_UP_GUN =
            bool("noellesroles.executionCanPickUpGun", true);
    public static final RuntimeSetting<Integer> NOELLESROLES_GENERAL_COOLDOWN_TICKS =
            integer("noellesroles.generalCooldownTicks", 600);
    public static final RuntimeSetting<Boolean> NOELLESROLES_GUESSER_CAN_USE_INSTINCT =
            bool("noellesroles.guesserCanUseInstinct", true);
    public static final RuntimeSetting<String> NOELLESROLES_GUESSER_DIES_AFTER_INCORRECT_GUESS =
            string("noellesroles.guesserDiesAfterIncorrectGuess", "death");
    public static final RuntimeSetting<Integer> NOELLESROLES_INFECTED_COUGH_CHANCE =
            integer("noellesroles.infectedCoughChance", 5);
    public static final RuntimeSetting<Integer> NOELLESROLES_INFECTED_KILL_TIME =
            integer("noellesroles.infectedKillTime", 1100);
    public static final RuntimeSetting<Boolean> NOELLESROLES_INSANE_PLAYERS_SEE_MORPHS =
            bool("noellesroles.insanePlayersSeeMorphs", false);
    public static final RuntimeSetting<Integer> NOELLESROLES_INTROVERT_DISABLE_RANGE =
            integer("noellesroles.introvertDisableRange", 20);
    public static final RuntimeSetting<Integer> NOELLESROLES_MAXIMUM_DEFENSE_VIALS =
            integer("noellesroles.maximumDefenseVials", 1);
    public static final RuntimeSetting<Integer> NOELLESROLES_PLAYER_COUNT_TO_MAKE_CONDUCTER_KEY_VISIBLE =
            integer("noellesroles.playerCountToMakeConducterKeyVisible", 10);
    public static final RuntimeSetting<Boolean> NOELLESROLES_RECONS_SEE_NAMES =
            bool("noellesroles.reconsSeeNames", false);
    public static final RuntimeSetting<Boolean> NOELLESROLES_SHITPOST_ROLES =
            bool("noellesroles.shitpostRoles", false);
    public static final RuntimeSetting<Boolean> NOELLESROLES_TRAPPER_SEES_NAMES =
            bool("noellesroles.trapperSeesNames", false);
    public static final RuntimeSetting<Boolean> NOELLESROLES_VOODOO_NON_KILLER_DEATHS =
            bool("noellesroles.voodooNonKillerDeaths", false);
    public static final RuntimeSetting<Boolean> NOELLESROLES_VOODOO_SHOT_LIKE_EVIL =
            bool("noellesroles.voodooShotLikeEvil", true);

    public static final FileSetting<Integer> NOELLESROLES_ROLE_MINE_PRICE = new FileSetting<>(
            integer("noellesroles.roleMinePrice", 100), "roleMinePrice");
    private static int roleMinePrice = NOELLESROLES_ROLE_MINE_PRICE.fileDefault();

    public static final FileSetting<Integer> NOELLESROLES_DEFENSE_VIAL_PRICE = new FileSetting<>(
            integer("noellesroles.defenseVialPrice", 200), "defenseVialPrice");
    private static int defenseVialPrice = NOELLESROLES_DEFENSE_VIAL_PRICE.fileDefault();

    public static final FileSetting<Integer> NOELLESROLES_DELUSION_VIAL_PRICE = new FileSetting<>(
            integer("noellesroles.delusionVialPrice", 30), "delusionVialPrice");
    private static int delusionVialPrice = NOELLESROLES_DELUSION_VIAL_PRICE.fileDefault();

    /**
     * <h1>Starry Express
     */
    public static final RuntimeSetting<Boolean> STAREXPRESS_ABILITY_AFFECTS_MOVEMENT_SPEED =
            bool("starexpress.abilityAffectsMovementSpeed", true);
    public static final RuntimeSetting<Integer> STAREXPRESS_ABILITY_COOLDOWN =
            integer("starexpress.abilityCooldown", 90);
    public static final RuntimeSetting<Integer> STAREXPRESS_ABILITY_DURATION =
            integer("starexpress.abilityDuration", 15);
    public static final RuntimeSetting<Float> STAREXPRESS_ABILITY_SPRINT_SPEED =
            decimal("starexpress.abilitySprintSpeed", 0.15f);
    public static final RuntimeSetting<Float> STAREXPRESS_ABILITY_WALK_SPEED =
            decimal("starexpress.abilityWalkSpeed", 0.12f);
    public static final RuntimeSetting<Integer> STAREXPRESS_ARMOR_CHANCE =
            integer("starexpress.armorChance", 1);
    public static final RuntimeSetting<Integer> STAREXPRESS_DISPLAY_SILENCED_TIP_DELAY =
            integer("starexpress.displaySilencedTipDelay", 120);
    public static final RuntimeSetting<Integer> STAREXPRESS_INSTINCT_CHANCE =
            integer("starexpress.instinctChance", 1);
    public static final RuntimeSetting<Integer> STAREXPRESS_INSTINCT_DURATION =
            integer("starexpress.instinctDuration", 3);
    public static final RuntimeSetting<Boolean> STAREXPRESS_KILL_IF_CHECKED_AT_ZERO =
            bool("starexpress.killIfCheckedAtZero", true);
    public static final RuntimeSetting<Integer> STAREXPRESS_NOTHING_CHANCE =
            integer("starexpress.nothingChance", 3);
    public static final RuntimeSetting<Integer> STAREXPRESS_POISON_CHANCE =
            integer("starexpress.poisonChance", 1);
    public static final RuntimeSetting<Integer> STAREXPRESS_SUFFOCATION_TIME =
            integer("starexpress.suffocationTime", 60);
    public static final RuntimeSetting<Integer> STAREXPRESS_TAPE_TEAR_CHECK_COUNT =
            integer("starexpress.tapeTearCheckCount", 5);
    public static final RuntimeSetting<Float> STAREXPRESS_TAPE_TEAR_MOOD_CHANGE =
            decimal("starexpress.tapeTearMoodChange", 0.1f);
    public static final RuntimeSetting<Integer> STAREXPRESS_TASK_COOLDOWN_REDUCTION =
            integer("starexpress.taskCooldownReduction", 5);
    public static final RuntimeSetting<Boolean> STAREXPRESS_TASK_REDUCES_COOLDOWN =
            bool("starexpress.taskReducesCooldown", true);

    public static final FileSetting<Integer> STAREXPRESS_TAPE_PRICE = new FileSetting<>(
            integer("starexpress.tape.price", 75), "tapePrice");
    private static int tapePrice = STAREXPRESS_TAPE_PRICE.fileDefault();

    public static final FileSetting<Integer> STAREXPRESS_TAPE_COOLDOWN = new FileSetting<>(
            integer("starexpress.tapeCooldown", 20), "tapeCooldown");
    private static int tapeCooldown = STAREXPRESS_TAPE_COOLDOWN.fileDefault();

    /**
     * <h1>Stupid Express
     */
    public static final FileSetting<Boolean> STUPIDEXPRESS_AMNESIAC_KEEPS_GAME_GOING = new FileSetting<>(
            bool("stupidexpress.amnesiacKeepsGameGoing", true), "amnesiacKeepsGameGoing");
    private static boolean amnesiacKeepsGameGoing = STUPIDEXPRESS_AMNESIAC_KEEPS_GAME_GOING.fileDefault();

    public static final FileSetting<Integer> STUPIDEXPRESS_JERRY_CAN_COOLDOWN = new FileSetting<>(
            integer("stupidexpress.jerryCan.cooldown", 0), "jerryCanCooldown");
    private static int jerryCanCooldown = STUPIDEXPRESS_JERRY_CAN_COOLDOWN.fileDefault();

    public static final FileSetting<Integer> STUPIDEXPRESS_LIGHTER_COOLDOWN = new FileSetting<>(
            integer("stupidexpress.lighter.cooldown", 0), "lighterCooldown");
    private static int lighterCooldown = STUPIDEXPRESS_LIGHTER_COOLDOWN.fileDefault();

    public static final RuntimeSetting<Boolean> STUPIDEXPRESS_AMNESIAC_GLOWS_DIFFERENTLY =
            bool("stupidexpress.amnesiacGlowsDifferently", false);
    public static final RuntimeSetting<Boolean> STUPIDEXPRESS_ARSONIST_KEEPS_GAME_GOING =
            bool("stupidexpress.arsonistKeepsGameGoing", true);
    public static final RuntimeSetting<Boolean> STUPIDEXPRESS_BODIES_GLOW_TO_AMNESIAC =
            bool("stupidexpress.bodiesGlowToAmnesiac", true);
    public static final RuntimeSetting<Boolean> STUPIDEXPRESS_LOVERS_GLOW_TO_EACHOTHER =
            bool("stupidexpress.loversGlowToEachother", true);
    public static final RuntimeSetting<Boolean> STUPIDEXPRESS_LOVERS_KNOW_IMMEDIATELY =
            bool("stupidexpress.loversKnowImmediately", true);
    public static final RuntimeSetting<Boolean> STUPIDEXPRESS_LOVERS_WIN_WITH_CIVILIANS =
            bool("stupidexpress.loversWinWithCivilians", true);
    public static final RuntimeSetting<Boolean> STUPIDEXPRESS_LOVERS_WIN_WITH_KILLERS =
            bool("stupidexpress.loversWinWithKillers", false);
    public static final RuntimeSetting<Boolean> STUPIDEXPRESS_NECROMANCER_HAS_SHOP =
            bool("stupidexpress.necromancerHasShop", false);

    public record WorldSetting<T>(RuntimeSetting<T> runtime,
                                  FileSetting<T> file,
                                  Function<WatheExtendedWorldComponent, T> reader,
                                  BiConsumer<WatheExtendedWorldComponent, T> writer) {
        private WorldSetting(FileSetting<T> file, Function<WatheExtendedWorldComponent, T> reader, BiConsumer<WatheExtendedWorldComponent, T> writer) {
            this(file.runtime(), file, reader, writer);
        }

        public SettingKey<T> key() {
            return runtime.key();
        }

        public T fallback() {
            return runtime.fallback();
        }

        public T clientValue() {
            return runtime.get();
        }

        public T defaultValue() {
            return file == null ? fallback() : file.fileDefault();
        }

        public T initialValue(World world) {
            return file != null && world instanceof ServerWorld ? file.serverValue() : fallback();
        }

        public T value(World world) {
            return reader.apply(WatheExtendedWorldComponent.KEY.get(world));
        }

        public void set(World world, T value) {
            writer.accept(WatheExtendedWorldComponent.KEY.get(world), value);
        }

        public void register(boolean gameplay) {
            ConfigSchema.bind(runtime, gameplay, world -> {
                if (file == null) return value(world);
                try {
                    return value(world);
                } catch (RuntimeException unavailable) {
                    return fallback();
                }
            }, this::set);
        }
    }

    public record FileSetting<T>(RuntimeSetting<T> runtime, String field, T fileDefault) {
        private FileSetting(RuntimeSetting<T> runtime, String field) {
            this(runtime, field, runtime.fallback());
        }

        public SettingKey<T> key() {
            return runtime.key();
        }

        public T fallback() {
            return runtime.fallback();
        }

        public T clientValue() {
            return runtime.get();
        }

        public T serverValue() {
            return runtime.key().cast(CONFIG.get(field));
        }

        public void save(T value) {
            if (!CONFIG.set(field, value)) throw new IllegalArgumentException("Invalid value for " + field);
        }
    }

    public static float guidebookAdaptivePenalty() {
        return ADAPTIVE_PENALTY_REDUCTION.runtime().get(0.25f);
    }

    public static int abilityCleanerPlayerLimit() {
        return CLEANER_PLAYER_LIMIT.runtime().get(0);
    }

    public static int abilityDisableDelay() {
        return MOOD_DEPRESSED_ABILITY_DISABLE_TIME.runtime().get(MOOD_DEPRESSED_ABILITY_DISABLE_TIME.fileDefault());
    }

    public static int tooltipPillCooldown() {
        return PILL_COOLDOWN.runtime().get(120);
    }

    public static boolean bodymakerFakeRoleEnabled() {
        return AddonSources.BODYMAKER.read(null, Boolean.class, KINSWATHE_BODYMAKER_ABILITY_FAKE_ROLE.fallback());
    }

    public static void registerAddons() {
        AddonConfig.register();
    }

    public static List<String> disabledRolesOnServer() {
        return AddonSources.members(HML_DISABLED_ROLES, AddonSources.DISABLED_ROLES);
    }

    public static List<String> disabledModifiersOnServer() {
        return AddonSources.members(HML_DISABLED_MODIFIERS, AddonSources.DISABLED_MODIFIERS);
    }

    public static void applyTapeCooldown() {
        if (AddonSources.TAPE.available(null, Integer.class)) AddonSources.TAPE.write(null, Integer.class, STAREXPRESS_TAPE_COOLDOWN.serverValue());
    }

    public record CommandOption<T>(SettingKey<T> key, String commandPrefix, T fallback, Function<World, T> reader) {
        public T value(World world) {
            if (world == null) return fallback;
            try {
                return reader.apply(world);
            } catch (RuntimeException unavailable) {
                return fallback;
            }
        }
    }

    public static final PlayerSetting<String> PRONOUNS = new PlayerSetting<>(SettingKey.of("player.pronouns", String.class), "", PronounsManager::get, PronounsManager::set);

    public static final class PlayerSetting<T> {
        private final SettingKey<T> key;
        private final T defaultValue;
        private final Function<UUID, T> serverReader;
        private final BiConsumer<UUID, T> serverWriter;
        private Function<UUID, T> clientReader;

        private PlayerSetting(SettingKey<T> key, T defaultValue, Function<UUID, T> read, BiConsumer<UUID, T> write) {
            this.key = key;
            this.defaultValue = defaultValue;
            this.serverReader = read;
            this.serverWriter = write;
        }

        public SettingKey<T> key() {
            return key;
        }

        public T defaultValue() {
            return defaultValue;
        }

        public T serverValue(UUID player) {
            return serverReader.apply(player);
        }

        public T clientValue(UUID player) {
            return clientReader == null ? defaultValue : clientReader.apply(player);
        }

        public void save(UUID player, T value) {
            serverWriter.accept(player, value);
        }

        public void bindClient(Function<UUID, T> reader) {
            clientReader = reader;
        }
    }

    public static final String RTP_PREFIX = "command.rtp.";

    public static SettingKey<String> teleportSlotKey(int slot) {
        return commandWireKey(RTP_PREFIX + slot);
    }

    public static SettingKey<String> commandWireKey(String id) {
        return SettingKey.of(id, String.class);
    }

    public static final Box DEFAULT_LOBBY_AREA = new Box(-1424, -50, -512, -753, 50, -225);
    public static final Box DEFAULT_PLAY_AREA = new Box(-140, 118, -550.5, 230, 200, -520.5);
    public static final Vec3i DEFAULT_PLAY_AREA_OFFSET = new Vec3i(963, 121, -175);
    public static final Box DEFAULT_READY_AREA = new Box(-1017, -1, -363.75, -813, 3, -357.25);
    public static final Box DEFAULT_RESET_TEMPLATE_AREA = new Box(-57, 64, -531, 177, 74, -541);
    public static final Vec3i DEFAULT_RESET_PASTE_OFFSET = new Vec3i(0, 55, 0);
    public static final PosWithOrientation DEFAULT_SPAWN_POSITION = new PosWithOrientation(new Vec3d(-872.5, 0, -323), 90f, 0f);
    public static final PosWithOrientation DEFAULT_SPECTATOR_SPAWN_POSITION = new PosWithOrientation(new Vec3d(-68, 133, -535.5), -90f, 15f);
    public static final PosWithOrientation DEFAULT_READY_AREA_SPAWN_POS = new PosWithOrientation(new Vec3d(-999.5, 1.0, -360.5), -90f, 0f);

    public static final CommandOption<Integer> COMMAND_AUTO_START = new CommandOption<>(SettingKey.of("command.autoStart", Integer.class),
            "wathe:gameSettings set autoStart ", 0, world -> AutoStartComponent.KEY.get(world).startTime / 20);
    public static final CommandOption<Integer> COMMAND_BACKFIRE = new CommandOption<>(SettingKey.of("command.backfire", Integer.class),
            "wathe:gameSettings set backfireChancePerInnocentKill ", 20, world -> Math.round(GameWorldComponent.KEY.get(world).getBackfireChancePerInnocentKill() * 100));
    public static final CommandOption<Integer> COMMAND_KILLER_DIVIDEND = new CommandOption<>(SettingKey.of("command.killerDividend", Integer.class),
            "wathe:gameSettings set roleDividend killer ", 5, world -> GameWorldComponent.KEY.get(world).getKillerDividend());
    public static final CommandOption<Integer> COMMAND_VIGILANTE_DIVIDEND = new CommandOption<>(SettingKey.of("command.vigilanteDividend", Integer.class),
            "wathe:gameSettings set roleDividend vigilante ", 5, world -> GameWorldComponent.KEY.get(world).getVigilanteDividend());
    public static final CommandOption<String> COMMAND_LOBBY_AREA = new CommandOption<>(SettingKey.of("command.lobbyArea", String.class),
            "wathe:mapVariables set lobbyArea ", CommandSettings.box(DEFAULT_LOBBY_AREA), world -> CommandSettings.box(MapVariables.getLobbyArea(world)));
    public static final CommandOption<String> COMMAND_PLAY_AREA = new CommandOption<>(SettingKey.of("command.playArea", String.class),
            "wathe:mapVariables set playArea ", CommandSettings.box(DEFAULT_PLAY_AREA), world -> CommandSettings.box(MapVariables.getPlayArea(world)));
    public static final CommandOption<String> COMMAND_PLAY_AREA_OFFSET = new CommandOption<>(SettingKey.of("command.playAreaOffset", String.class),
            "wathe:mapVariables set playAreaOffset ", CommandSettings.vec(DEFAULT_PLAY_AREA_OFFSET), world -> CommandSettings.vec(MapVariables.getPlayAreaOffset(world)));
    public static final CommandOption<String> COMMAND_READY_AREA = new CommandOption<>(SettingKey.of("command.readyArea", String.class),
            "wathe:mapVariables set readyArea ", CommandSettings.box(DEFAULT_READY_AREA), world -> CommandSettings.box(MapVariables.getReadyArea(world)));
    public static final CommandOption<String> COMMAND_RESET_TEMPLATE_AREA = new CommandOption<>(SettingKey.of("command.resetTemplateArea", String.class),
            "wathe:mapVariables set resetTemplateArea ", CommandSettings.box(DEFAULT_RESET_TEMPLATE_AREA), world -> CommandSettings.box(MapVariables.getResetTemplateArea(world)));
    public static final CommandOption<String> COMMAND_RESET_PASTE_OFFSET = new CommandOption<>(SettingKey.of("command.resetPasteOffset", String.class),
            "wathe:mapVariables set resetPasteOffset ", CommandSettings.vec(DEFAULT_RESET_PASTE_OFFSET), world -> CommandSettings.vec(MapVariables.getResetPasteOffset(world)));
    public static final CommandOption<String> COMMAND_SPAWN_POSITION = new CommandOption<>(SettingKey.of("command.spawnPosition", String.class),
            "wathe:mapVariables set spawnPosition ", CommandSettings.pos(DEFAULT_SPAWN_POSITION), world -> CommandSettings.pos(MapVariables.getSpawnPosition(world)));
    public static final CommandOption<String> COMMAND_READY_AREA_SPAWN_POSITION = new CommandOption<>(SettingKey.of("command.readyAreaSpawnPosition", String.class),
            "wathe:mapVariables set readyAreaSpawnPosition ", CommandSettings.pos(DEFAULT_READY_AREA_SPAWN_POS), world -> CommandSettings.pos(MapVariables.getReadyAreaSpawnPosition(world)));
    public static final CommandOption<String> COMMAND_SPECTATOR_SPAWN_POSITION = new CommandOption<>(SettingKey.of("command.spectatorSpawnPosition", String.class),
            "wathe:mapVariables set spectatorSpawnPosition ", CommandSettings.pos(DEFAULT_SPECTATOR_SPAWN_POSITION), world -> CommandSettings.pos(MapVariables.getSpectatorSpawnPosition(world)));

    public static final Map<String, CommandOption<?>> COMMAND_OPTIONS = Stream.of(
            COMMAND_AUTO_START,
            COMMAND_BACKFIRE,
            COMMAND_KILLER_DIVIDEND,
            COMMAND_VIGILANTE_DIVIDEND,
            COMMAND_LOBBY_AREA,
            COMMAND_PLAY_AREA,
            COMMAND_PLAY_AREA_OFFSET,
            COMMAND_READY_AREA,
            COMMAND_RESET_TEMPLATE_AREA,
            COMMAND_RESET_PASTE_OFFSET,
            COMMAND_SPAWN_POSITION,
            COMMAND_READY_AREA_SPAWN_POSITION,
            COMMAND_SPECTATOR_SPAWN_POSITION
    ).collect(java.util.stream.Collectors.toUnmodifiableMap(option -> option.key().id(), option -> option));

    public static final Map<String, Boolean> ROLEPLAY_ITEM_DEFAULTS = createRoleplayItemDefaults();

    public static int getSecretMurderRoundChance(World world) {
        if (world == null) return SECRET_MURDER_CHANCE.fallback();

        try {
            return Math.clamp(Math.round(GameWorldComponent.KEY.get(world).getSecretMurderRoundChance() * 100), 0, 100);
        } catch (Throwable t) {
            return SECRET_MURDER_CHANCE.fallback();
        }
    }

    private static Map<String, Boolean> roleplayItems = new LinkedHashMap<>(ROLEPLAY_ITEM_DEFAULTS);
    private static Map<String, Boolean> audibleAbilityCues = new LinkedHashMap<>();
    private static Map<String, Float> roleChances = new LinkedHashMap<>();
    private static Map<String, Float> modifierChances = new LinkedHashMap<>();

    public static void load() {
        CONFIG.load();
    }

    public static void save() {
        CONFIG.save();
    }

    public static void setAbilityCueEnabled(Identifier role, boolean enabled) {
        audibleAbilityCues.put(role.toString(), enabled);
        save();
    }

    public static void setRoleplayItemEnabled(String id, boolean value) {
        roleplayItems.put(id, value);
        save();
    }

    public static void setRoleChance(String id, float value) {
        roleChances.put(id, value);
        save();
    }

    public static void setModifierChance(String id, float value) {
        modifierChances.put(id, value);
        save();
    }

    public static boolean hasRoleChance(String id) {
        return roleChances.containsKey(id);
    }

    public static float serverRoleChance(String id) {
        return roleChances.getOrDefault(id, roleChance(id).fallback());
    }

    public static float serverModifierChance(String id) {
        return modifierChances.getOrDefault(id, modifierChance(id).fallback());
    }

    public static boolean roleplayItemEnabled(String id) {
        return roleplayItems.getOrDefault(id, roleplayItem(id).fallback());
    }

    public static boolean abilityCueEnabled(Identifier role) {
        return audibleAbilityCues.getOrDefault(role.toString(), audibleAbilityCue(role).fallback());
    }

    private static Map<String, Boolean> createRoleplayItemDefaults() {
        var defaults = new LinkedHashMap<String, Boolean>();
        for (String id : List.of(
                "cigar",
                "cigarette",
                "highball",
                "coal_coke",
                "flow_dust",
                "charge_dust",
                "pocket_watch",
                "tmotl",
                "trhm",
                "asis",
                "tmrm",
                "tm",
                "tmotyr")
        ) {
            defaults.put(id, false);
        }
        return Collections.unmodifiableMap(defaults);
    }

    private WatheExtendedServerConfig() {
    }

    public static final String ROLE_ENABLED_PREFIX = "role.enabled.";
    public static final String MODIFIER_ENABLED_PREFIX = "modifier.enabled.";

    public static Optional<Text> unavailableAddonReason(String id, Collection<String> unavailable) {
        String source = id;
        if (id.startsWith(ROLE_ENABLED_PREFIX)) source = HML_DISABLED_ROLES.key().id();
        if (id.startsWith(MODIFIER_ENABLED_PREFIX)) source = HML_DISABLED_MODIFIERS.key().id();
        return unavailable.contains(source) ? Optional.of(Text.translatable("gui.watheextended.config.text.unavailable")) : Optional.empty();
    }

    public static boolean isMembershipKey(String id) {
        return id.startsWith(ROLE_ENABLED_PREFIX) || id.startsWith(MODIFIER_ENABLED_PREFIX);
    }

    public static SettingKey<Boolean> roleEnabledKey(String id) {
        return SettingKey.of(ROLE_ENABLED_PREFIX + id, Boolean.class);
    }

    public static RuntimeSetting<Float> roleChance(String id) {
        return decimal("watheextended.roleChance." + id, 1.0f);
    }

    public static SettingKey<Boolean> modifierEnabledKey(String id) {
        return SettingKey.of(MODIFIER_ENABLED_PREFIX + id, Boolean.class);
    }

    public static RuntimeSetting<Float> modifierChance(String id) {
        return decimal("watheextended.modifierChance." + id, 1.0f);
    }

    public static RuntimeSetting<Boolean> audibleAbilityCue(Identifier role) {
        return bool("watheextended.audibleAbilityCues." + role, true);
    }

    public static RuntimeSetting<Boolean> roleplayItem(String id) {
        return bool("watheextended.roleplayItems." + id, ROLEPLAY_ITEM_DEFAULTS.getOrDefault(id, false));
    }

    private static RuntimeSetting<Integer> integer(String id, int fallback) {
        return new RuntimeSetting<>(ID, SettingKey.of(id, Integer.class), INTEGER, fallback);
    }

    private static RuntimeSetting<Float> decimal(String id, float fallback) {
        return new RuntimeSetting<>(ID, SettingKey.of(id, Float.class), DECIMAL, fallback);
    }

    private static RuntimeSetting<String> string(String id, String fallback) {
        return new RuntimeSetting<>(ID, SettingKey.of(id, String.class), Codec.STRING, fallback);
    }

    private static RuntimeSetting<Boolean> bool(String id, boolean fallback) {
        return new RuntimeSetting<>(ID, SettingKey.of(id, Boolean.class), BOOLEAN, fallback);
    }

    @SuppressWarnings("unchecked")
    private static RuntimeSetting<List<String>> list(String id) {
        Class<List<String>> type = (Class<List<String>>) (Class<?>) List.class;
        return new RuntimeSetting<>(ID, SettingKey.of(id, type, List::copyOf), Codec.STRING.listOf(), List.of());
    }
}
