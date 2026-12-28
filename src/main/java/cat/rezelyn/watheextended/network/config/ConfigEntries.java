package cat.rezelyn.watheextended.network.config;

import cat.rezelyn.watheextended.WatheExtendedServerConfig;
import cat.rezelyn.watheextended.api.AbilityCue;
import cat.rezelyn.watheextended.api.ModifiersId;
import cat.rezelyn.watheextended.api.RolesId;
import cat.rezelyn.watheextended.component.WatheExtendedWorldComponent;
import cat.rezelyn.watheextended.game.ItemPrices;
import dev.doctor4t.wathe.cca.GameWorldComponent;

import java.util.Set;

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
 * <p>
 * Registry keys are part of the wire/preset format, so renaming one breaks saved presets
 */
public final class ConfigEntries {

    private ConfigEntries() {
    }

    public static void register() {
        registerWorldEntries();
        registerGlobalEntries();

        WatheExtendedServerConfig.ROLEPLAY_ITEM_DEFAULTS.forEach((id, def) ->
                ConfigSchema.editorGlobal(WatheExtendedServerConfig.roleplayItem(id), () -> WatheExtendedServerConfig.roleplayItemEnabled(id),
                        value -> WatheExtendedServerConfig.setRoleplayItemEnabled(id, value)));
    }

    static void registerChances(Set<String> dynamicKeys) {
        for (String id : RolesId.get()) {
            var setting = WatheExtendedServerConfig.roleChance(id);
            if (!dynamicKeys.add(setting.key().id())) continue;
            ConfigSchema.global(setting, () -> WatheExtendedServerConfig.serverRoleChance(id),
                    value -> WatheExtendedServerConfig.setRoleChance(id, value));
        }

        for (String id : ModifiersId.get()) {
            var setting = WatheExtendedServerConfig.modifierChance(id);
            if (!dynamicKeys.add(setting.key().id())) continue;
            ConfigSchema.global(setting, () -> WatheExtendedServerConfig.serverModifierChance(id),
                    value -> WatheExtendedServerConfig.setModifierChance(id, value));
        }
    }

    /**
     * Registers the per-world entries (map setup and game rule toggles)
     */
    private static void registerWorldEntries() {

        // Map Effect
        WatheExtendedServerConfig.MAP_GAME_MODE.register(false);
        WatheExtendedServerConfig.MAP_GAME_TIME.register(false);
        WatheExtendedServerConfig.MAP_GENERIC.register(false);
        WatheExtendedServerConfig.MAP_LOBBY_TIME.register(false);
        WatheExtendedServerConfig.MAP_DURATION.register(false);
        ConfigSchema.editorWorld(WatheExtendedServerConfig.SECRET_MURDER_CHANCE,
                world -> Math.round(GameWorldComponent.KEY.get(world).getSecretMurderRoundChance() * 100),
                (world, value) -> GameWorldComponent.KEY.get(world).setSecretMurderRoundChance(Math.clamp(value, 0, 100) / 100.0f));

        // Gamerules
        WatheExtendedServerConfig.PLAYER_COLLISIONS.register(true);
        WatheExtendedServerConfig.RTP_ENABLED.register(false);
        WatheExtendedServerConfig.BLOCK_PROTECTION.register(false);
        WatheExtendedServerConfig.ITEM_BOUNDS_CHECK.register(false);
        WatheExtendedServerConfig.FORBIDDEN_LOVERS.register(false);
    }

    /**
     * Registers the global entries, grouped by feature
     */
    private static void registerGlobalEntries() {

        // General
        ConfigSchema.global(WatheExtendedServerConfig.JUMP_MODE);
        ConfigSchema.global(WatheExtendedServerConfig.SUPPRESS_ABILITY_VFX_SFX);
        ConfigSchema.global(WatheExtendedServerConfig.PLACED_TRAPS_VISIBLE);
        ConfigSchema.editorGlobal(WatheExtendedServerConfig.SHOOT_INNOCENT_PUNISHMENT_MODE);
        ConfigSchema.editorGlobal(WatheExtendedServerConfig.KILL_INCREASE_TIME);

        for (AbilityCue cue : AbilityCue.values()) {
            ConfigSchema.editorGlobal(WatheExtendedServerConfig.audibleAbilityCue(cue.role), cue::isPublic, value ->
                    WatheExtendedServerConfig.setAbilityCueEnabled(cue.role, value));
        }

        // Introverted Modifier
        ConfigSchema.global(WatheExtendedServerConfig.INTROVERTED_CROWD_COUNT);
        ConfigSchema.global(WatheExtendedServerConfig.INTROVERTED_CROWD_RANGE);
        ConfigSchema.editorGlobal(WatheExtendedServerConfig.INTROVERTED_CROWD_DRAIN_MULTIPLIER);
        ConfigSchema.editorGlobal(WatheExtendedServerConfig.INTROVERTED_ALONE_DRAIN_MULTIPLIER);

        // Taxed Modifier
        ConfigSchema.global(WatheExtendedServerConfig.TAXED_COIN_REDUCTION);
        ConfigSchema.global(WatheExtendedServerConfig.TAXED_KILL_THRESHOLD);
        ConfigSchema.global(WatheExtendedServerConfig.TAXED_KILL_WINDOW_SECONDS);

        // Adaptive Modifier
        ConfigSchema.global(WatheExtendedServerConfig.ADAPTIVE_PENALTY_REDUCTION);
        ConfigSchema.global(WatheExtendedServerConfig.ADAPTIVE_BONUS_MULTIPLIER);

        // Haunted Modifier
        ConfigSchema.editorGlobal(WatheExtendedServerConfig.HAUNTED_VOICES_MAX_DISTANCE_MULTIPLIER);
        ConfigSchema.editorGlobal(WatheExtendedServerConfig.HAUNTED_ALLOW_KILLERS_TO_HAUNT);

        // Cleaner
        ConfigSchema.global(WatheExtendedServerConfig.CLEANER_PLAYER_LIMIT);
        ConfigSchema.editorGlobal(WatheExtendedServerConfig.CLEANER_ACID_BARREL_COINS.runtime(),
                () -> WatheExtendedServerConfig.CLEANER_ACID_BARREL_COINS.serverValue(),
                value -> {
                    WatheExtendedServerConfig.CLEANER_ACID_BARREL_COINS.save(value);
                    ItemPrices.applyAll();
                });
        ConfigSchema.editorGlobal(WatheExtendedServerConfig.CLEANER_ACID_BARREL_COIN_BONUS_ENABLED.runtime(),
                () -> WatheExtendedServerConfig.CLEANER_ACID_BARREL_COIN_BONUS_ENABLED.serverValue(), value -> {
                    WatheExtendedServerConfig.CLEANER_ACID_BARREL_COIN_BONUS_ENABLED.save(value);
                    ItemPrices.applyAll();
                });

        // Morphling
        ConfigSchema.global(WatheExtendedServerConfig.MORPHLING_CAN_CANCEL_ABILITY);
        ConfigSchema.editorGlobal(WatheExtendedServerConfig.MORPHLING_ABILITY_DURATION);
        ConfigSchema.editorGlobal(WatheExtendedServerConfig.MORPHLING_ABILITY_COOLDOWN);

        // Avaricious
        ConfigSchema.editorGlobal(WatheExtendedServerConfig.AVARICIOUS_ABILITY_COOLDOWN);
        ConfigSchema.editorGlobal(WatheExtendedServerConfig.AVARICIOUS_BASE_INCOME);
        ConfigSchema.editorGlobal(WatheExtendedServerConfig.AVARICIOUS_MAX_DISTANCE);
        ConfigSchema.editorGlobal(WatheExtendedServerConfig.AVARICIOUS_INCOME_STEP);

        // Necromancer
        ConfigSchema.editorGlobal(WatheExtendedServerConfig.NECROMANCER_ABILITY_COOLDOWN);

        // Thief
        ConfigSchema.global(WatheExtendedServerConfig.THIEF_ABILITY_COOLDOWN);

        // Phantom
        ConfigSchema.global(WatheExtendedServerConfig.PHANTOM_CAN_CANCEL_ABILITY);
        ConfigSchema.editorGlobal(WatheExtendedServerConfig.PHANTOM_ABILITY_DURATION);
        ConfigSchema.editorGlobal(WatheExtendedServerConfig.PHANTOM_ABILITY_COOLDOWN);

        // Lovers
        ConfigSchema.editorGlobal(WatheExtendedServerConfig.FORBIDDEN_LOVERS_CHANCE);

        // Mood
        ConfigSchema.global(WatheExtendedServerConfig.MOOD_DEPRESSED_ABILITY_DISABLE_ENABLED);
        ConfigSchema.global(WatheExtendedServerConfig.MOOD_DEPRESSED_ABILITY_DISABLE_TIME);
        ConfigSchema.editorGlobal(WatheExtendedServerConfig.MOOD_DEPRESSED_PREVENT_SPRINT_ENABLED);

        // Instinct
        ConfigSchema.global(WatheExtendedServerConfig.INSTINCT_CAPACITY);
        ConfigSchema.global(WatheExtendedServerConfig.INSTINCT_DRAIN_RATE);
        ConfigSchema.global(WatheExtendedServerConfig.INSTINCT_RELOAD_RATE);

        // Passive Income Balance
        ConfigSchema.editorGlobal(WatheExtendedServerConfig.BALANCE_BASE_PASSIVE_INCOME);
        ConfigSchema.editorGlobal(WatheExtendedServerConfig.BALANCE_ADJUST_PASSIVE_INCOME);
        ConfigSchema.editorGlobal(WatheExtendedServerConfig.BALANCE_MAX_PASSIVE_INCOME_DISTANCE);
        ConfigSchema.editorGlobal(WatheExtendedServerConfig.BALANCE_MIN_PASSIVE_INCOME);

        // Last Stand
        ConfigSchema.global(WatheExtendedServerConfig.LAST_STAND_ENABLED);
        ConfigSchema.editorGlobal(WatheExtendedServerConfig.LAST_STAND_COOLDOWN);

        // Notifications
        ConfigSchema.global(WatheExtendedServerConfig.DREAMER_IMPRINT_NOTIFICATION_ENABLED);
        ConfigSchema.editorGlobal(WatheExtendedServerConfig.ARSONIST_DOUSED_NOTIFICATION_ENABLED);
        ConfigSchema.editorGlobal(WatheExtendedServerConfig.ARSONIST_DOUSED_NOTIFICATION_DELAY);
    }
}
