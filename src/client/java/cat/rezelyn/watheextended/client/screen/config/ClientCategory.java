package cat.rezelyn.watheextended.client.screen.config;

import cat.rezelyn.watheextended.client.screen.ScreenUtils;

import cat.rezelyn.watheextended.client.WatheExtendedClientConfig;
import cat.rezelyn.watheextended.WatheExtendedServerConfig;


import cat.rezelyn.watheextended.network.ServerNetworking.isLoaded;
import cat.rezelyn.orelib.api.config.ConfigBuilder.CategoryBuilder;
import cat.rezelyn.orelib.api.config.ConfigBuilder.GroupBuilder;
import cat.rezelyn.orelib.api.controller.Controllers;
import cat.rezelyn.orelib.api.model.EntryDefinition;
import cat.rezelyn.orelib.api.setting.ResetPolicy;
import cat.rezelyn.orelib.api.setting.Validation;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;

import static cat.rezelyn.watheextended.client.screen.ScreenUtils.*;

public final class ClientCategory {

    private ClientCategory() {
    }

    public static void build(CategoryBuilder builder, boolean isOp) {
        builder.name(text("category.client")).description(text("category.client.tooltip"));

        // Player
        builder.entry(new EntryDefinition.FullWidthLabel(
                "category.client.label.player",
                text("category.client.label.player").styled(style -> style.withColor(0xAAAAAA)),
                Text.empty(),
                ctx -> true));

        /// PRONOUNS
        builder.option(WatheExtendedServerConfig.PRONOUNS.key(), option -> option
                .name(text("category.client.opt.pronouns"))
                .description(text("category.client.opt.pronouns.desc"))
                .defaultValue(WatheExtendedServerConfig.PRONOUNS.defaultValue())
                .currentSupplier(() -> {
                    var player = MinecraftClient.getInstance().player;
                    return player == null ? WatheExtendedServerConfig.PRONOUNS.defaultValue() : WatheExtendedServerConfig.PRONOUNS.clientValue(player.getUuid());
                })
                .reset(ResetPolicy.NONE, ctx -> null)
                .controller(Controllers.string())
                .validator(ClientCategory::pronouns));

        /// STREAMER MODE
        builder.option(WatheExtendedClientConfig.STREAMER_MODE.key(), option -> option
                .name(text("category.client.opt.streamermode"))
                .description(text("category.client.opt.streamermode.desc"))
                .binding(WatheExtendedClientConfig.STREAMER_MODE.defaultValue(), WatheExtendedClientConfig.STREAMER_MODE::get, WatheExtendedClientConfig.STREAMER_MODE::set)
                .controller(Controllers.bool(true))
                .formatter(ScreenUtils::onOff));

        // HUD
        builder.entry(new EntryDefinition.FullWidthLabel(
                "category.client.label.hud",
                text("category.client.label.hud").styled(style -> style.withColor(0xAAAAAA)),
                Text.empty(),
                ctx -> true));

        /// CHAT
        builder.option(WatheExtendedClientConfig.SHOW_CHAT_DURING_GAME.key(), option -> option
                .name(text("category.client.opt.showchat"))
                .description(text("category.client.opt.showchat.desc"))
                .binding(WatheExtendedClientConfig.SHOW_CHAT_DURING_GAME.defaultValue(), WatheExtendedClientConfig.SHOW_CHAT_DURING_GAME::get, WatheExtendedClientConfig.SHOW_CHAT_DURING_GAME::set)
                .controller(Controllers.bool(true))
                .formatter(ScreenUtils::onOff));

        /// STAMINA BAR
        if (isLoaded.KinsWathe) {
            builder.option(WatheExtendedClientConfig.STAMINA_BAR.key(), option -> option
                    .name(text("category.client.opt.staminabar"))
                    .description(text("category.client.opt.staminabar.desc"))
                    .availability(ctx -> WatheExtendedClientConfig.STAMINA_BAR.available())
                    .binding(WatheExtendedClientConfig.STAMINA_BAR.defaultValue(), WatheExtendedClientConfig.STAMINA_BAR::get, WatheExtendedClientConfig.STAMINA_BAR::set)
                    .controller(Controllers.bool(true))
                    .formatter(ScreenUtils::onOff));
        }

        // Instinct
        builder.entry(new EntryDefinition.FullWidthLabel(
                "category.client.label.instinct",
                text("category.client.label.instinct").styled(style -> style.withColor(0xAAAAAA)),
                Text.empty(),
                ctx -> true));

        /// HUD STYLE
        builder.option(WatheExtendedClientConfig.INSTINCT_HUD_STYLE.key(), option -> option
                .name(text("category.client.opt.instinct.hudstyle"))
                .description(text("category.client.opt.instinct.hudstyle.desc"))
                .binding(WatheExtendedClientConfig.INSTINCT_HUD_STYLE.defaultValue(), WatheExtendedClientConfig.INSTINCT_HUD_STYLE::get, WatheExtendedClientConfig.INSTINCT_HUD_STYLE::set)
                .controller(Controllers.selection(java.util.List.of("FULL", "HALF_LEFT", "HALF_RIGHT"),
                        value -> text("category.client.opt.instinct.hudstyle." + value.toLowerCase(java.util.Locale.ROOT)), true))
                .formatter(value -> text("category.client.opt.instinct.hudstyle." + value.toLowerCase(java.util.Locale.ROOT)))
                .validator(value -> choice(value, java.util.List.of("FULL", "HALF_LEFT", "HALF_RIGHT"))));

        /// HUD OPACITY
        builder.option(WatheExtendedClientConfig.INSTINCT_HUD_OPACITY.key(), option -> option
                .name(text("category.client.opt.instinct.hudopacity"))
                .description(text("category.client.opt.instinct.hudopacity.desc"))
                .binding(WatheExtendedClientConfig.INSTINCT_HUD_OPACITY.defaultValue(), WatheExtendedClientConfig.INSTINCT_HUD_OPACITY::get, WatheExtendedClientConfig.INSTINCT_HUD_OPACITY::set)
                .controller(Controllers.numberSlider(Float.class, 0.0f, 1.0f, 0.01f, false))
                .formatter(ScreenUtils::percent)
                .validator(value -> range(value, 0.0f, 1.0f)));

        /// ALWAYS SHOW HUD
        builder.option(WatheExtendedClientConfig.ALWAYS_SHOW_INSTINCT_HUD.key(), option -> option
                .name(text("category.client.opt.instinct.hudalwaysshow"))
                .description(text("category.client.opt.instinct.hudalwaysshow.desc"))
                .binding(WatheExtendedClientConfig.ALWAYS_SHOW_INSTINCT_HUD.defaultValue(), WatheExtendedClientConfig.ALWAYS_SHOW_INSTINCT_HUD::get, WatheExtendedClientConfig.ALWAYS_SHOW_INSTINCT_HUD::set)
                .controller(Controllers.bool(true))
                .formatter(ScreenUtils::onOff));

        // Keybinds
        builder.entry(new EntryDefinition.FullWidthLabel(
                "category.client.label.keybinds",
                text("category.client.label.keybinds").styled(style -> style.withColor(0xAAAAAA)),
                Text.empty(),
                ctx -> true));

        /// INSTINCT MODE
        builder.option(WatheExtendedClientConfig.INSTINCT_MODE.key(), option -> option
                .name(text("category.client.opt.instinctmode"))
                .description(text("category.client.opt.instinctmode.desc"))
                .binding(WatheExtendedClientConfig.INSTINCT_MODE.defaultValue(), WatheExtendedClientConfig.INSTINCT_MODE::get, WatheExtendedClientConfig.INSTINCT_MODE::set)
                .controller(Controllers.cycling(java.util.List.of("HOLD", "TOGGLE"),
                        value -> text("text." + value.toLowerCase(java.util.Locale.ROOT))))
                .formatter(value -> text("text." + value.toLowerCase(java.util.Locale.ROOT)))
                .validator(value -> choice(value, java.util.List.of("HOLD", "TOGGLE"))));

        /// PRONE MODE
        builder.option(WatheExtendedClientConfig.PRONE_MODE.key(), option -> option
                .name(text("category.client.opt.pronemode"))
                .description(text("category.client.opt.pronemode.desc"))
                .binding(WatheExtendedClientConfig.PRONE_MODE.defaultValue(), WatheExtendedClientConfig.PRONE_MODE::get, WatheExtendedClientConfig.PRONE_MODE::set)
                .controller(Controllers.cycling(java.util.List.of("HOLD", "TOGGLE"),
                        value -> text("text." + value.toLowerCase(java.util.Locale.ROOT))))
                .formatter(value -> text("text." + value.toLowerCase(java.util.Locale.ROOT)))
                .validator(value -> choice(value, java.util.List.of("HOLD", "TOGGLE"))));

        // Visual
        builder.entry(
                new EntryDefinition.FullWidthLabel(
                        "category.client.label.visual",
                        text("category.client.label.visual").styled(style -> style.withColor(0xAAAAAA)),
                        Text.empty(),
                        ctx -> true));

        /// SCREENSHAKE
        builder.option(WatheExtendedClientConfig.SCREEN_SHAKE.key(), option -> option
                .name(text("category.client.opt.screenshake"))
                .description(text("category.client.opt.screenshake.desc"))
                .availability(ctx -> WatheExtendedClientConfig.SCREEN_SHAKE.available())
                .binding(WatheExtendedClientConfig.SCREEN_SHAKE.defaultValue(), WatheExtendedClientConfig.SCREEN_SHAKE::get, WatheExtendedClientConfig.SCREEN_SHAKE::set)
                .controller(Controllers.bool(true))
                .formatter(ScreenUtils::onOff));

        /// FOG
        builder.option(WatheExtendedClientConfig.SHOW_FOG.key(), option -> option
                .name(text("category.client.opt.fog"))
                .description(text("category.client.opt.fog.desc"))
                .binding(WatheExtendedClientConfig.SHOW_FOG.defaultValue(), WatheExtendedClientConfig.SHOW_FOG::get, WatheExtendedClientConfig.SHOW_FOG::set)
                .controller(Controllers.bool(true))
                .formatter(ScreenUtils::onOff));

        /// HUD
        builder.option(WatheExtendedClientConfig.SHOW_WATHE_HUD.key(), option -> option
                .name(text("category.client.opt.hud"))
                .description(text("category.client.opt.hud.desc"))
                .binding(WatheExtendedClientConfig.SHOW_WATHE_HUD.defaultValue(), WatheExtendedClientConfig.SHOW_WATHE_HUD::get, WatheExtendedClientConfig.SHOW_WATHE_HUD::set)
                .controller(Controllers.bool(true))
                .formatter(ScreenUtils::onOff));

        /// SNOWFLAKES
        builder.option(WatheExtendedClientConfig.SHOW_SNOWFLAKES.key(), option -> option
                .name(text("category.client.opt.snowflakes"))
                .description(text("category.client.opt.snowflakes.desc"))
                .binding(WatheExtendedClientConfig.SHOW_SNOWFLAKES.defaultValue(), WatheExtendedClientConfig.SHOW_SNOWFLAKES::get, WatheExtendedClientConfig.SHOW_SNOWFLAKES::set)
                .controller(Controllers.bool(true))
                .formatter(ScreenUtils::onOff));

        /// ULTRA PERFORMANCE MODE
        // @todo: fix ultra performance mode not working properly
        builder.option(WatheExtendedClientConfig.ULTRA_PERF_MODE.key(), option -> option
                .name(text("category.client.opt.ultraperfmode"))
                .description(text("category.client.opt.ultraperfmode.desc"))
                .availability(ctx -> WatheExtendedClientConfig.ULTRA_PERF_MODE.available())
                .binding(WatheExtendedClientConfig.ULTRA_PERF_MODE.defaultValue(), WatheExtendedClientConfig.ULTRA_PERF_MODE::get, WatheExtendedClientConfig.ULTRA_PERF_MODE::set)
                .controller(Controllers.bool(true))
                .formatter(ScreenUtils::onOff)
                .availability(ctx -> false));

        if (isOp) {
            builder.group("client.debug", ClientCategory::buildDebugGroup);
        }
    }

    // Debug
    private static void buildDebugGroup(GroupBuilder group) {
        group.name(text("category.client.group.debug").styled(style -> style.withColor(0xFF5555)))
                .description(text("category.client.group.debug.tooltip"))
                .collapsed(false)

                /// SHOW AREA BOUNDARIES
                .option(WatheExtendedClientConfig.SHOW_BOX_BOUNDARIES.key(), option -> option
                        .name(text("category.client.group.debug.opt.showboxboundaries"))
                        .description(text("category.client.group.debug.opt.showboxboundaries.desc"))
                        .binding(WatheExtendedClientConfig.SHOW_BOX_BOUNDARIES.defaultValue(), WatheExtendedClientConfig.SHOW_BOX_BOUNDARIES::get, WatheExtendedClientConfig.SHOW_BOX_BOUNDARIES::set)
                        .controller(Controllers.bool(true))
                        .formatter(ScreenUtils::onOff))

                /// SHOW SPAWN POSITIONS
                .option(WatheExtendedClientConfig.SHOW_SPAWN_POSITIONS.key(), option -> option
                        .name(text("category.client.group.debug.opt.showspawnpositions"))
                        .description(text("category.client.group.debug.opt.showspawnpositions.desc"))
                        .binding(WatheExtendedClientConfig.SHOW_SPAWN_POSITIONS.defaultValue(), WatheExtendedClientConfig.SHOW_SPAWN_POSITIONS::get, WatheExtendedClientConfig.SHOW_SPAWN_POSITIONS::set)
                        .controller(Controllers.bool(true))
                        .formatter(ScreenUtils::onOff))

                /// SHOW RTP SLOTS
                .option(WatheExtendedClientConfig.SHOW_RTP_SLOTS.key(), option -> option
                        .name(text("category.client.group.debug.opt.showrtpslots"))
                        .description(text("category.client.group.debug.opt.showrtpslots.desc"))
                        .binding(WatheExtendedClientConfig.SHOW_RTP_SLOTS.defaultValue(), WatheExtendedClientConfig.SHOW_RTP_SLOTS::get, WatheExtendedClientConfig.SHOW_RTP_SLOTS::set)
                        .controller(Controllers.bool(true))
                        .formatter(ScreenUtils::onOff))

                /// SHOW ROOM KEYS ASSIGEMENTS
                .option(WatheExtendedClientConfig.SHOW_KEY_ASSIGNMENTS.key(), option -> option
                        .name(text("category.client.group.debug.opt.showkeyassignments"))
                        .description(text("category.client.group.debug.opt.showkeyassignments.desc"))
                        .binding(WatheExtendedClientConfig.SHOW_KEY_ASSIGNMENTS.defaultValue(), WatheExtendedClientConfig.SHOW_KEY_ASSIGNMENTS::get, WatheExtendedClientConfig.SHOW_KEY_ASSIGNMENTS::set)
                        .controller(Controllers.bool(true))
                        .formatter(ScreenUtils::onOff));
    }

    private static Validation<String> pronouns(String value) {
        String trimmed = value.strip();
        return trimmed.length() <= 32
                ? Validation.accepted(trimmed)
                : Validation.rejected(Text.literal("Pronouns must be 32 characters or fewer."));
    }
}
