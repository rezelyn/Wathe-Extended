package cat.rezelyn.watheextended.client.screen.config;

import static cat.rezelyn.watheextended.client.screen.config.ConfigText.*;

import cat.rezelyn.orelib.api.config.ConfigBuilder.CategoryBuilder;
import cat.rezelyn.orelib.api.config.ConfigBuilder.GroupBuilder;
import cat.rezelyn.orelib.api.controller.Controller;
import cat.rezelyn.orelib.api.controller.Controllers;
import cat.rezelyn.orelib.api.setting.ResetPolicy;
import cat.rezelyn.orelib.api.setting.SettingKey;
import cat.rezelyn.orelib.api.setting.Validation;
import cat.rezelyn.orelib.client.widget.OreLabel;
import cat.rezelyn.watheextended.api.GameComponents;
import cat.rezelyn.watheextended.api.MapVariables;
import cat.rezelyn.watheextended.client.screen.ScreenUtils;
import cat.rezelyn.watheextended.component.WatheExtendedWorldComponent;
import cat.rezelyn.watheextended.game.utils.TeleportationSlot;
import cat.rezelyn.watheextended.network.ConfigSettings;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;
import net.minecraft.world.World;

public final class MapCategory {

  private MapCategory() {}

  public static void build(CategoryBuilder builder) {
    builder.name(text("category.map.title")).description(text("category.map.tooltip"));

    World world = MinecraftClient.getInstance().world;
    String lobbyAreaDefault = ScreenUtils.boxToArgs(MapVariables.getLobbyArea(world));
    String playAreaDefault = ScreenUtils.boxToArgs(MapVariables.getPlayArea(world));
    String playAreaOffsetDefault = ScreenUtils.vec3iToArgs(MapVariables.getPlayAreaOffset(world));
    String readyAreaDefault = ScreenUtils.boxToArgs(MapVariables.getReadyArea(world));
    String resetPasteOffsetDefault = ScreenUtils.vec3iToArgs(MapVariables.getResetPasteOffset(world));
    String spawnPosDefault = ScreenUtils.posToArgs(MapVariables.getSpawnPosition(world));
    String readyAreaSpawnDefault = ScreenUtils.posToArgs(MapVariables.getReadyAreaSpawnPosition(world));
    String spectatorSpawnDefault = ScreenUtils.posToArgs(MapVariables.getSpectatorSpawnPosition(world));

    /// WORLD PROTECTION
    builder.option(
        ConfigSettings.BLOCK_PROTECTION.key(),
        option ->
            option
                .name(text("category.map.opt.worldprotection"))
                .description(text("category.map.opt.worldprotection.desc"))
                .defaultValue(ConfigSettings.BLOCK_PROTECTION.fallback())
                .controller(Controllers.bool(true))
                .formatter(ConfigText::onOff));

    /// RTP
    builder.option(
        ConfigSettings.RTP_ENABLED.key(),
        option ->
            option
                .name(text("category.map.opt.rtp"))
                .description(text("category.map.opt.rtp.desc"))
                .defaultValue(ConfigSettings.RTP_ENABLED.fallback())
                .controller(Controllers.bool(true))
                .formatter(ConfigText::onOff));

    /// ITEM BOUNDS CHECK
    builder.option(
        ConfigSettings.ITEM_BOUNDS_CHECK.key(),
        option ->
            option
                .name(text("category.map.opt.itemboundscheck"))
                .description(text("category.map.opt.itemboundscheck.desc"))
                .defaultValue(ConfigSettings.ITEM_BOUNDS_CHECK.fallback())
                .controller(Controllers.bool(true))
                .formatter(ConfigText::onOff));

    /// JUMP MODE
    builder.option(
        ConfigSettings.JUMP_MODE.key(),
        option ->
            option
                .name(text("category.map.opt.jumpmode"))
                .description(text("category.map.opt.jumpmode.desc"))
                .defaultValue(ConfigSettings.JUMP_MODE.fallback())
                .controller(
                    Controllers.selection(
                        java.util.List.of("DEFAULT", "LOBBY", "EVERYWHERE"),
                        value ->
                            text(
                                "category.map.opt.jumpmode."
                                    + value.toLowerCase(java.util.Locale.ROOT)),
                        true))
                .formatter(value ->
                    text("category.map.opt.jumpmode." + value.toLowerCase(java.util.Locale.ROOT)))
                .validator(
                    value -> choice(value, java.util.List.of("DEFAULT", "LOBBY", "EVERYWHERE"))));

    /// AUTOSTART COOLDOWN
    builder.option(
        SettingKey.of("command.autoStart", Integer.class),
        option ->
            option
                .name(text("category.map.opt.autostart"))
                .description(text("category.map.opt.autostart.desc"))
                .defaultValue(GameComponents.getAutoStart(world))
                .controller(Controllers.numberSlider(Integer.class, 0, 60, 1, false))
                .formatter(
                    value -> Text.literal(String.format(java.util.Locale.ROOT, "%ds", value)))
                .validator(value -> range(value, 0, 60)));

    // Map effect
    builder.group(
        "map.mapEffect",
        mapEffect -> {
          mapEffect
              .name(text("category.map.group.map_effect"))
              .description(text("category.map.group.map_effect.tooltip"));

          /// GAMEMODE
          mapEffect.option(
              ConfigSettings.MAP_GAME_MODE.key(),
              option ->
                  option
                      .name(text("category.map.group.map_effect.opt.gamemode"))
                      .description(text("category.map.group.map_effect.opt.gamemode.desc"))
                      .defaultValue(ConfigSettings.MAP_GAME_MODE.fallback())
                      .controller(
                          Controllers.selection(
                              java.util.List.of(
                                  "MODDED_MURDER",
                                  "MODDED_SECRET_MURDER",
                                  "MURDER",
                                  "LOOSE_ENDS",
                                  "SECRET_MURDER",
                                  "DISCOVERY"),
                              value ->
                                  text(
                                      "category.map.group.map_effect.opt.gamemode."
                                          + value.toLowerCase(java.util.Locale.ROOT)),
                              true))
                      .formatter(value ->
                          text(
                              "category.map.group.map_effect.opt.gamemode."
                                  + value.toLowerCase(java.util.Locale.ROOT)))
                      .validator(value ->
                          choice(
                              value,
                              java.util.List.of(
                                  "MODDED_MURDER",
                                  "MODDED_SECRET_MURDER",
                                  "MURDER",
                                  "LOOSE_ENDS",
                                  "SECRET_MURDER",
                                  "DISCOVERY"))));

          /// SECRET MURDER ROUND CHANCE
          mapEffect.option(
              ConfigSettings.SECRET_MURDER_CHANCE.key(),
              option ->
                  option
                      .name(text("category.map.group.map_effect.opt.secretmurder"))
                      .description(text("category.map.group.map_effect.opt.secretmurder.desc"))
                      .defaultValue(GameComponents.getSecretMurderRoundChance(world))
                      .controller(Controllers.numberSlider(Integer.class, 0, 100, 1, false))
                      .formatter(value ->
                          Text.literal(String.format(java.util.Locale.ROOT, "%d%%", value)))
                      .validator(value -> range(value, 0, 100)));

          /// USE GENERIC MAP EFFECT
          mapEffect.option(
              ConfigSettings.MAP_GENERIC.key(),
              option ->
                  option
                      .name(text("category.map.group.map_effect.opt.generic"))
                      .description(text("category.map.group.map_effect.opt.generic.desc"))
                      .defaultValue(ConfigSettings.MAP_GENERIC.fallback())
                      .controller(Controllers.bool(true))
                      .formatter(ConfigText::onOff));

          /// GAME TIME
          mapTimeOption(mapEffect, "time");

          /// LOBBY TIME
          mapTimeOption(mapEffect, "lobbytime");

          /// ROUND DURATION
          mapEffect.option(
              ConfigSettings.MAP_DURATION.key(),
              option ->
                  option
                      .name(text("category.map.group.map_effect.opt.duration"))
                      .description(text("category.map.group.map_effect.opt.duration.desc"))
                      .defaultValue(ConfigSettings.MAP_DURATION.fallback())
                      .controller(Controllers.numberSlider(Integer.class, 1, 60, 1, false))
                      .formatter(value -> Text.literal(value + "m"))
                      .validator(value -> range(value, 1, 60)));
        });

    // Variables
    builder.group(
        "map.variables",
        group -> {
          group
              .name(text("category.map.group.variables"))
              .description(text("category.map.group.variables.tooltip"))
              .collapsed(true);

          /// LOBBY AREA
          group.option(
              SettingKey.of("command.lobbyArea", String.class),
              option ->
                  option
                      .name(text("category.map.group.variables.opt.lobbyarea"))
                      .description(
                          text("category.map.group.variables.opt.lobbyarea.desc")
                              .styled(s -> s.withColor(0x757575)))
                      .defaultValue(lobbyAreaDefault)
                      .controller(Controllers.string())
                      .validator(value -> coordinates(value, 6, false)));

          /// PLAY AREA
          group.option(
              SettingKey.of("command.playArea", String.class),
              option ->
                  option
                      .name(text("category.map.group.variables.opt.playarea"))
                      .description(
                          text("category.map.group.variables.opt.playarea.desc")
                              .styled(s -> s.withColor(0x757575)))
                      .defaultValue(playAreaDefault)
                      .controller(Controllers.string())
                      .validator(value -> coordinates(value, 6, false)));

          /// PLAY AREA OFFSET
          group.option(
              SettingKey.of("command.playAreaOffset", String.class),
              option ->
                  option
                      .name(text("category.map.group.variables.opt.playareaoffset"))
                      .description(
                          text("category.map.group.variables.opt.playareaoffset.desc")
                              .styled(s -> s.withColor(0x757575)))
                      .defaultValue(playAreaOffsetDefault)
                      .controller(Controllers.string())
                      .validator(value -> coordinates(value, 3, false)));

          /// READY AREA
          group.option(
              SettingKey.of("command.readyArea", String.class),
              option ->
                  option
                      .name(text("category.map.group.variables.opt.readyarea"))
                      .description(
                          text("category.map.group.variables.opt.readyarea.desc")
                              .styled(s -> s.withColor(0x757575)))
                      .defaultValue(readyAreaDefault)
                      .controller(Controllers.string())
                      .validator(value -> coordinates(value, 6, false)));

          /// RESET PASTE OFFSET
          group.option(
              SettingKey.of("command.resetPasteOffset", String.class),
              option ->
                  option
                      .name(text("category.map.group.variables.opt.resetpasteoffset"))
                      .description(
                          text("category.map.group.variables.opt.resetpasteoffset.desc")
                              .styled(s -> s.withColor(0x757575)))
                      .defaultValue(resetPasteOffsetDefault)
                      .controller(Controllers.string())
                      .validator(value -> coordinates(value, 3, false)));

          /// LOBBY SPAWN POSITION
          group.option(
              SettingKey.of("command.spawnPosition", String.class),
              option ->
                  option
                      .name(text("category.map.group.variables.opt.spawnpos"))
                      .description(
                          text("category.map.group.variables.opt.spawnpos.desc")
                              .styled(s -> s.withColor(0x757575)))
                      .defaultValue(spawnPosDefault)
                      .controller(Controllers.string())
                      .validator(value -> coordinates(value, 5, false)));

          /// READY AREA SPAWN POSITION
          group.option(
              SettingKey.of("command.readyAreaSpawnPosition", String.class),
              option ->
                  option
                      .name(text("category.map.group.variables.opt.readyareaspawnpos"))
                      .description(
                          text("category.map.group.variables.opt.readyareaspawnpos.desc")
                              .styled(s -> s.withColor(0x757575)))
                      .defaultValue(readyAreaSpawnDefault)
                      .controller(Controllers.string())
                      .validator(value -> coordinates(value, 5, false)));

          /// SPECTATOR SPAWN POSITION
          group.option(
              SettingKey.of("command.spectatorSpawnPosition", String.class),
              option ->
                  option
                      .name(text("category.map.group.variables.opt.spectatorspawnpos"))
                      .description(
                          text("category.map.group.variables.opt.spectatorspawnpos.desc")
                              .styled(s -> s.withColor(0x757575)))
                      .defaultValue(spectatorSpawnDefault)
                      .controller(Controllers.string())
                      .validator(value -> coordinates(value, 5, false)));
        });

    // RTP Slots
    builder.group("map.rtpSlots", MapCategory::buildRtpSlotsGroup);
  }

  private static void mapTimeOption(GroupBuilder group, String key) {
    group.option(
        SettingKey.of(
            "watheextended.map." + (key.equals("lobbytime") ? "lobbyTime" : "gameTime"),
            String.class),
        option ->
            option
                .name(text("category.map.group.map_effect.opt." + key))
                .description(text("category.map.group.map_effect.opt." + key + ".desc"))
                .defaultValue(key.equals("lobbytime") ? "DAY" : "NIGHT")
                .controller(
                    Controllers.selection(
                        java.util.List.of("DAY", "NIGHT", "SUNDOWN"),
                        value ->
                            text(
                                "category.map.group.map_effect.opt."
                                    + key
                                    + "."
                                    + value.toLowerCase(java.util.Locale.ROOT)),
                        true))
                .formatter(value ->
                    text(
                        "category.map.group.map_effect.opt."
                            + key
                            + "."
                            + value.toLowerCase(java.util.Locale.ROOT)))
                .validator(value -> choice(value, java.util.List.of("DAY", "NIGHT", "SUNDOWN"))));
  }

  private static void buildRtpSlotsGroup(GroupBuilder group) {
    group
        .name(text("category.map.group.rtp_slots"))
        .description(text("category.map.group.rtp_slots.tooltip"))
        .collapsed(true);

    World world = MinecraftClient.getInstance().world;

    Map<Integer, TeleportationSlot> slots;
    try {
      WatheExtendedWorldComponent component =
          world != null ? WatheExtendedWorldComponent.KEY.get(world) : null;
      slots =
          component != null
              ? new LinkedHashMap<>(component.getTeleportationSlots())
              : new LinkedHashMap<>();
    } catch (Throwable t) {
      slots = new LinkedHashMap<>();
    }

    if (slots.isEmpty()) {
      Text hint = text("category.map.group.rtp_slots.add_hint");
      group.option(
          SettingKey.of("client.rtpSlotsEmpty", Boolean.class),
          option ->
              option
                  .name(Text.translatable("command.watheextended.rtp_slot.list_empty")
                      .styled(style -> style.withColor(0xFF5555)))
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
        final String slotDefault = entry.getValue().toCommandArgs();

        group.option(
            SettingKey.of("command.rtp." + slotId, String.class),
            option ->
                option
                    .name(text("category.map.group.rtp_slots.slot", slotId))
                    .description(
                        text("category.map.group.rtp_slots.slot.desc")
                            .styled(style -> style.withColor(0x757575)))
                    .defaultValue(slotDefault)
                    .controller(Controllers.string())
                    .validator(value -> coordinates(value, 5, true)));
      }
    }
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
