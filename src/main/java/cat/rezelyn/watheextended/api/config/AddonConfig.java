package cat.rezelyn.watheextended.api.config;

import cat.rezelyn.watheextended.network.config.ConfigSchema;
import cat.rezelyn.watheextended.network.ServerNetworking.isLoaded;

import static cat.rezelyn.watheextended.api.config.AddonSources.*;
import static cat.rezelyn.watheextended.WatheExtendedServerConfig.*;

/**
 * Registers catalogued settings backed by supported addons
 */
public final class AddonConfig {

    private AddonConfig() {
    }

    public static void register() {
        ConfigSchema.membership(HML_DISABLED_ROLES, DISABLED_ROLES);
        ConfigSchema.membership(HML_DISABLED_MODIFIERS, DISABLED_MODIFIERS);
        AddonOption.register(HML_MODIFIER_MAXIMUM, HML.field("modifierMaximum"));
        AddonOption.register(HML_MODIFIER_MULTIPLIER, HML.field("modifierMultiplier"));

        if (isLoaded.KinsWathe) registerKinsWathe();
        if (isLoaded.NoellesRoles) registerNoellesRoles();
        if (isLoaded.StarExpress) registerStarExpress();
        if (isLoaded.StupidExpress) registerStupidExpress();
    }

    private static void registerKinsWathe() {
        AddonOption.register(KINSWATHE_ENABLE_START_SAFE_TIME, kinsWatheWorld("EnableStartSafeTime"));
        AddonOption.register(KINSWATHE_STARTING_COOLDOWN, kinsWatheWorld("StartingCooldown"));
        AddonOption.register(KINSWATHE_ENABLE_WATHE_MODIFY, KINS_WATHE.field("EnableWatheModify"));
        AddonOption.register(KINSWATHE_ENABLE_NOELLES_ROLES_MODIFY, kinsWatheWorld("EnableNoellesRolesModify"));
        AddonOption.register(KINSWATHE_CONDUCTOR_INSTINCT_MODIFY, kinsWatheWorld("ConductorInstinctModify"));
        AddonOption.register(KINSWATHE_CORONER_INSTINCT_MODIFY, kinsWatheWorld("CoronerInstinctModify"));
        AddonOption.register(KINSWATHE_BELLRINGER_ABILITY_PRICE, kinsWatheWorld("BellringerAbilityPrice"));
        AddonOption.register(KINSWATHE_PREVENT_KILLER_DROP_REVOLVER, KINS_WATHE.field("PreventKillerDropRevolver"));
        AddonOption.register(KINSWATHE_INITIAL_CIVILIAN_INCOME, KINS_WATHE.field("InitialCivilianIncome"));
        AddonOption.register(KINSWATHE_INITIAL_NEUTRAL_INCOME, KINS_WATHE.field("InitialNeutralIncome"));
        AddonOption.register(KINSWATHE_INITIAL_KILLER_INCOME, KINS_WATHE.field("InitialKillerIncome"));
        AddonOption.register(KINSWATHE_INCREASE_MONEY_WHEN_KILL, KINS_WATHE.field("IncreaseMoneyWhenKill"));
        AddonOption.register(KINSWATHE_BELLRINGER_ABILITY_COOLDOWN, KINS_WATHE.field("BellringerAbilityCooldown"));
        AddonOption.register(KINSWATHE_BODYMAKER_ABILITY_COOLDOWN, KINS_WATHE.field("BodymakerAbilityCooldown"));
        AddonOption.register(KINSWATHE_BODYMAKER_ABILITY_FAKE_ROLE, kinsWatheWorld(BODYMAKER_FIELD));
        AddonOption.register(KINSWATHE_CLEANER_ABILITY_PRICE, kinsWatheWorld("CleanerAbilityPrice"));
        AddonOption.register(KINSWATHE_CLEANER_ABILITY_COOLDOWN, KINS_WATHE.field("CleanerAbilityCooldown"));
        AddonOption.register(KINSWATHE_COOK_PAN_PRICE, kinsWatheWorld("CookPanPrice"));
        AddonOption.register(KINSWATHE_DETECTIVE_ABILITY_PRICE, kinsWatheWorld("DetectiveAbilityPrice"));
        AddonOption.register(KINSWATHE_DETECTIVE_ABILITY_COOLDOWN, KINS_WATHE.field("DetectiveAbilityCooldown"));
        AddonOption.register(KINSWATHE_DREAMER_INITIAL_ITEM_QUANTITY, KINS_WATHE.field("DreamerInitialItemQuantity"));
        AddonOption.register(KINSWATHE_DRUGMAKER_PLAYER_LIMIT, KINS_WATHE.field("DrugmakerPlayerLimit"));
        AddonOption.register(KINSWATHE_DRUGMAKER_GET_COINS, kinsWatheWorld("DrugmakerGetCoins"));
        AddonOption.register(KINSWATHE_DRUGMAKER_POISON_INJECTOR_PRICE, kinsWatheWorld("DrugmakerPoisonInjectorPrice"));
        AddonOption.register(KINSWATHE_DRUGMAKER_BLOWGUN_PRICE, kinsWatheWorld("DrugmakerBlowgunPrice"));
        AddonOption.register(KINSWATHE_KIDNAPPER_KNOCKOUT_DRUG_PRICE, kinsWatheWorld("KidnapperKnockoutDrugPrice"));
        AddonOption.register(KINSWATHE_HACKER_PLAYER_LIMIT, KINS_WATHE.field("HackerPlayerLimit"));
        AddonOption.register(KINSWATHE_HACKER_HACKING_TIME, KINS_WATHE.field("HackerHackingTime"));
        AddonOption.register(KINSWATHE_HACKER_GENERATE_WITH_MIMIC, KINS_WATHE.field("HackerGenerateWithMimic"));
        AddonOption.register(KINSWATHE_HACKER_HAS_SHOP, KINS_WATHE.field("HackerHasShop"));
        AddonOption.register(KINSWATHE_HUNTER_ABILITY_PRICE, kinsWatheWorld("HunterAbilityPrice"));
        AddonOption.register(KINSWATHE_HUNTER_ABILITY_COOLDOWN, KINS_WATHE.field("HunterAbilityCooldown"));
        AddonOption.register(KINSWATHE_JUDGE_ABILITY_PRICE, kinsWatheWorld("JudgeAbilityPrice"));
        AddonOption.register(KINSWATHE_JUDGE_ABILITY_COOLDOWN, KINS_WATHE.field("JudgeAbilityCooldown"));
        AddonOption.register(KINSWATHE_JUDGE_ABILITY_GLOWING, KINS_WATHE.field("JudgeAbilityGlowing"));
        AddonOption.register(KINSWATHE_LICENSED_VILLAIN_PLAYER_LIMIT, KINS_WATHE.field("LicensedVillainPlayerLimit"));
        AddonOption.register(KINSWATHE_LICENSED_VILLAIN_REVOLVER_PRICE, kinsWatheWorld("LicensedVillainRevolverPrice"));
        AddonOption.register(KINSWATHE_PHYSICIAN_PILL_PRICE, kinsWatheWorld("PhysicianPillPrice"));
        AddonOption.register(KINSWATHE_ROBOT_ABILITY_DURATION, KINS_WATHE.field("RobotAbilityDuration"));
        AddonOption.register(KINSWATHE_ROBOT_ABILITY_COOLDOWN, KINS_WATHE.field("RobotAbilityCooldown"));

        ConfigSchema.global(KINSWATHE_PHYSICIAN_SELF_HEAL);
        ConfigSchema.global(KINSWATHE_DISABLE_PHYSICIAN_DEATH_REASON);
    }

    private static void registerNoellesRoles() {
        AddonOption.register(NOELLESROLES_SHITPOST_ROLES, NOELLES_ROLES.field("shitpostRoles"));
        AddonOption.register(NOELLESROLES_GENERAL_COOLDOWN_TICKS, NOELLES_ROLES.field("generalCooldownTicks"));
        AddonOption.register(NOELLESROLES_INSANE_PLAYERS_SEE_MORPHS, NOELLES_ROLES.field("insanePlayersSeeMorphs"));
        AddonOption.register(NOELLESROLES_VOODOO_NON_KILLER_DEATHS, NOELLES_ROLES.field("voodooNonKillerDeaths"));
        AddonOption.register(NOELLESROLES_VOODOO_SHOT_LIKE_EVIL, NOELLES_ROLES.field("voodooShotLikeEvil"));
        AddonOption.register(NOELLESROLES_ALLOW_CIVILLIAN_GUESSERS, NOELLES_ROLES.field("allowCivillianGuessers"));
        AddonOption.register(NOELLESROLES_GUESSER_DIES_AFTER_INCORRECT_GUESS, NOELLES_ROLES.field("guesserDiesAfterIncorrectGuess"));
        AddonOption.register(NOELLESROLES_GUESSER_CAN_USE_INSTINCT, NOELLES_ROLES.field("guesserCanUseInstinct"));
        AddonOption.register(NOELLESROLES_PLAYER_COUNT_TO_MAKE_CONDUCTER_KEY_VISIBLE, NOELLES_ROLES.field("playerCountToMakeConducterKeyVisible"));
        AddonOption.register(NOELLESROLES_MAXIMUM_DEFENSE_VIALS, NOELLES_ROLES.field("maximumDefenseVials"));
        AddonOption.register(NOELLESROLES_DEFENSE_MAXIMUM_TIME, NOELLES_ROLES.field("defenseMaximumTime"));
        AddonOption.register(NOELLESROLES_INTROVERT_DISABLE_RANGE, NOELLES_ROLES.field("introvertDisableRange"));
        AddonOption.register(NOELLESROLES_INFECTED_KILL_TIME, NOELLES_ROLES.field("infectedKillTime"));
        AddonOption.register(NOELLESROLES_INFECTED_COUGH_CHANCE, NOELLES_ROLES.field("infectedCoughChance"));
        AddonOption.register(NOELLESROLES_TRAPPER_SEES_NAMES, NOELLES_ROLES.field("trapperSeesNames"));
        AddonOption.register(NOELLESROLES_RECONS_SEE_NAMES, NOELLES_ROLES.field("reconsSeeNames"));
        AddonOption.register(NOELLESROLES_EXECUTION_CAN_PICK_UP_GUN, NOELLES_ROLES.field("executionCanPickUpGun"));
    }

    private static void registerStarExpress() {
        AddonOption.register(STAREXPRESS_TASK_REDUCES_COOLDOWN, STARRY_EXPRESS.method("starstruckConfig.taskReducesCooldown"));
        AddonOption.register(STAREXPRESS_TASK_COOLDOWN_REDUCTION, STARRY_EXPRESS.method("starstruckConfig.taskCooldownReduction"));
        AddonOption.register(STAREXPRESS_ABILITY_COOLDOWN, STARRY_EXPRESS.method("starstruckConfig.abilityCooldown"));
        AddonOption.register(STAREXPRESS_ABILITY_DURATION, STARRY_EXPRESS.method("starstruckConfig.abilityDuration"));
        AddonOption.register(STAREXPRESS_ABILITY_AFFECTS_MOVEMENT_SPEED, STARRY_EXPRESS.method("starstruckConfig.abilityAffectsMovementSpeed"));
        AddonOption.register(STAREXPRESS_ABILITY_WALK_SPEED, STARRY_EXPRESS.method("starstruckConfig.abilityWalkSpeed"));
        AddonOption.register(STAREXPRESS_ABILITY_SPRINT_SPEED, STARRY_EXPRESS.method("starstruckConfig.abilitySprintSpeed"));
        AddonOption.register(STAREXPRESS_SUFFOCATION_TIME, STARRY_EXPRESS.method("muzzlerConfig.suffocationTime"));
        AddonOption.register(STAREXPRESS_TAPE_TEAR_CHECK_COUNT, STARRY_EXPRESS.method("muzzlerConfig.tapeTearCheckCount"));
        AddonOption.register(STAREXPRESS_TAPE_TEAR_MOOD_CHANGE, STARRY_EXPRESS.method("muzzlerConfig.tapeTearMoodChange"));
        AddonOption.register(STAREXPRESS_KILL_IF_CHECKED_AT_ZERO, STARRY_EXPRESS.method("muzzlerConfig.killIfCheckedAtZero"));
        AddonOption.register(STAREXPRESS_DISPLAY_SILENCED_TIP_DELAY, STARRY_EXPRESS.method("muzzlerConfig.displaySilencedTipDelay"));
        AddonOption.register(STAREXPRESS_NOTHING_CHANCE, STARRY_EXPRESS.method("allergicConfig.nothingChance"));
        AddonOption.register(STAREXPRESS_INSTINCT_CHANCE, STARRY_EXPRESS.method("allergicConfig.instinctChance"));
        AddonOption.register(STAREXPRESS_ARMOR_CHANCE, STARRY_EXPRESS.method("allergicConfig.armorChance"));
        AddonOption.register(STAREXPRESS_POISON_CHANCE, STARRY_EXPRESS.method("allergicConfig.poisonChance"));
        AddonOption.register(STAREXPRESS_INSTINCT_DURATION, STARRY_EXPRESS.method("allergicConfig.instinctDuration"));
    }

    private static void registerStupidExpress() {
        AddonOption.register(STUPIDEXPRESS_NECROMANCER_HAS_SHOP, STUPID_EXPRESS.field("rolesSection.necromancerSection.necromancerHasShop"));
        AddonOption.register(STUPIDEXPRESS_ARSONIST_KEEPS_GAME_GOING, STUPID_EXPRESS.field("rolesSection.arsonistSection.arsonistKeepsGameGoing"));
        AddonOption.register(STUPIDEXPRESS_BODIES_GLOW_TO_AMNESIAC, STUPID_EXPRESS.field("rolesSection.amnesiacSection.bodiesGlowToAmnesiac"));
        AddonOption.register(STUPIDEXPRESS_AMNESIAC_GLOWS_DIFFERENTLY, STUPID_EXPRESS.field("rolesSection.amnesiacSection.amnesiacGlowsDifferently"));
        AddonOption.register(STUPIDEXPRESS_LOVERS_KNOW_IMMEDIATELY, STUPID_EXPRESS.field("modifiersSection.loversSection.loversKnowImmediately"));
        AddonOption.register(STUPIDEXPRESS_LOVERS_WIN_WITH_KILLERS, STUPID_EXPRESS.field("modifiersSection.loversSection.loversWinWithKillers"));
        AddonOption.register(STUPIDEXPRESS_LOVERS_WIN_WITH_CIVILIANS, STUPID_EXPRESS.field("modifiersSection.loversSection.loversWinWithCivilians"));
        AddonOption.register(STUPIDEXPRESS_LOVERS_GLOW_TO_EACHOTHER, STUPID_EXPRESS.field("modifiersSection.loversSection.loversGlowToEachother"));

        ConfigSchema.global(STUPIDEXPRESS_AMNESIAC_KEEPS_GAME_GOING);
    }
}
