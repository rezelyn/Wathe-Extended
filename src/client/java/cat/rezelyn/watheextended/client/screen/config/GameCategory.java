package cat.rezelyn.watheextended.client.screen.config;

import static cat.rezelyn.watheextended.client.screen.config.ConfigText.*;

import cat.rezelyn.orelib.api.config.ConfigBuilder.CategoryBuilder;
import cat.rezelyn.orelib.api.config.ConfigBuilder.GroupBuilder;
import cat.rezelyn.orelib.api.controller.Controllers;
import cat.rezelyn.orelib.api.model.EntryDefinition;
import cat.rezelyn.orelib.api.setting.SettingKey;
import cat.rezelyn.watheextended.api.GameComponents;
import cat.rezelyn.watheextended.api.config.noellesroles.ConfigHelper;
import cat.rezelyn.watheextended.network.ConfigSettings;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;
import net.minecraft.world.World;

public final class GameCategory {

  private GameCategory() {}

  public static void build(CategoryBuilder builder) {
    builder.name(text("category.game")).description(text("category.game.tooltip"));

    builder.group("game.gamerules", GameCategory::gamerulesGroup);
    builder.group("game.watheOptions", GameCategory::watheOptionsGroup);

    if (cat.rezelyn.watheextended.api.config.kinswathe.ConfigHelper.isLoaded()) {
      builder.group("game.extraOptions", GameCategory::extraOptionsGroup);
    }
  }

  // Gamerules
  private static void gamerulesGroup(GroupBuilder group) {
    group
        .name(text("category.game.group.gamerules"))
        .description(text("category.game.group.gamerules.tooltip"))
        .collapsed(false);

    World client = MinecraftClient.getInstance().world;

    /// PLAYER COLLISIONS
    group.option(
        ConfigSettings.PLAYER_COLLISIONS.key(),
        option ->
            option
                .name(text("category.game.group.gamerules.opt.collisions"))
                .description(text("category.game.group.gamerules.opt.collisions.desc"))
                .defaultValue(ConfigSettings.PLAYER_COLLISIONS.get())
                .controller(Controllers.bool(true))
                .formatter(ConfigText::onOff));

    /// SUPPRESS ABILITY VFX/SFX
    group.option(
        ConfigSettings.SUPPRESS_ABILITY_VFX_SFX.key(),
        option ->
            option
                .name(text("category.game.group.gamerules.opt.suppressabilityvfxsfx"))
                .description(text("category.game.group.gamerules.opt.suppressabilityvfxsfx.desc"))
                .defaultValue(ConfigSettings.SUPPRESS_ABILITY_VFX_SFX.get())
                .controller(Controllers.bool(true))
                .formatter(ConfigText::onOff));

      /// TRAP VISIBILITY
      group.option(ConfigSettings.PLACED_TRAPS_VISIBLE.key(), option -> option
              .name(text("category.game.group.gamerules.opt.trapvisibility"))
              .description(text("category.game.group.gamerules.opt.trapvisibility.desc"))
              .defaultValue(ConfigSettings.PLACED_TRAPS_VISIBLE.fallback())
              .controller(Controllers.bool(true))
              .formatter(ConfigText::onOff));

    /// MORPH PSYCHOSIS
    if (ConfigHelper.isLoaded()) {
      group.option(
          ConfigSettings.NOELLESROLES_INSANE_PLAYERS_SEE_MORPHS.key(),
          option ->
              option
                  .name(text("category.game.group.gamerules.opt.morphpsychosis"))
                  .description(text("category.game.group.gamerules.opt.morphpsychosis.desc"))
                  .defaultValue(ConfigSettings.NOELLESROLES_INSANE_PLAYERS_SEE_MORPHS.fallback())
                  .controller(Controllers.bool(true))
                  .formatter(ConfigText::onOff));
    }

    // Last Stand
    group.entry(
        new EntryDefinition.FullWidthLabel(
            "category.game.group.gamerules.label.laststand",
            text("category.game.group.gamerules.label.laststand")
                .styled(style -> style.withColor(0xAAAAAA)),
            Text.empty(),
            ctx -> true));

    /// STATE
    group.option(
        ConfigSettings.LAST_STAND_ENABLED.key(),
        option ->
            option
                .name(text("text.enabled"))
                .description(text("category.game.group.gamerules.opt.laststand.desc"))
                .defaultValue(ConfigSettings.LAST_STAND_ENABLED.get())
                .controller(Controllers.bool(true))
                .formatter(ConfigText::onOff));

    /// COOLDOWN
    group.option(
        ConfigSettings.LAST_STAND_COOLDOWN.key(),
        option ->
            option
                .name(text("category.game.group.gamerules.opt.laststandcooldown"))
                .description(text("category.game.group.gamerules.opt.laststandcooldown.desc"))
                .defaultValue(ConfigSettings.LAST_STAND_COOLDOWN.fallback())
                .controller(
                    Controllers.numberField(Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)));

    // Instinct
    group.entry(
        new EntryDefinition.FullWidthLabel(
            "category.game.label.instinct",
            text("category.client.label.instinct").styled(style -> style.withColor(0xAAAAAA)),
            Text.empty(),
            ctx -> true));

    /// CAPACITY
    group.option(
        ConfigSettings.INSTINCT_CAPACITY.key(),
        option ->
            option
                .name(text("category.game.group.gamerules.opt.instinctcapacity"))
                .description(text("category.game.group.gamerules.opt.instinctcapacity.desc"))
                .defaultValue(60.0f)
                .controller(Controllers.numberSlider(Float.class, 0.0f, 60.0f, 1.0f, false))
                .formatter(
                    value -> Text.literal(String.format(java.util.Locale.ROOT, "%.0fs", value)))
                .validator(value -> range(value, 0.0f, 60.0f)));

    /// DRAIN RATE
    group.option(
        ConfigSettings.INSTINCT_DRAIN_RATE.key(),
        option ->
            option
                .name(text("category.game.group.gamerules.opt.instinctdrainrate"))
                .description(text("category.game.group.gamerules.opt.instinctdrainrate.desc"))
                .defaultValue(3.0f)
                .controller(Controllers.numberSlider(Float.class, 0.0f, 10.0f, 0.1f, false))
                .formatter(
                    value -> Text.literal(String.format(java.util.Locale.ROOT, "-%.1fs/s", value)))
                .validator(value -> range(value, 0.0f, 10.0f)));

    /// RELOAD RATE
    group.option(
        ConfigSettings.INSTINCT_RELOAD_RATE.key(),
        option ->
            option
                .name(text("category.game.group.gamerules.opt.instinctreloadrate"))
                .description(text("category.game.group.gamerules.opt.instinctreloadrate.desc"))
                .defaultValue(1.0f)
                .controller(Controllers.numberSlider(Float.class, 0.0f, 10.0f, 0.1f, false))
                .formatter(
                    value -> Text.literal(String.format(java.util.Locale.ROOT, "+%.1fs/s", value)))
                .validator(value -> range(value, 0.0f, 10.0f)));

    // Safe prep time
    if (cat.rezelyn.watheextended.api.config.kinswathe.ConfigHelper.isLoaded()) {
      group.entry(
          new EntryDefinition.FullWidthLabel(
              "category.game.group.gamerules.label.safepreptime",
              text("category.game.group.gamerules.label.safepreptime")
                  .styled(style -> style.withColor(0xAAAAAA)),
              Text.empty(),
              ctx -> true));

      final boolean startSafeTimeDefault =
          cat.rezelyn.watheextended.api.config.kinswathe.ConfigHelper.getEnableStartSafeTime(
              client);

      /// STATE
      group.option(
          ConfigSettings.KINSWATHE_ENABLE_START_SAFE_TIME.key(),
          option ->
              option
                  .name(text("text.enabled"))
                  .description(text("category.game.group.gamerules.opt.safepreptime.desc"))
                  .defaultValue(startSafeTimeDefault)
                  .controller(Controllers.bool(true))
                  .formatter(ConfigText::onOff));

      /// COOLDOWN
      group.option(
          ConfigSettings.KINSWATHE_STARTING_COOLDOWN.key(),
          option ->
              option
                  .name(text("category.game.group.gamerules.opt.safeprepcooldown"))
                  .description(text("category.game.group.gamerules.opt.safeprepcooldown.desc"))
                  .defaultValue(ConfigSettings.KINSWATHE_STARTING_COOLDOWN.fallback())
                  .controller(Controllers.numberSlider(Integer.class, 0, 60, 1, false))
                  .formatter(
                      value -> Text.literal(String.format(java.util.Locale.ROOT, "%ds", value)))
                  .validator(value -> range(value, 0, 60)));
    }
  }

  // Wathe Options
  private static void watheOptionsGroup(GroupBuilder group) {
    group
        .name(text("category.game.group.wathe_options"))
        .description(text("category.game.group.wathe_options.tooltip"))
        .collapsed(false);

    World world = MinecraftClient.getInstance().world;

    // Global
    group.entry(
        new EntryDefinition.FullWidthLabel(
            "category.game.group.wathe_options.label.global",
            text("category.game.group.wathe_options.label.global")
                .styled(style -> style.withColor(0xAAAAAA)),
            Text.empty(),
            ctx -> true));

    /// KILL TIME INCREASE
    group.option(
        ConfigSettings.KILL_INCREASE_TIME.key(),
        option ->
            option
                .name(text("category.game.group.gamerules.opt.killincreasetime"))
                .description(text("category.game.group.gamerules.opt.killincreasetime.desc"))
                .defaultValue(ConfigSettings.KILL_INCREASE_TIME.fallback())
                .controller(Controllers.numberSlider(Integer.class, 0, 60, 1, false))
                .formatter(
                    value -> Text.literal(String.format(java.util.Locale.ROOT, "%ds", value)))
                .validator(value -> range(value, 0, 60)));

    /// SHOOTER PUNISHEMENT MODE
    group.option(
        ConfigSettings.SHOOT_INNOCENT_PUNISHMENT_MODE.key(),
        option ->
            option
                .name(text("category.game.group.wathe_options.opt.shooterpunishment"))
                .description(text("category.game.group.wathe_options.opt.shooterpunishment.desc"))
                .defaultValue(ConfigSettings.SHOOT_INNOCENT_PUNISHMENT_MODE.fallback())
                .controller(
                    Controllers.selection(
                        java.util.List.of("DEFAULT", "PREVENT_PICKUP", "KILL_SHOOTER", "KILL_BOTH"),
                        value ->
                            text(
                                "category.game.group.wathe_options.opt.shooterpunishment."
                                    + value.toLowerCase(java.util.Locale.ROOT)),
                        true))
                .formatter(value ->
                    text(
                        "category.game.group.wathe_options.opt.shooterpunishment."
                            + value.toLowerCase(java.util.Locale.ROOT)))
                .validator(value ->
                    choice(
                        value,
                        java.util.List.of(
                            "DEFAULT", "PREVENT_PICKUP", "KILL_SHOOTER", "KILL_BOTH"))));

    /// BACKFIRE CHANCE
    group.option(
        SettingKey.of("command.backfire", Integer.class),
        option ->
            option
                .name(text("category.game.group.wathe_options.opt.backfire"))
                .description(text("category.game.group.wathe_options.opt.backfire.desc"))
                .defaultValue(GameComponents.getBackfire(world))
                .controller(Controllers.numberSlider(Integer.class, 0, 100, 1, false))
                .formatter(
                    value -> Text.literal(String.format(java.util.Locale.ROOT, "%d%%", value)))
                .validator(value -> range(value, 0, 100)));

    // Mood
    group.entry(
        new EntryDefinition.FullWidthLabel(
            "category.game.group.wathe_options.label.mood",
            text("category.game.group.wathe_options.label.mood")
                .styled(style -> style.withColor(0xAAAAAA)),
            Text.empty(),
            ctx -> true));

    /// PREVENT SPRINT WHILE DEPRESSED
    group.option(
        ConfigSettings.MOOD_DEPRESSED_PREVENT_SPRINT_ENABLED.key(),
        option ->
            option
                .name(text("category.game.group.wathe_options.opt.preventsprint"))
                .description(text("category.game.group.wathe_options.opt.preventsprint.desc"))
                .defaultValue(ConfigSettings.MOOD_DEPRESSED_PREVENT_SPRINT_ENABLED.fallback())
                .controller(Controllers.bool(true))
                .formatter(ConfigText::onOff));

    /// PREVENT ABILITY WHILE DEPRESSED
    group.option(
        ConfigSettings.MOOD_DEPRESSED_ABILITY_DISABLE_ENABLED.key(),
        option ->
            option
                .name(text("category.game.group.wathe_options.opt.disableability"))
                .description(text("category.game.group.wathe_options.opt.disableability.desc"))
                .defaultValue(true)
                .controller(Controllers.bool(true))
                .formatter(ConfigText::onOff));

    /// PREVENT ABILITY WHILE DEPRESSED TIME
    group.option(
        ConfigSettings.MOOD_DEPRESSED_ABILITY_DISABLE_TIME.key(),
        option ->
            option
                .name(text("category.game.group.wathe_options.opt.disableabilitytime"))
                .description(text("category.game.group.wathe_options.opt.disableabilitytime.desc"))
                .defaultValue(0)
                .controller(Controllers.numberSlider(Integer.class, 0, 30, 1, false))
                .formatter(
                    value -> Text.literal(String.format(java.util.Locale.ROOT, "%ds", value)))
                .validator(value -> range(value, 0, 30))
                .availability(ctx ->
                    Boolean.TRUE.equals(
                        ctx.get(
                            SettingKey.of(
                                "watheextended.mood.depressedAbilityDisableEnabled",
                                Boolean.class)))));

    // Roles
    group.entry(
        new EntryDefinition.FullWidthLabel(
            "category.roles",
            text("category.roles").styled(style -> style.withColor(0xAAAAAA)),
            Text.empty(),
            ctx -> true));

    /// KILLER DIVIDEND
    group.option(
        SettingKey.of("command.killerDividend", Integer.class),
        option ->
            option
                .name(text("category.game.group.wathe_options.opt.roledividend_killer"))
                .description(text("category.game.group.wathe_options.opt.roledividend_killer.desc"))
                .defaultValue(GameComponents.getKillerDividend(world))
                .controller(
                    Controllers.numberField(Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)));

    /// VIGILANTE DIVIDEND
    group.option(
        SettingKey.of("command.vigilanteDividend", Integer.class),
        option ->
            option
                .name(text("category.game.group.wathe_options.opt.roledividend_vigilante"))
                .description(
                    text("category.game.group.wathe_options.opt.roledividend_vigilante.desc"))
                .defaultValue(GameComponents.getVigilanteDividend(world))
                .controller(
                    Controllers.numberField(Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)));

    // Modifiers
    group.entry(
        new EntryDefinition.FullWidthLabel(
            "category.modifiers",
            text("category.modifiers").styled(style -> style.withColor(0xAAAAAA)),
            Text.empty(),
            ctx -> true));

    /// MAXIMUM MODIFIERS
    group.option(
        ConfigSettings.HML_MODIFIER_MAXIMUM.key(),
        option ->
            option
                .name(text("category.game.group.wathe_options.opt.modifiers_maximum"))
                .description(text("category.game.group.wathe_options.opt.modifiers_maximum.desc"))
                .defaultValue(ConfigSettings.HML_MODIFIER_MAXIMUM.fallback())
                .controller(
                    Controllers.numberField(Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)));

    /// MODIFIER MULTIPLIER
    group.option(
        ConfigSettings.HML_MODIFIER_MULTIPLIER.key(),
        option ->
            option
                .name(text("category.game.group.wathe_options.opt.modifiers_multiplier"))
                .description(
                    text("category.game.group.wathe_options.opt.modifiers_multiplier.desc"))
                .defaultValue(ConfigSettings.HML_MODIFIER_MULTIPLIER.fallback())
                .controller(
                    Controllers.numberField(Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)));

    // Economy
    group.entry(
        new EntryDefinition.FullWidthLabel(
            "category.game.group.gamerules.label.economy",
            text("category.game.group.gamerules.label.economy")
                .styled(style -> style.withColor(0xAAAAAA)),
            Text.empty(),
            ctx -> true));

    /// BASE PASSIVE INCOME
    group.option(
        ConfigSettings.BALANCE_BASE_PASSIVE_INCOME.key(),
        option ->
            option
                .name(text("category.game.group.wathe_options.opt.base_passive_income"))
                .description(text("category.game.group.wathe_options.opt.base_passive_income.desc"))
                .defaultValue(ConfigSettings.BALANCE_BASE_PASSIVE_INCOME.fallback())
                .controller(
                    Controllers.numberField(Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)));

    /// ADJUST PASSIVE INCOME
    group.option(
        ConfigSettings.BALANCE_ADJUST_PASSIVE_INCOME.key(),
        option ->
            option
                .name(text("category.game.group.wathe_options.opt.adjust_passive_income"))
                .description(
                    text("category.game.group.wathe_options.opt.adjust_passive_income.desc"))
                .defaultValue(ConfigSettings.BALANCE_ADJUST_PASSIVE_INCOME.fallback())
                .controller(Controllers.bool(true))
                .formatter(ConfigText::onOff));

    /// MAX PASSIVE INCOME DISTANCE
    group.option(
        ConfigSettings.BALANCE_MAX_PASSIVE_INCOME_DISTANCE.key(),
        option ->
            option
                .name(text("category.game.group.wathe_options.opt.max_passive_income_distance"))
                .description(
                    text("category.game.group.wathe_options.opt.max_passive_income_distance.desc"))
                .defaultValue(ConfigSettings.BALANCE_MAX_PASSIVE_INCOME_DISTANCE.fallback())
                .controller(
                    Controllers.numberField(Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE))
                .availability(ctx ->
                    Boolean.TRUE.equals(
                        ctx.get(
                            SettingKey.of(
                                "watheextended.balance.adjustPassiveIncome", Boolean.class)))));

    /// MIN PASSIVE INCOME DISTANCE
    group.option(
        ConfigSettings.BALANCE_MIN_PASSIVE_INCOME.key(),
        option ->
            option
                .name(text("category.game.group.wathe_options.opt.min_passive_income"))
                .description(text("category.game.group.wathe_options.opt.min_passive_income.desc"))
                .defaultValue(ConfigSettings.BALANCE_MIN_PASSIVE_INCOME.fallback())
                .controller(
                    Controllers.numberField(Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE))
                .availability(ctx ->
                    Boolean.TRUE.equals(
                        ctx.get(
                            SettingKey.of(
                                "watheextended.balance.adjustPassiveIncome", Boolean.class)))));
  }

  // Extra Options
  private static void extraOptionsGroup(GroupBuilder group) {
    group
        .name(text("category.game.group.extra_options"))
        .description(text("category.game.group.extra_options.tooltip"))
        .collapsed(false);

    World world = MinecraftClient.getInstance().world;

    /// ENABLE WATHE MODIFIERS
    group.option(
        ConfigSettings.KINSWATHE_ENABLE_WATHE_MODIFY.key(),
        option ->
            option
                .name(text("category.game.group.extra_options.opt.wathetweaks"))
                .description(text("category.game.group.extra_options.opt.wathetweaks.desc"))
                .defaultValue(ConfigSettings.KINSWATHE_ENABLE_WATHE_MODIFY.fallback())
                .controller(Controllers.tickBox()));

    /// INITIAL CIVILIAN INCOME
    group.option(
        ConfigSettings.KINSWATHE_INITIAL_CIVILIAN_INCOME.key(),
        option ->
            option
                .name(text("category.game.group.extra_options.opt.initialcivilianincome"))
                .description(
                    text("category.game.group.extra_options.opt.initialcivilianincome.desc"))
                .defaultValue(ConfigSettings.KINSWATHE_INITIAL_CIVILIAN_INCOME.fallback())
                .controller(
                    Controllers.numberField(Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE))
                .availability(ctx ->
                    Boolean.TRUE.equals(
                        ctx.get(ConfigSettings.KINSWATHE_ENABLE_WATHE_MODIFY.key()))));

    /// INITIAL NEUTRAL INCOME
    group.option(
        ConfigSettings.KINSWATHE_INITIAL_NEUTRAL_INCOME.key(),
        option ->
            option
                .name(text("category.game.group.extra_options.opt.initialnnetralincome"))
                .description(
                    text("category.game.group.extra_options.opt.initialnnetralincome.desc"))
                .defaultValue(ConfigSettings.KINSWATHE_INITIAL_NEUTRAL_INCOME.fallback())
                .controller(
                    Controllers.numberField(Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE))
                .availability(ctx ->
                    Boolean.TRUE.equals(
                        ctx.get(ConfigSettings.KINSWATHE_ENABLE_WATHE_MODIFY.key()))));

    /// INITIAL KILLER INCOME
    group.option(
        ConfigSettings.KINSWATHE_INITIAL_KILLER_INCOME.key(),
        option ->
            option
                .name(text("category.game.group.extra_options.opt.initialkillerncome"))
                .description(text("category.game.group.extra_options.opt.initialkillerncome.desc"))
                .defaultValue(ConfigSettings.KINSWATHE_INITIAL_KILLER_INCOME.fallback())
                .controller(
                    Controllers.numberField(Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE))
                .availability(ctx ->
                    Boolean.TRUE.equals(
                        ctx.get(ConfigSettings.KINSWATHE_ENABLE_WATHE_MODIFY.key()))));

    /// KILL INCOME
    group.option(
        ConfigSettings.KINSWATHE_INCREASE_MONEY_WHEN_KILL.key(),
        option ->
            option
                .name(text("category.game.group.extra_options.opt.increasemoneywhenkilll"))
                .description(
                    text("category.game.group.extra_options.opt.increasemoneywhenkilll.desc"))
                .defaultValue(ConfigSettings.KINSWATHE_INCREASE_MONEY_WHEN_KILL.fallback())
                .controller(
                    Controllers.numberField(Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE))
                .availability(ctx ->
                    Boolean.TRUE.equals(
                        ctx.get(ConfigSettings.KINSWATHE_ENABLE_WATHE_MODIFY.key()))));

    /// ENABLE NOELLES ROLES MODIFIERS
    group.option(
        ConfigSettings.KINSWATHE_ENABLE_NOELLES_ROLES_MODIFY.key(),
        option ->
            option
                .name(text("category.game.group.extra_options.opt.noellestweaks"))
                .description(text("category.game.group.extra_options.opt.noellestweaks.desc"))
                .defaultValue(ConfigSettings.KINSWATHE_ENABLE_NOELLES_ROLES_MODIFY.fallback())
                .controller(Controllers.tickBox()));

    /// CONDUCTOR INSTINCT
    group.option(
        ConfigSettings.KINSWATHE_CONDUCTOR_INSTINCT_MODIFY.key(),
        option ->
            option
                .name(text("category.game.group.extra_options.opt.conductorinstinct"))
                .description(text("category.game.group.extra_options.opt.conductorinstinct.desc"))
                .defaultValue(ConfigSettings.KINSWATHE_CONDUCTOR_INSTINCT_MODIFY.fallback())
                .controller(Controllers.bool(true))
                .formatter(ConfigText::onOff)
                .availability(ctx ->
                    Boolean.TRUE.equals(
                        ctx.get(
                            ConfigSettings.KINSWATHE_ENABLE_NOELLES_ROLES_MODIFY.key()))));

    /// CORONER INSTINCT
    group.option(
        ConfigSettings.KINSWATHE_CORONER_INSTINCT_MODIFY.key(),
        option ->
            option
                .name(text("category.game.group.extra_options.opt.coronerinstinct"))
                .description(text("category.game.group.extra_options.opt.coronerinstinct.desc"))
                .defaultValue(ConfigSettings.KINSWATHE_CORONER_INSTINCT_MODIFY.fallback())
                .controller(Controllers.bool(true))
                .formatter(ConfigText::onOff)
                .availability(ctx ->
                    Boolean.TRUE.equals(
                        ctx.get(
                            ConfigSettings.KINSWATHE_ENABLE_NOELLES_ROLES_MODIFY.key()))));
  }
}
