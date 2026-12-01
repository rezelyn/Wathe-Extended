package cat.rezelyn.watheextended.network;

import cat.rezelyn.orelib.api.network.RuntimeSetting;
import cat.rezelyn.orelib.api.setting.SettingKey;
import cat.rezelyn.watheextended.WatheExtended;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import net.minecraft.util.Identifier;

import java.util.List;

public final class ConfigSettings {
    public static final Identifier ID = WatheExtended.id("config");

    private static final Codec<Integer> INTEGER =
            Codec.STRING.comapFlatMap(
                    raw -> {
                        try {
                            return DataResult.success(Integer.parseInt(raw));
                        } catch (NumberFormatException e) {
                            return DataResult.error(() -> "Expected an integer");
                        }
                    },
                    Object::toString);

    private static final Codec<Float> DECIMAL =
            Codec.STRING.comapFlatMap(
                    raw -> {
                        try {
                            float value = Float.parseFloat(raw);
                            if (Float.isFinite(value)) return DataResult.success(value);
                        } catch (NumberFormatException ignored) {
                        }
                        return DataResult.error(() -> "Expected a finite number");
                    },
                    Object::toString);

    private static final Codec<Boolean> BOOLEAN =
            Codec.STRING.comapFlatMap(
                    raw ->
                            switch (raw) {
                                case "true" -> DataResult.success(true);
                                case "false" -> DataResult.success(false);
                                default -> DataResult.error(() -> "Expected true or false");
                            },
                    Object::toString);

    // hml
    public static final RuntimeSetting<List<String>> HML_DISABLED =
            list("hml.disabled");
    public static final RuntimeSetting<List<String>> HML_DISABLED_MODIFIERS =
            list("hml.disabledModifiers");
    public static final RuntimeSetting<Integer> HML_MODIFIER_MAXIMUM =
            integer("hml.modifierMaximum", 1);
    public static final RuntimeSetting<Integer> HML_MODIFIER_MULTIPLIER =
            integer("hml.modifierMultiplier", 1);

    // kinswathe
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
    public static final RuntimeSetting<Boolean> KINSWATHE_PHYSICIAN_SELF_HEAL =
            bool("kinswathe.PhysicianSelfHeal", true);
    public static final RuntimeSetting<Boolean> KINSWATHE_DISABLE_PHYSICIAN_DEATH_REASON =
            bool("kinswathe.DisablePhysicianDeathReason", false);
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
    public static final RuntimeSetting<Boolean> KINSWATHE_ENABLE_JUMP_NOT_IN_GAME =
            bool("kinswathe.EnableJumpNotInGame", false);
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
            integer("kinswathe.HunterAbilityCooldown", 5);
    public static final RuntimeSetting<Integer> KINSWATHE_HUNTER_ABILITY_PRICE =
            integer("kinswathe.HunterAbilityPrice", 125);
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

    // noellesroles
    public static final RuntimeSetting<Boolean> NOELLESROLES_ALLOW_CIVILLIAN_GUESSERS =
            bool("noellesroles.allowCivillianGuessers", false);
    public static final RuntimeSetting<Integer> NOELLESROLES_DEFENSE_MAXIMUM_TIME =
            integer("noellesroles.defenseMaximumTime", -1);
    public static final RuntimeSetting<Integer> NOELLESROLES_DEFENSE_VIAL_PRICE =
            integer("noellesroles.defenseVialPrice", 200);
    public static final RuntimeSetting<Integer> NOELLESROLES_DELUSION_VIAL_PRICE =
            integer("noellesroles.delusionVialPrice", 30);
    public static final RuntimeSetting<Boolean> NOELLESROLES_EXECUTION_CAN_PICK_UP_GUN =
            bool("noellesroles.executionCanPickUpGun", true);
    public static final RuntimeSetting<Integer> NOELLESROLES_GENERAL_COOLDOWN_TICKS =
            integer("noellesroles.generalCooldownTicks", 600);
    public static final RuntimeSetting<Boolean> NOELLESROLES_GUESSER_CAN_USE_INSTINCT =
            bool("noellesroles.guesserCanUseInstinct", true);
    public static final RuntimeSetting<String> NOELLESROLES_GUESSER_DIES_AFTER_INCORRECT_GUESS =
            string("noellesroles.guesserDiesAfterIncorrectGuess", "none");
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
    public static final RuntimeSetting<Integer> NOELLESROLES_ROLE_MINE_PRICE =
            integer("noellesroles.roleMinePrice", 100);
    public static final RuntimeSetting<Boolean> NOELLESROLES_SHITPOST_ROLES =
            bool("noellesroles.shitpostRoles", false);
    public static final RuntimeSetting<Boolean> NOELLESROLES_TRAPPER_SEES_NAMES =
            bool("noellesroles.trapperSeesNames", false);
    public static final RuntimeSetting<Boolean> NOELLESROLES_VOODOO_NON_KILLER_DEATHS =
            bool("noellesroles.voodooNonKillerDeaths", false);
    public static final RuntimeSetting<Boolean> NOELLESROLES_VOODOO_SHOT_LIKE_EVIL =
            bool("noellesroles.voodooShotLikeEvil", true);

    // starexpress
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
    public static final RuntimeSetting<Integer> STAREXPRESS_TAPE_PRICE =
            integer("starexpress.tape.price", 75);
    public static final RuntimeSetting<Integer> STAREXPRESS_TAPE_COOLDOWN =
            integer("starexpress.tapeCooldown", 20);
    public static final RuntimeSetting<Integer> STAREXPRESS_TAPE_TEAR_CHECK_COUNT =
            integer("starexpress.tapeTearCheckCount", 5);
    public static final RuntimeSetting<Float> STAREXPRESS_TAPE_TEAR_MOOD_CHANGE =
            decimal("starexpress.tapeTearMoodChange", 0.1f);
    public static final RuntimeSetting<Integer> STAREXPRESS_TASK_COOLDOWN_REDUCTION =
            integer("starexpress.taskCooldownReduction", 5);
    public static final RuntimeSetting<Boolean> STAREXPRESS_TASK_REDUCES_COOLDOWN =
            bool("starexpress.taskReducesCooldown", true);

    // stupidexpress
    public static final RuntimeSetting<Boolean> STUPIDEXPRESS_AMNESIAC_GLOWS_DIFFERENTLY =
            bool("stupidexpress.amnesiacGlowsDifferently", false);
    public static final RuntimeSetting<Boolean> STUPIDEXPRESS_AMNESIAC_KEEPS_GAME_GOING =
            bool("stupidexpress.amnesiacKeepsGameGoing", true);
    public static final RuntimeSetting<Boolean> STUPIDEXPRESS_ARSONIST_KEEPS_GAME_GOING =
            bool("stupidexpress.arsonistKeepsGameGoing", true);
    public static final RuntimeSetting<Boolean> STUPIDEXPRESS_BODIES_GLOW_TO_AMNESIAC =
            bool("stupidexpress.bodiesGlowToAmnesiac", true);
    public static final RuntimeSetting<Integer> STUPIDEXPRESS_JERRY_CAN_COOLDOWN =
            integer("stupidexpress.jerryCan.cooldown", 0);
    public static final RuntimeSetting<Integer> STUPIDEXPRESS_LIGHTER_COOLDOWN =
            integer("stupidexpress.lighter.cooldown", 0);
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

    // watheextended
    public static final RuntimeSetting<Float> ADAPTIVE_BONUS_MULTIPLIER =
            decimal("watheextended.adaptive.bonusMultiplier", 0.50f);
    public static final RuntimeSetting<Float> ADAPTIVE_PENALTY_REDUCTION =
            decimal("watheextended.adaptive.penaltyReduction", 0.50f);
    public static final RuntimeSetting<Integer> ARSONIST_DOUSED_NOTIFICATION_DELAY =
            integer("watheextended.arsonist.dousedNotificationDelay", 10);
    public static final RuntimeSetting<Boolean> ARSONIST_DOUSED_NOTIFICATION_ENABLED =
            bool("watheextended.arsonist.dousedNotificationEnabled", true);
    public static final RuntimeSetting<Integer> AVARICIOUS_ABILITY_COOLDOWN =
            integer("watheextended.avaricious.abilityCooldown", 60);
    public static final RuntimeSetting<Integer> AVARICIOUS_BASE_INCOME =
            integer("watheextended.avaricious.baseIncome", 30);
    public static final RuntimeSetting<Float> AVARICIOUS_MAX_DISTANCE =
            decimal("watheextended.avaricious.maxDistance", 5.5f);
    public static final RuntimeSetting<Float> AVARICIOUS_INCOME_STEP =
            decimal("watheextended.avaricious.incomeStep", 0.5f);
    public static final RuntimeSetting<Boolean> BALANCE_ADJUST_PASSIVE_INCOME =
            bool("watheextended.balance.adjustPassiveIncome", false);
    public static final RuntimeSetting<Integer> BALANCE_BASE_PASSIVE_INCOME =
            integer("watheextended.balance.basePassiveIncome", 5);
    public static final RuntimeSetting<Integer> BALANCE_MAX_PASSIVE_INCOME_DISTANCE =
            integer("watheextended.balance.maxPassiveIncomeDistance", 10);
    public static final RuntimeSetting<Integer> BALANCE_MIN_PASSIVE_INCOME =
            integer("watheextended.balance.minPassiveIncome", 0);
    public static final RuntimeSetting<Integer> BLACKOUT_COOLDOWN =
            integer("watheextended.blackout.cooldown", 300);
    public static final RuntimeSetting<Integer> BLACKOUT_PRICE =
            integer("watheextended.blackout.price", 200);
    public static final RuntimeSetting<Boolean> BLOCK_PROTECTION =
            bool("watheextended.blockProtection", false);
    public static final RuntimeSetting<Integer> BLOWGUN_COOLDOWN =
            integer("watheextended.blowgun.cooldown", 60);
    public static final RuntimeSetting<Integer> BLOWGUN_PRICE =
            integer("watheextended.blowgun.price", 175);
    public static final RuntimeSetting<Integer> BODY_BAG_COOLDOWN =
            integer("watheextended.bodyBag.cooldown", 300);
    public static final RuntimeSetting<Integer> BODY_BAG_PRICE =
            integer("watheextended.bodyBag.price", 200);
    public static final RuntimeSetting<Integer> CAPTURE_DEVICE_COOLDOWN =
            integer("watheextended.captureDevice.cooldown", 60);
    public static final RuntimeSetting<Integer> CAPTURE_DEVICE_PRICE =
            integer("watheextended.captureDevice.price", 100);
    public static final RuntimeSetting<Boolean> CLEANER_ACID_BARREL_COIN_BONUS_ENABLED =
            bool("watheextended.cleaner.acidBarrelCoinBonusEnabled", false);
    public static final RuntimeSetting<Integer> CLEANER_ACID_BARREL_COINS =
            integer("watheextended.cleaner.acidBarrelCoins", 50);
    public static final RuntimeSetting<Integer> CLEANER_PLAYER_LIMIT =
            integer("watheextended.cleaner.playerLimit", 10);
    public static final RuntimeSetting<Integer> CROWBAR_COOLDOWN =
            integer("watheextended.crowbar.cooldown", 10);
    public static final RuntimeSetting<Integer> CROWBAR_PRICE =
            integer("watheextended.crowbar.price", 25);
    public static final RuntimeSetting<Boolean> DREAMER_IMPRINT_NOTIFICATION_ENABLED =
            bool("watheextended.dreamer.imprintNotificationEnabled", true);
    public static final RuntimeSetting<Integer> FIRECRACKER_PRICE =
            integer("watheextended.firecracker.price", 10);
    public static final RuntimeSetting<Boolean> FORBIDDEN_LOVERS =
            bool("watheextended.forbiddenLovers", false);
    public static final RuntimeSetting<Float> FORBIDDEN_LOVERS_CHANCE =
            decimal("watheextended.forbiddenLovers.chance", 0.25f);
    public static final RuntimeSetting<Integer> GRENADE_COOLDOWN =
            integer("watheextended.grenade.cooldown", 90);
    public static final RuntimeSetting<Integer> GRENADE_PRICE =
            integer("watheextended.grenade.price", 350);
    public static final RuntimeSetting<Integer> HUNTING_KNIFE_COOLDOWN =
            integer("watheextended.huntingKnife.cooldown", 45);
    public static final RuntimeSetting<Integer> HUNTING_KNIFE_PRICE =
            integer("watheextended.huntingKnife.price", 100);
    public static final RuntimeSetting<Float> INSTINCT_CAPACITY =
            decimal("watheextended.instinct.capacity", 1200.0f);
    public static final RuntimeSetting<Float> INSTINCT_DRAIN_RATE =
            decimal("watheextended.instinct.drainRate", 60.0f);
    public static final RuntimeSetting<Float> INSTINCT_RELOAD_RATE =
            decimal("watheextended.instinct.reloadRate", 20.0f);
    public static final RuntimeSetting<Float> INTROVERTED_ALONE_DRAIN_MULTIPLIER =
            decimal("watheextended.introverted.aloneDrainMultiplier", 0.5f);
    public static final RuntimeSetting<Integer> INTROVERTED_CROWD_COUNT =
            integer("watheextended.introverted.crowdCount", 3);
    public static final RuntimeSetting<Float> INTROVERTED_CROWD_DRAIN_MULTIPLIER =
            decimal("watheextended.introverted.crowdDrainMultiplier", 2.0f);
    public static final RuntimeSetting<Float> INTROVERTED_CROWD_RANGE =
            decimal("watheextended.introverted.crowdRange", 5.0f);
    public static final RuntimeSetting<Boolean> ITEM_BOUNDS_CHECK =
            bool("watheextended.itemBoundsCheck", true);
    public static final RuntimeSetting<String> JUMP_MODE =
            string("watheextended.jumpMode", "LOBBY");
    public static final RuntimeSetting<Integer> KILL_INCREASE_TIME =
            integer("watheextended.killIncreaseTime", 60);
    public static final RuntimeSetting<Integer> KNIFE_COOLDOWN =
            integer("watheextended.knife.cooldown", 60);
    public static final RuntimeSetting<Integer> KNIFE_PRICE =
            integer("watheextended.knife.price", 100);
    public static final RuntimeSetting<Integer> KNOCKOUT_DRUG_COOLDOWN =
            integer("watheextended.knockoutDrug.cooldown", 60);
    public static final RuntimeSetting<Integer> KNOCKOUT_DRUG_PRICE =
            integer("watheextended.knockoutDrug.price", 75);
    public static final RuntimeSetting<Integer> LAST_STAND_COOLDOWN =
            integer("watheextended.lastStand.cooldown", 30);
    public static final RuntimeSetting<Boolean> LAST_STAND_ENABLED =
            bool("watheextended.lastStand.enabled", false);
    public static final RuntimeSetting<Integer> LOCKPICK_COOLDOWN =
            integer("watheextended.lockpick.cooldown", 180);
    public static final RuntimeSetting<Integer> LOCKPICK_PRICE =
            integer("watheextended.lockpick.price", 50);
    public static final RuntimeSetting<Integer> MAP_DURATION =
            integer("watheextended.map.duration", 10);
    public static final RuntimeSetting<String> MAP_GAME_MODE =
            string("watheextended.map.gameMode", "MODDED_MURDER");
    public static final RuntimeSetting<String> MAP_GAME_TIME =
            string("watheextended.map.gameTime", "NIGHT");
    public static final RuntimeSetting<Boolean> MAP_GENERIC =
            bool("watheextended.map.generic", false);
    public static final RuntimeSetting<String> MAP_LOBBY_TIME =
            string("watheextended.map.lobbyTime", "DAY");
    public static final RuntimeSetting<Integer> MEDICAL_KIT_COOLDOWN =
            integer("watheextended.medicalKit.cooldown", 60);
    public static final RuntimeSetting<Integer> MEDICAL_KIT_VISIBLE_PLAYER_COUNT =
            integer("watheextended.medicalKit.visiblePlayerCount", 10);
    public static final RuntimeSetting<Boolean> MOOD_DEPRESSED_ABILITY_DISABLE_ENABLED =
            bool("watheextended.mood.depressedAbilityDisableEnabled", false);
    public static final RuntimeSetting<Integer> MOOD_DEPRESSED_ABILITY_DISABLE_TIME =
            integer("watheextended.mood.depressedAbilityDisableTime", 30);
    public static final RuntimeSetting<Boolean> MOOD_DEPRESSED_PREVENT_SPRINT_ENABLED =
            bool("watheextended.mood.depressedPreventSprintEnabled", true);
    public static final RuntimeSetting<Integer> MORPHLING_ABILITY_COOLDOWN =
            integer("watheextended.morphling.abilityCooldown", 60);
    public static final RuntimeSetting<Integer> MORPHLING_ABILITY_DURATION =
            integer("watheextended.morphling.abilityDuration", 35);
    public static final RuntimeSetting<Boolean> MORPHLING_CAN_CANCEL_ABILITY =
            bool("watheextended.morphling.canCancelAbility", true);
    public static final RuntimeSetting<Integer> NECROMANCER_ABILITY_COOLDOWN =
            integer("watheextended.necromancer.abilityCooldown", 180);
    public static final RuntimeSetting<Integer> NOTE_PRICE =
            integer("watheextended.note.price", 10);
    public static final RuntimeSetting<Integer> PAN_COOLDOWN =
            integer("watheextended.pan.cooldown", 45);
    public static final RuntimeSetting<Integer> PAN_PRICE =
            integer("watheextended.pan.price", 250);
    public static final RuntimeSetting<Integer> PHANTOM_ABILITY_COOLDOWN =
            integer("watheextended.phantom.abilityCooldown", 0);
    public static final RuntimeSetting<Integer> PHANTOM_ABILITY_DURATION =
            integer("watheextended.phantom.abilityDuration", 30);
    public static final RuntimeSetting<Boolean> PHANTOM_CAN_CANCEL_ABILITY =
            bool("watheextended.phantom.canCancelAbility", true);
    public static final RuntimeSetting<Integer> PILL_COOLDOWN =
            integer("watheextended.pill.cooldown", 180);
    public static final RuntimeSetting<Integer> PILL_PRICE =
            integer("watheextended.pill.price", 300);
    public static final RuntimeSetting<Boolean> PLAYER_COLLISIONS =
            bool("watheextended.playerCollisions", true);
    public static final RuntimeSetting<Integer> POISON_INJECTOR_COOLDOWN =
            integer("watheextended.poisonInjector.cooldown", 60);
    public static final RuntimeSetting<Integer> POISON_INJECTOR_PRICE =
            integer("watheextended.poisonInjector.price", 125);
    public static final RuntimeSetting<Integer> POISON_VIAL_PRICE =
            integer("watheextended.poisonVial.price", 100);
    public static final RuntimeSetting<Integer> POWER_RESTORATION_COOLDOWN =
            integer("watheextended.powerRestoration.cooldown", 180);
    public static final RuntimeSetting<Integer> POWER_RESTORATION_PRICE =
            integer("watheextended.powerRestoration.price", 300);
    public static final RuntimeSetting<Integer> PSYCHO_MODE_COOLDOWN =
            integer("watheextended.psychoMode.cooldown", 300);
    public static final RuntimeSetting<Integer> PSYCHO_MODE_PRICE =
            integer("watheextended.psychoMode.price", 300);
    public static final RuntimeSetting<Integer> REFRESH_ABILITY_COOLDOWN_COOLDOWN =
            integer("watheextended.refreshAbilityCooldown.cooldown", 300);
    public static final RuntimeSetting<Integer> REFRESH_ABILITY_COOLDOWN_PRICE =
            integer("watheextended.refreshAbilityCooldown.price", 400);
    public static final RuntimeSetting<Integer> REFRESH_POTION_EFFECT_COOLDOWN =
            integer("watheextended.refreshPotionEffect.cooldown", 180);
    public static final RuntimeSetting<Integer> REFRESH_POTION_EFFECT_PRICE =
            integer("watheextended.refreshPotionEffect.price", 200);
    public static final RuntimeSetting<Integer> REFRESH_WEAPON_COOLDOWN_COOLDOWN =
            integer("watheextended.refreshWeaponCooldown.cooldown", 180);
    public static final RuntimeSetting<Integer> REFRESH_WEAPON_COOLDOWN_PRICE =
            integer("watheextended.refreshWeaponCooldown.price", 300);
    public static final RuntimeSetting<Integer> REVOLVER_COOLDOWN =
            integer("watheextended.revolver.cooldown", 10);
    public static final RuntimeSetting<Integer> REVOLVER_PRICE =
            integer("watheextended.revolver.price", 300);
    public static final RuntimeSetting<Boolean> RTP_ENABLED =
            bool("watheextended.rtpEnabled", false);
    public static final RuntimeSetting<Integer> SCORPION_PRICE =
            integer("watheextended.scorpion.price", 50);
    public static final RuntimeSetting<Integer> SECRET_MURDER_CHANCE =
            integer("watheextended.secretMurderChance", 10);
    public static final RuntimeSetting<String> SHOOT_INNOCENT_PUNISHMENT_MODE =
            string("watheextended.shootInnocentPunishmentMode", "DEFAULT");
    public static final RuntimeSetting<Integer> SULFURIC_ACID_BARREL_COOLDOWN =
            integer("watheextended.sulfuricAcidBarrel.cooldown", 60);
    public static final RuntimeSetting<Boolean> SUPPRESS_ABILITY_VFX_SFX =
            bool("watheextended.suppressAbilityVfxSfx", false);
    public static final RuntimeSetting<Boolean> PLACED_TRAPS_VISIBLE =
            bool("watheextended.placedTrapsVisible", true);
    public static final RuntimeSetting<Float> TAXED_COIN_REDUCTION =
            decimal("watheextended.taxed.coinReduction", 0.50f);
    public static final RuntimeSetting<Integer> TAXED_KILL_THRESHOLD =
            integer("watheextended.taxed.killThreshold", 1);
    public static final RuntimeSetting<Integer> TAXED_KILL_WINDOW_SECONDS =
            integer("watheextended.taxed.killWindowSeconds", 60);
    public static final RuntimeSetting<Integer> WRENCH_COOLDOWN =
            integer("watheextended.wrench.cooldown", 120);
    public static final RuntimeSetting<Integer> WRENCH_PRICE =
            integer("watheextended.wrench.price", 100);

    private ConfigSettings() {
    }

    public static RuntimeSetting<Float> roleChance(String id) {
        return decimal("watheextended.roleChance." + id, 1.0f);
    }

    public static RuntimeSetting<Boolean> audibleAbilityCue(Identifier role) {
        return bool("watheextended.audibleAbilityCues." + role, true);
    }

    public static RuntimeSetting<Float> modifierChance(String id) {
        return decimal("watheextended.modifierChance." + id, 1.0f);
    }

    public static RuntimeSetting<Boolean> roleplayItem(String id, boolean enabledByDefault) {
        return bool("watheextended.roleplayItems." + id, enabledByDefault);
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
        return new RuntimeSetting<>(
                ID, SettingKey.of(id, type, List::copyOf), Codec.STRING.listOf(), List.of());
    }
}
