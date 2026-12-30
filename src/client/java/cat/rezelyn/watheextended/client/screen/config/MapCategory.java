package cat.rezelyn.watheextended.client.screen.config;

import cat.rezelyn.watheextended.client.screen.ScreenUtils;

import cat.rezelyn.watheextended.client.WatheExtendedClientConfig;
import cat.rezelyn.watheextended.WatheExtendedServerConfig;


import cat.rezelyn.orelib.api.config.ConfigBuilder.CategoryBuilder;
import cat.rezelyn.orelib.api.config.ConfigBuilder.GroupBuilder;
import cat.rezelyn.orelib.api.controller.Controller;
import cat.rezelyn.orelib.api.controller.Controllers;
import cat.rezelyn.orelib.api.setting.ResetPolicy;
import cat.rezelyn.orelib.api.setting.Validation;
import cat.rezelyn.orelib.client.widget.OreLabel;
import cat.rezelyn.watheextended.component.WatheExtendedWorldComponent;
import cat.rezelyn.watheextended.game.utils.TeleportationSlot;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;
import net.minecraft.world.World;

import java.util.LinkedHashMap;
import java.util.Map;

import static cat.rezelyn.watheextended.client.screen.ScreenUtils.*;

public final class MapCategory {

    private MapCategory() {
    }

    public static void build(CategoryBuilder builder) {
        builder.name(text("category.map.title")).description(text("category.map.tooltip"));

        /// WORLD PROTECTION
        builder.option(WatheExtendedServerConfig.BLOCK_PROTECTION.key(), option -> option
                .name(text("category.map.opt.worldprotection"))
                .description(text("category.map.opt.worldprotection.desc"))
                .defaultValue(WatheExtendedServerConfig.BLOCK_PROTECTION.defaultValue())
                .controller(Controllers.bool(true))
                .formatter(ScreenUtils::onOff));

        /// RTP
        builder.option(WatheExtendedServerConfig.RTP_ENABLED.key(), option -> option
                .name(text("category.map.opt.rtp"))
                .description(text("category.map.opt.rtp.desc"))
                .defaultValue(WatheExtendedServerConfig.RTP_ENABLED.defaultValue())
                .controller(Controllers.bool(true))
                .formatter(ScreenUtils::onOff));

        /// ITEM BOUNDS CHECK
        builder.option(WatheExtendedServerConfig.ITEM_BOUNDS_CHECK.key(), option -> option
                .name(text("category.map.opt.itemboundscheck"))
                .description(text("category.map.opt.itemboundscheck.desc"))
                .defaultValue(WatheExtendedServerConfig.ITEM_BOUNDS_CHECK.defaultValue())
                .controller(Controllers.bool(true))
                .formatter(ScreenUtils::onOff));

        /// JUMP MODE
        builder.option(WatheExtendedServerConfig.JUMP_MODE.key(), option -> option
                .name(text("category.map.opt.jumpmode"))
                .description(text("category.map.opt.jumpmode.desc"))
                .defaultValue(WatheExtendedServerConfig.JUMP_MODE.fileDefault())
                .controller(Controllers.selection(java.util.List.of("DEFAULT", "LOBBY", "EVERYWHERE"),
                        value -> text("category.map.opt.jumpmode." + value.toLowerCase(java.util.Locale.ROOT)), true))
                .formatter(value -> text("category.map.opt.jumpmode." + value.toLowerCase(java.util.Locale.ROOT)))
                .validator(value -> choice(value, java.util.List.of("DEFAULT", "LOBBY", "EVERYWHERE"))));

        /// AUTOSTART COOLDOWN
        builder.option(WatheExtendedServerConfig.COMMAND_AUTO_START.key(), option -> option
                .name(text("category.map.opt.autostart"))
                .description(text("category.map.opt.autostart.desc"))
                .defaultValue(WatheExtendedServerConfig.COMMAND_AUTO_START.fallback())
                .controller(Controllers.numberSlider(Integer.class, 0, 60, 1, false))
                .formatter(value -> Text.literal(String.format(java.util.Locale.ROOT, "%ds", value)))
                .validator(value -> range(value, 0, 60)));

        // Map effect
        builder.group("map.mapEffect", mapEffect -> {
            mapEffect.name(text("category.map.group.map_effect")).description(text("category.map.group.map_effect.tooltip"));

            /// ROUND DURATION
            mapEffect.option(WatheExtendedServerConfig.MAP_DURATION.key(), option -> option
                    .name(text("category.map.group.map_effect.opt.duration"))
                    .description(text("category.map.group.map_effect.opt.duration.desc"))
                    .defaultValue(WatheExtendedServerConfig.MAP_DURATION.defaultValue())
                    .controller(Controllers.numberSlider(Integer.class, 1, 60, 1, false))
                    .formatter(value -> Text.literal(value + "m"))
                    .validator(value -> range(value, 1, 60)));

            /// GAMEMODE
            mapEffect.option(WatheExtendedServerConfig.MAP_GAME_MODE.key(), option -> option
                    .name(text("category.map.group.map_effect.opt.gamemode"))
                    .description(text("category.map.group.map_effect.opt.gamemode.desc"))
                    .defaultValue(WatheExtendedServerConfig.MAP_GAME_MODE.defaultValue())
                    .controller(Controllers.selection(java.util.List.of(
                            "MODDED_MURDER", "MODDED_SECRET_MURDER", "MURDER", "LOOSE_ENDS", "SECRET_MURDER", "DISCOVERY"),
                            value -> text("category.map.group.map_effect.opt.gamemode." + value.toLowerCase(java.util.Locale.ROOT)), true))
                    .formatter(value -> text("category.map.group.map_effect.opt.gamemode." + value.toLowerCase(java.util.Locale.ROOT)))
                    .validator(value -> choice(value, java.util.List.of(
                            "MODDED_MURDER", "MODDED_SECRET_MURDER", "MURDER", "LOOSE_ENDS", "SECRET_MURDER", "DISCOVERY"))));

            /// SECRET MURDER ROUND CHANCE
            mapEffect.option(WatheExtendedServerConfig.SECRET_MURDER_CHANCE.key(), option -> option
                    .name(text("category.map.group.map_effect.opt.secretmurder"))
                    .description(text("category.map.group.map_effect.opt.secretmurder.desc"))
                    .defaultValue(WatheExtendedServerConfig.SECRET_MURDER_CHANCE.fallback())
                    .controller(Controllers.numberSlider(Integer.class, 0, 100, 1, false))
                    .formatter(value -> Text.literal(String.format(java.util.Locale.ROOT, "%d%%", value)))
                    .validator(value -> range(value, 0, 100)));

            /// GAME TIME
            mapTimeOption(mapEffect, "time");

            /// LOBBY TIME
            mapTimeOption(mapEffect, "lobbytime");

            /// USE GENERIC MAP EFFECT
            mapEffect.option(WatheExtendedServerConfig.MAP_GENERIC.key(), option -> option
                    .name(text("category.map.group.map_effect.opt.generic"))
                    .description(text("category.map.group.map_effect.opt.generic.desc"))
                    .defaultValue(WatheExtendedServerConfig.MAP_GENERIC.defaultValue())
                    .controller(Controllers.bool(true))
                    .formatter(ScreenUtils::onOff));
        });

        // Variables
        builder.group("map.variables", group -> {
            group.name(text("category.map.group.variables"))
                    .description(text("category.map.group.variables.tooltip"))
                    .collapsed(true);

            /// LOBBY AREA
            group.option(WatheExtendedServerConfig.COMMAND_LOBBY_AREA.key(), option -> option
                    .name(text("category.map.group.variables.opt.lobbyarea"))
                    .description(text("category.map.group.variables.opt.lobbyarea.desc").styled(style -> style.withColor(0x757575)))
                    .defaultValue(WatheExtendedServerConfig.COMMAND_LOBBY_AREA.fallback())
                    .controller(Controllers.string())
                    .validator(value -> coordinates(value, 6, false)));

            /// PLAY AREA
            group.option(WatheExtendedServerConfig.COMMAND_PLAY_AREA.key(), option -> option
                    .name(text("category.map.group.variables.opt.playarea"))
                    .description(text("category.map.group.variables.opt.playarea.desc").styled(style -> style.withColor(0x757575)))
                    .defaultValue(WatheExtendedServerConfig.COMMAND_PLAY_AREA.fallback())
                    .controller(Controllers.string())
                    .validator(value -> coordinates(value, 6, false)));

            /// PLAY AREA OFFSET
            group.option(WatheExtendedServerConfig.COMMAND_PLAY_AREA_OFFSET.key(), option -> option
                    .name(text("category.map.group.variables.opt.playareaoffset"))
                    .description(text("category.map.group.variables.opt.playareaoffset.desc").styled(style -> style.withColor(0x757575)))
                    .defaultValue(WatheExtendedServerConfig.COMMAND_PLAY_AREA_OFFSET.fallback())
                    .controller(Controllers.string())
                    .validator(value -> coordinates(value, 3, false)));

            /// READY AREA
            group.option(WatheExtendedServerConfig.COMMAND_READY_AREA.key(), option -> option
                    .name(text("category.map.group.variables.opt.readyarea"))
                    .description(text("category.map.group.variables.opt.readyarea.desc").styled(style -> style.withColor(0x757575)))
                    .defaultValue(WatheExtendedServerConfig.COMMAND_READY_AREA.fallback())
                    .controller(Controllers.string())
                    .validator(value -> coordinates(value, 6, false)));

            /// RESET TEMPLATE AREA
            group.option(WatheExtendedServerConfig.COMMAND_RESET_TEMPLATE_AREA.key(), option -> option
                    .name(text("category.map.group.variables.opt.resettemplatearea"))
                    .description(text("category.map.group.variables.opt.resettemplatearea.desc").styled(style -> style.withColor(0x757575)))
                    .defaultValue(WatheExtendedServerConfig.COMMAND_RESET_TEMPLATE_AREA.fallback())
                    .controller(Controllers.string())
                    .validator(value -> coordinates(value, 6, false)));

            /// RESET PASTE OFFSET
            group.option(WatheExtendedServerConfig.COMMAND_RESET_PASTE_OFFSET.key(), option -> option
                    .name(text("category.map.group.variables.opt.resetpasteoffset"))
                    .description(text("category.map.group.variables.opt.resetpasteoffset.desc").styled(style -> style.withColor(0x757575)))
                    .defaultValue(WatheExtendedServerConfig.COMMAND_RESET_PASTE_OFFSET.fallback())
                    .controller(Controllers.string())
                    .validator(value -> coordinates(value, 3, false)));

            /// LOBBY SPAWN POSITION
            group.option(WatheExtendedServerConfig.COMMAND_SPAWN_POSITION.key(), option -> option
                    .name(text("category.map.group.variables.opt.spawnpos"))
                    .description(text("category.map.group.variables.opt.spawnpos.desc").styled(style -> style.withColor(0x757575)))
                    .defaultValue(WatheExtendedServerConfig.COMMAND_SPAWN_POSITION.fallback())
                    .controller(Controllers.string())
                    .validator(value -> coordinates(value, 5, false)));

            /// READY AREA SPAWN POSITION
            group.option(WatheExtendedServerConfig.COMMAND_READY_AREA_SPAWN_POSITION.key(), option -> option
                    .name(text("category.map.group.variables.opt.readyareaspawnpos"))
                    .description(text("category.map.group.variables.opt.readyareaspawnpos.desc").styled(style -> style.withColor(0x757575)))
                    .defaultValue(WatheExtendedServerConfig.COMMAND_READY_AREA_SPAWN_POSITION.fallback())
                    .controller(Controllers.string())
                    .validator(value -> coordinates(value, 5, false)));

            /// SPECTATOR SPAWN POSITION
            group.option(WatheExtendedServerConfig.COMMAND_SPECTATOR_SPAWN_POSITION.key(), option -> option
                    .name(text("category.map.group.variables.opt.spectatorspawnpos"))
                    .description(text("category.map.group.variables.opt.spectatorspawnpos.desc").styled(style -> style.withColor(0x757575)))
                    .defaultValue(WatheExtendedServerConfig.COMMAND_SPECTATOR_SPAWN_POSITION.fallback())
                    .controller(Controllers.string())
                    .validator(value -> coordinates(value, 5, false)));
        });

        // RTP Slots
        builder.group("map.rtpSlots", MapCategory::buildRtpSlotsGroup);
    }

    private static void buildRtpSlotsGroup(GroupBuilder group) {
        group.name(text("category.map.group.rtp_slots"))
                .description(text("category.map.group.rtp_slots.tooltip"))
                .collapsed(true);

        World world = MinecraftClient.getInstance().world;

        Map<Integer, TeleportationSlot> slots;
        try {
            WatheExtendedWorldComponent component = world != null ? WatheExtendedWorldComponent.KEY.get(world) : null;
            slots = component != null
                    ? new LinkedHashMap<>(component.getTeleportationSlots())
                    : new LinkedHashMap<>();
        } catch (Throwable t) {
            slots = new LinkedHashMap<>();
        }

        if (slots.isEmpty()) {
            Text hint = text("category.map.group.rtp_slots.add_hint");
            group.option(WatheExtendedClientConfig.EMPTY_RTP_SLOTS, option -> option
                    .name(Text.translatable("command.watheextended.rtp_slot.list_empty").styled(style -> style.withColor(0xFF5555)))
                    .description(hint)
                    .defaultValue(false)
                    .reset(ResetPolicy.NONE, ctx -> null)
                    .controller(new Controller<>((ctx, binding) -> {
                        var label = new OreLabel(ctx.x(), ctx.y(), ctx.width(), ctx.height(), hint);
                        label.setHeight(label.wrappedHeight());
                        return label;
                    })));
        } else {
            for (Map.Entry<Integer, TeleportationSlot> entry : slots.entrySet()) {
                final int slotId = entry.getKey();
                final String slotPosition = entry.getValue().toCommandArgs();

                group.option(WatheExtendedServerConfig.teleportSlotKey(slotId), option -> option
                        .name(text("category.map.group.rtp_slots.slot", slotId))
                        .description(text("category.map.group.rtp_slots.slot.desc").styled(style -> style.withColor(0x757575)))
                        .defaultValue(slotPosition)
                        .reset(ResetPolicy.NONE, ctx -> null)
                        .controller(Controllers.string())
                        .validator(value -> coordinates(value, 5, true)));
            }
        }
    }

    private static void mapTimeOption(GroupBuilder group, String key) {
        var setting = key.equals("lobbytime") ? WatheExtendedServerConfig.MAP_LOBBY_TIME : WatheExtendedServerConfig.MAP_GAME_TIME;
        group.option(setting.key(), option -> option
                .name(text("category.map.group.map_effect.opt." + key))
                .description(text("category.map.group.map_effect.opt." + key + ".desc"))
                .defaultValue(setting.defaultValue())
                .controller(Controllers.selection(java.util.List.of("DAY", "NIGHT", "SUNDOWN"),
                        value -> text("category.map.group.map_effect.opt." + key + "." + value.toLowerCase(java.util.Locale.ROOT)), true))
                .formatter(value -> text("category.map.group.map_effect.opt." + key + "." + value.toLowerCase(java.util.Locale.ROOT)))
                .validator(value -> choice(value, java.util.List.of("DAY", "NIGHT", "SUNDOWN"))));
    }

    private static Validation<String> coordinates(String value, int count, boolean allowEmpty) {
        String trimmed = value.strip().replaceAll("\\s+", " ");
        if (allowEmpty && trimmed.isEmpty()) return Validation.accepted(trimmed);

        String[] parts = trimmed.split(" ");
        if (parts.length != count)
            return Validation.rejected(Text.literal("Expected " + count + " coordinates."));
        try {
            for (String part : parts) {
                if (count == 3) Integer.parseInt(part);
                else if (!Double.isFinite(Double.parseDouble(part))) throw new NumberFormatException();
            }
        } catch (NumberFormatException invalid) {
            return Validation.rejected(Text.literal("Enter valid coordinates."));
        }
        return Validation.accepted(trimmed);
    }
}
