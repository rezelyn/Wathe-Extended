package cat.rezelyn.watheextended.client.screen.config;

import cat.rezelyn.orelib.api.config.ConfigBuilder.CategoryBuilder;
import cat.rezelyn.orelib.api.config.ConfigBuilder.GroupBuilder;
import cat.rezelyn.orelib.api.controller.Controllers;
import cat.rezelyn.orelib.api.model.EntryDefinition;
import cat.rezelyn.watheextended.WatheExtendedServerConfig;
import cat.rezelyn.watheextended.api.ModifiersDisplay;
import cat.rezelyn.watheextended.api.ModifiersId;
import cat.rezelyn.watheextended.client.screen.ScreenUtils;
import cat.rezelyn.watheextended.network.ServerNetworking.isLoaded;
import net.minecraft.text.Text;

import java.util.Map;

import static cat.rezelyn.watheextended.client.screen.ScreenUtils.*;

public final class ModifiersCategory {

    private ModifiersCategory() {
    }

    public static void build(CategoryBuilder builder) {
        builder.name(text("category.modifiers")).description(text("category.modifiers.tooltip"));

        try {
            if (ModifiersId.get().isEmpty()) {
                builder.entry(new EntryDefinition.FullWidthLabel(
                        "category.modifiers.empty",
                        text("category.modifiers.empty").styled(style -> style.withColor(0xFF5555)),
                        Text.empty(),
                        ctx -> true));
            } else {
                Map<String, ModifiersDisplay.ModifierDisplay> modifierName = ModifiersDisplay.get();

                for (String id : ModifiersId.get()) {
                    ModifiersDisplay.ModifierDisplay display = modifierName.get(id);

                    boolean enabledByDefault = !WatheExtendedServerConfig.HML_DISABLED_MODIFIERS.fallback().contains(id);
                    var chance = WatheExtendedServerConfig.modifierChance(id);

                    Text label = (display != null
                            ? display.display().copy().styled(style -> style.withColor(display.color()))
                            : Text.literal(ModifiersDisplay.prettyName(id)));

                    // Modifiers
                    builder.group("modifiers." + id, group -> {
                        group.name(label)
                                .description(Text.empty())
                                .collapsed(true);

                        /// STATE
                        group.option(WatheExtendedServerConfig.modifierEnabledKey(id), option -> option
                                .name(text("text.enabled"))
                                .description(Text.literal(id).styled(style -> style.withColor(0x505050)))
                                .defaultValue(enabledByDefault)
                                .controller(Controllers.bool(true))
                                .formatter(ScreenUtils::onOff));

                        /// CHANCE
                        group.option(chance.key(), option -> option
                                .name(text("text.chance"))
                                .description(text("category.modifiers.chance.desc"))
                                .availability(ctx -> Boolean.TRUE.equals(ctx.get(WatheExtendedServerConfig.modifierEnabledKey(id))))
                                .defaultValue(chance.fallback())
                                .controller(Controllers.numberSlider(Float.class, 0.0f, 1.0f, 0.01f, false))
                                .formatter(ScreenUtils::percent)
                                .validator(value -> range(value, 0.0f, 1.0f)));

                        /// OPTIONS
                        modifierOptions(id, group);
                    });
                }
            }
        } catch (Throwable t) {
            builder.entry(new EntryDefinition.FullWidthLabel(
                    "category.modifiers.error",
                    text("category.modifiers.error").styled(style -> style.withColor(0xFF5555)),
                    Text.empty(),
                    ctx -> true));
        }
    }

    private static void modifierOptions(String id, GroupBuilder builder) {
        switch (id) {

            // Introverted
            case "watheextended:introverted" -> {

                /// CROWD COUNT
                builder.option(WatheExtendedServerConfig.INTROVERTED_CROWD_COUNT.key(), option -> option
                        .name(text("category.modifiers.opt.introverted.crowdcount"))
                        .description(text("category.modifiers.opt.introverted.crowdcount.desc"))
                        .defaultValue(WatheExtendedServerConfig.INTROVERTED_CROWD_COUNT.fileDefault())
                        .controller(Controllers.numberField(Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)));

                /// CROWD RANGE
                builder.option(WatheExtendedServerConfig.INTROVERTED_CROWD_RANGE.key(), option -> option
                        .name(text("category.modifiers.opt.introverted.crowdrange"))
                        .description(text("category.modifiers.opt.introverted.crowdrange.desc"))
                        .defaultValue(WatheExtendedServerConfig.INTROVERTED_CROWD_RANGE.fileDefault())
                        .controller(Controllers.numberField(Float.class, -Float.MAX_VALUE, Float.MAX_VALUE))
                        .formatter(value -> Text.literal(ScreenUtils.format(value)))
                        .validator(value -> range(value, -Float.MAX_VALUE, Float.MAX_VALUE)));

                /// IN CROWD DRAIN MULTIPLIER
                builder.option(WatheExtendedServerConfig.INTROVERTED_CROWD_DRAIN_MULTIPLIER.key(), option -> option
                        .name(text("category.modifiers.opt.introverted.crowddrainmultiplier"))
                        .description(text("category.modifiers.opt.introverted.crowddrainmultiplier.desc"))
                        .defaultValue(WatheExtendedServerConfig.INTROVERTED_CROWD_DRAIN_MULTIPLIER.fileDefault())
                        .controller(Controllers.numberSlider(Float.class, 0.0f, 2.0f, 0.01f, false))
                        .formatter(ScreenUtils::percent)
                        .validator(value -> range(value, 0.0f, 2.0f)));

                /// ALONE DRAIN MULTIPLIER
                builder.option(WatheExtendedServerConfig.INTROVERTED_ALONE_DRAIN_MULTIPLIER.key(), option -> option
                        .name(text("category.modifiers.opt.introverted.alonedrainmultiplier"))
                        .description(text("category.modifiers.opt.introverted.alonedrainmultiplier.desc"))
                        .defaultValue(WatheExtendedServerConfig.INTROVERTED_ALONE_DRAIN_MULTIPLIER.fileDefault())
                        .controller(Controllers.numberSlider(Float.class, 0.0f, 2.0f, 0.01f, false))
                        .formatter(ScreenUtils::percent)
                        .validator(value -> range(value, 0.0f, 2.0f)));
            }

            // Taxed
            case "watheextended:taxed" -> {

                /// INCOME PENALTY
                builder.option(WatheExtendedServerConfig.TAXED_COIN_REDUCTION.key(), option -> option
                        .name(text("category.modifiers.opt.taxed.coinreduction"))
                        .description(text("category.modifiers.opt.taxed.coinreduction.desc"))
                        .defaultValue(WatheExtendedServerConfig.TAXED_COIN_REDUCTION.fileDefault())
                        .controller(Controllers.numberSlider(Float.class, 0.0f, 1.0f, 0.01f, false))
                        .formatter(ScreenUtils::percent)
                        .validator(value -> range(value, 0.0f, 1.0f)));

                /// KILL AMOUNT THRESHOLD
                builder.option(WatheExtendedServerConfig.TAXED_KILL_THRESHOLD.key(), option -> option
                        .name(text("category.modifiers.opt.taxed.killthreshold"))
                        .description(text("category.modifiers.opt.taxed.killthreshold.desc"))
                        .defaultValue(WatheExtendedServerConfig.TAXED_KILL_THRESHOLD.fileDefault())
                        .controller(Controllers.numberField(Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)));

                /// KILL TIME WINDOW
                builder.option(WatheExtendedServerConfig.TAXED_KILL_WINDOW_SECONDS.key(), option -> option
                        .name(text("category.modifiers.opt.taxed.killwindowseconds"))
                        .description(text("category.modifiers.opt.taxed.killwindowseconds.desc"))
                        .defaultValue(WatheExtendedServerConfig.TAXED_KILL_WINDOW_SECONDS.fileDefault())
                        .controller(Controllers.numberField(Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)));
            }

            // Adaptive
            case "watheextended:adaptive" -> {

                /// INCOME REDUCTION
                builder.option(WatheExtendedServerConfig.ADAPTIVE_PENALTY_REDUCTION.key(), option -> option
                        .name(text("category.modifiers.opt.adaptive.penaltyreduction"))
                        .description(text("category.modifiers.opt.adaptive.penaltyreduction.desc"))
                        .defaultValue(WatheExtendedServerConfig.ADAPTIVE_PENALTY_REDUCTION.fileDefault())
                        .controller(Controllers.numberSlider(Float.class, 0.0f, 1.0f, 0.01f, false))
                        .formatter(ScreenUtils::percent)
                        .validator(value -> range(value, 0.0f, 1.0f)));

                /// INCOME BONUS
                builder.option(WatheExtendedServerConfig.ADAPTIVE_BONUS_MULTIPLIER.key(), option -> option
                        .name(text("category.modifiers.opt.adaptive.bonusmultiplier"))
                        .description(text("category.modifiers.opt.adaptive.bonusmultiplier.desc"))
                        .defaultValue(WatheExtendedServerConfig.ADAPTIVE_BONUS_MULTIPLIER.fileDefault())
                        .controller(Controllers.numberSlider(Float.class, 0.0f, 1.0f, 0.01f, false))
                        .formatter(ScreenUtils::percent)
                        .validator(value -> range(value, 0.0f, 1.0f)));
            }

            // Haunted
            case "watheextended:haunted" -> {

                /// VOICES MAX DISTANCE MULTIPLIER
                builder.option(WatheExtendedServerConfig.HAUNTED_VOICES_MAX_DISTANCE_MULTIPLIER.key(), option -> option
                        .name(text("category.modifiers.opt.haunted.voicesmaxdistancemultiplier"))
                        .description(text("category.modifiers.opt.haunted.voicesmaxdistancemultiplier.desc"))
                        .defaultValue(WatheExtendedServerConfig.HAUNTED_VOICES_MAX_DISTANCE_MULTIPLIER.fileDefault())
                        .controller(Controllers.numberSlider(Float.class, 0.0f, 2.0f, 0.01f, false))
                        .formatter(ScreenUtils::percent)
                        .validator(value -> range(value, 0.0f, 2.0f)));

                /// ALLOW KILLERS TO HAUNT
                builder.option(WatheExtendedServerConfig.HAUNTED_ALLOW_KILLERS_TO_HAUNT.key(), option -> option
                        .name(text("category.modifiers.opt.haunted.allowkillerstohaunt"))
                        .description(text("category.modifiers.opt.haunted.allowkillerstohaunt.desc"))
                        .defaultValue(WatheExtendedServerConfig.HAUNTED_ALLOW_KILLERS_TO_HAUNT.fileDefault())
                        .controller(Controllers.bool(true))
                        .formatter(ScreenUtils::onOff));
            }

            // Guesser
            case "noellesroles:guesser" -> {
                if (!isLoaded.NoellesRoles) return;

                /// ALLOW CIVILIAN GUESSERS
                builder.option(WatheExtendedServerConfig.NOELLESROLES_ALLOW_CIVILLIAN_GUESSERS.key(), option -> option
                        .name(text("category.modifiers.opt.guesser.allowcivillian"))
                        .description(text("category.modifiers.opt.guesser.allowcivillian.desc"))
                        .defaultValue(WatheExtendedServerConfig.NOELLESROLES_ALLOW_CIVILLIAN_GUESSERS.fallback())
                        .controller(Controllers.bool(true))
                        .formatter(ScreenUtils::onOff));

                /// CAN USE INSTINCT
                // @todo: add compat with limited instinct
                builder.option(WatheExtendedServerConfig.NOELLESROLES_GUESSER_CAN_USE_INSTINCT.key(), option -> option
                        .name(text("category.roles.opt.guesser.canuseinstinct"))
                        .description(text("category.roles.opt.guesser.canuseinstinct.desc"))
                        .defaultValue(WatheExtendedServerConfig.NOELLESROLES_GUESSER_CAN_USE_INSTINCT.fallback())
                        .controller(Controllers.bool(true)).formatter(ScreenUtils::onOff)
                        .availability(ctx -> false));

                /// WRONG GUESS MODE
                builder.option(WatheExtendedServerConfig.NOELLESROLES_GUESSER_DIES_AFTER_INCORRECT_GUESS.key(), option -> option
                        .name(text("category.modifiers.opt.guesser.wrongguessmode"))
                        .description(text("category.modifiers.opt.guesser.wrongguessmode.desc"))
                        .defaultValue(WatheExtendedServerConfig.NOELLESROLES_GUESSER_DIES_AFTER_INCORRECT_GUESS.fallback())
                        .controller(Controllers.selection(java.util.List.of("none", "death", "explode"),
                                value -> Text.literal(value.toUpperCase()), true))
                        .formatter(value -> Text.literal(value.toUpperCase()))
                        .validator(value -> choice(value, java.util.List.of("none", "death", "explode"))));
            }

            // Lovers
            case "stupid_express:lovers" -> {
                if (!isLoaded.StupidExpress) return;

                /// FORBIDDEN LOVERS
                builder.option(WatheExtendedServerConfig.FORBIDDEN_LOVERS.key(), option -> option
                        .name(text("category.modifiers.opt.lovers.forbidden"))
                        .description(text("category.modifiers.opt.lovers.forbidden.desc"))
                        .defaultValue(WatheExtendedServerConfig.FORBIDDEN_LOVERS.defaultValue())
                        .controller(Controllers.bool(true))
                        .formatter(ScreenUtils::onOff));

                /// FORBIDDEN LOVERS CHANCE
                builder.option(WatheExtendedServerConfig.FORBIDDEN_LOVERS_CHANCE.key(), option -> option
                        .name(text("category.modifiers.opt.lovers.forbidden.chance"))
                        .description(text("category.modifiers.opt.lovers.forbidden.chance.desc"))
                        .defaultValue(WatheExtendedServerConfig.FORBIDDEN_LOVERS_CHANCE.fileDefault())
                        .controller(Controllers.numberSlider(Float.class, 0.0f, 1.0f, 0.01f, false))
                        .availability(ctx -> Boolean.TRUE.equals(ctx.get(WatheExtendedServerConfig.FORBIDDEN_LOVERS.key())))
                        .formatter(ScreenUtils::percent)
                        .validator(value -> range(value, 0.0f, 1.0f)));

                /// GLOW TO EACH-OTHER
                builder.option(WatheExtendedServerConfig.STUPIDEXPRESS_LOVERS_GLOW_TO_EACHOTHER.key(), option -> option
                        .name(text("category.modifiers.opt.lovers.glowtoeachother"))
                        .description(text("category.modifiers.opt.lovers.glowtoeachother.desc"))
                        .defaultValue(WatheExtendedServerConfig.STUPIDEXPRESS_LOVERS_GLOW_TO_EACHOTHER.fallback())
                        .controller(Controllers.bool(true))
                        .formatter(ScreenUtils::onOff));

                /// KNOW IMMEDIATELY
                builder.option(WatheExtendedServerConfig.STUPIDEXPRESS_LOVERS_KNOW_IMMEDIATELY.key(), option -> option
                        .name(text("category.modifiers.opt.lovers.knowimmediately"))
                        .description(text("category.modifiers.opt.lovers.knowimmediately.desc"))
                        .defaultValue(WatheExtendedServerConfig.STUPIDEXPRESS_LOVERS_KNOW_IMMEDIATELY.fallback())
                        .controller(Controllers.bool(true))
                        .formatter(ScreenUtils::onOff));

                /// WIN WITH KILLERS
                builder.option(WatheExtendedServerConfig.STUPIDEXPRESS_LOVERS_WIN_WITH_KILLERS.key(), option -> option
                        .name(text("category.modifiers.opt.lovers.winwithkillers"))
                        .description(text("category.modifiers.opt.lovers.winwithkillers.desc"))
                        .defaultValue(WatheExtendedServerConfig.STUPIDEXPRESS_LOVERS_WIN_WITH_KILLERS.fallback())
                        .controller(Controllers.bool(true))
                        .availability(ctx -> Boolean.FALSE.equals(ctx.get(WatheExtendedServerConfig.FORBIDDEN_LOVERS.key())))
                        .formatter(ScreenUtils::onOff));

                /// WIN WITH CIVILIANS
                builder.option(WatheExtendedServerConfig.STUPIDEXPRESS_LOVERS_WIN_WITH_CIVILIANS.key(), option -> option
                        .name(text("category.modifiers.opt.lovers.winwithcivilians"))
                        .description(text("category.modifiers.opt.lovers.winwithcivilians.desc"))
                        .defaultValue(WatheExtendedServerConfig.STUPIDEXPRESS_LOVERS_WIN_WITH_CIVILIANS.fallback())
                        .controller(Controllers.bool(true))
                        .availability(ctx -> Boolean.FALSE.equals(ctx.get(WatheExtendedServerConfig.FORBIDDEN_LOVERS.key())))
                        .formatter(ScreenUtils::onOff));
            }

            // Allergic
            case "starexpress:allergic" -> {
                if (!isLoaded.StarExpress) return;

                /// NOTHING CHANCE
                builder.option(WatheExtendedServerConfig.STAREXPRESS_NOTHING_CHANCE.key(), option -> option
                        .name(text("category.modifiers.opt.allergic.nothingchance"))
                        .description(text("category.modifiers.opt.allergic.nothingchance.desc"))
                        .defaultValue(WatheExtendedServerConfig.STAREXPRESS_NOTHING_CHANCE.fallback())
                        .controller(Controllers.numberField(Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)));

                /// INSTINCT CHANCE
                builder.option(WatheExtendedServerConfig.STAREXPRESS_INSTINCT_CHANCE.key(), option -> option
                        .name(text("category.modifiers.opt.allergic.instinctchance"))
                        .description(text("category.modifiers.opt.allergic.instinctchance.desc"))
                        .defaultValue(WatheExtendedServerConfig.STAREXPRESS_INSTINCT_CHANCE.fallback())
                        .controller(Controllers.numberField(Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)));

                /// DEFENSE SHIELD CHANCE
                builder.option(WatheExtendedServerConfig.STAREXPRESS_ARMOR_CHANCE.key(), option -> option
                        .name(text("category.modifiers.opt.allergic.armorchance"))
                        .description(text("category.modifiers.opt.allergic.armorchance.desc"))
                        .defaultValue(WatheExtendedServerConfig.STAREXPRESS_ARMOR_CHANCE.fallback())
                        .controller(Controllers.numberField(Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)));

                /// POISON CHANCE
                builder.option(WatheExtendedServerConfig.STAREXPRESS_POISON_CHANCE.key(), option -> option
                        .name(text("category.modifiers.opt.allergic.poisonchance"))
                        .description(text("category.modifiers.opt.allergic.poisonchance.desc"))
                        .defaultValue(WatheExtendedServerConfig.STAREXPRESS_POISON_CHANCE.fallback())
                        .controller(Controllers.numberField(Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)));

                /// INSTINCT DURATION
                builder.option(WatheExtendedServerConfig.STAREXPRESS_INSTINCT_DURATION.key(), option -> option
                        .name(text("category.modifiers.opt.allergic.instinctduration"))
                        .description(text("category.modifiers.opt.allergic.instinctduration.desc"))
                        .defaultValue(WatheExtendedServerConfig.STAREXPRESS_INSTINCT_DURATION.fallback())
                        .controller(Controllers.numberSlider(Integer.class, 0, 10, 1, false))
                        .formatter(value -> Text.literal(String.format(java.util.Locale.ROOT, "%ds", value)))
                        .validator(value -> range(value, 0, 10)));
            }
        }
    }
}
