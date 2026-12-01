package cat.rezelyn.watheextended.client.screen.config;

import static cat.rezelyn.watheextended.client.screen.config.ConfigText.*;

import cat.rezelyn.orelib.api.config.ConfigBuilder.CategoryBuilder;
import cat.rezelyn.orelib.api.config.ConfigBuilder.GroupBuilder;
import cat.rezelyn.orelib.api.controller.Controllers;
import cat.rezelyn.orelib.api.model.EntryDefinition;
import cat.rezelyn.orelib.api.setting.SettingKey;
import cat.rezelyn.watheextended.api.AbilityCue;
import cat.rezelyn.watheextended.api.RolesDisplay;
import cat.rezelyn.watheextended.api.RolesId;
import cat.rezelyn.watheextended.api.config.stupidexpress.ConfigHelper;
import cat.rezelyn.watheextended.client.screen.ScreenUtils;
import cat.rezelyn.watheextended.network.ConfigSettings;
import java.util.*;
import net.minecraft.text.Text;

public final class RolesCategory {

  private RolesCategory() {}

  public static void build(CategoryBuilder builder, Set<String> denylist) {
    builder.name(text("category.roles")).description(text("category.roles.tooltip"));

    try {
      Set<String> roleId = new LinkedHashSet<>();
      for (String ID : RolesId.get()) {
        if (!ScreenUtils.isDenied(ID, denylist)) roleId.add(ID);
      }

      if (roleId.isEmpty()) {
        builder.entry(
            new EntryDefinition.FullWidthLabel(
                "category.roles.empty",
                text("category.roles.empty").styled(style -> style.withColor(0xFF5555)),
                Text.empty(),
                ctx -> true));
      } else {
        Map<String, RolesDisplay.RoleDisplay> roleName = RolesDisplay.get();

        List<String> roles = new ArrayList<>(roleId);
        roles.sort(
            Comparator.comparingInt(id -> {
              RolesDisplay.RoleDisplay display = roleName.get(id);
              return display != null
                  ? display.side().ordinal()
                  : RolesDisplay.Side.NEUTRAL.ordinal();
            }));

        for (String id : roles) {
          RolesDisplay.RoleDisplay display = roleName.get(id);

          var enabledKey = SettingKey.of("role.enabled." + id, Boolean.class);
          boolean state = !ConfigSettings.HML_DISABLED.get().contains(id);
          var chance = ConfigSettings.roleChance(id);

          Text label =
              (display != null
                  ? display.display().copy().styled(style -> style.withColor(display.color()))
                  : Text.literal(RolesDisplay.prettyName(id)));

          // Roles
          builder.group(
              "roles." + id,
              group -> {
                group.name(label).description(Text.empty()).collapsed(true);

                /// ROLE STATE
                group.option(
                    enabledKey,
                    option ->
                        option
                            .name(text("text.enabled"))
                            .description(
                                Text.literal(id).styled(style -> style.withColor(0x505050)))
                            .defaultValue(state)
                            .controller(Controllers.bool(true))
                            .formatter(ConfigText::onOff));

                /// ROLE CHANCE
                group.option(
                    chance.key(),
                    option ->
                        option
                            .name(text("text.chance"))
                            .description(text("category.roles.chance.desc"))
                            .availability(ctx -> Boolean.TRUE.equals(ctx.get(enabledKey)))
                            .defaultValue(chance.get())
                            .controller(
                                Controllers.numberSlider(Float.class, 0.0f, 1.0f, 0.01f, false))
                            .formatter(ConfigText::percent)
                            .validator(value -> range(value, 0.0f, 1.0f)));

                /// ROLE OPTIONS
                roleOptions(id, group);
              });
        }
      }
    } catch (Throwable throwable) {
      builder.entry(
          new EntryDefinition.FullWidthLabel(
              "category.roles.error",
              text("category.roles.error").styled(style -> style.withColor(0xFF5555)),
              Text.empty(),
              ctx -> true));
    }
  }

  private static void roleOptions(String id, GroupBuilder builder) {
    for (AbilityCue cue : AbilityCue.values()) {
      if (!cue.role.toString().equals(id)) continue;
      var setting = ConfigSettings.audibleAbilityCue(cue.role);
      builder.option(setting.key(), option -> option
          .name(text("category.roles.opt.audibleabilitysound"))
          .description(text("category.roles.opt.audibleabilitysound.desc"))
          .defaultValue(setting.fallback())
          .controller(Controllers.bool(true))
          .formatter(ConfigText::onOff));
      break;
    }

    switch (id) {
      // Bellringer
      case "kinswathe:bellringer" -> {
        if (!cat.rezelyn.watheextended.api.config.kinswathe.ConfigHelper.isLoaded()) return;

        // Ability
        builder.entry(
            new EntryDefinition.FullWidthLabel(
                "roles.kinswathe:bellringer.text.ability",
                text("text.ability").styled(style -> style.withColor(0xAAAAAA)),
                Text.empty(),
                ctx -> true));

        /// ABILITY PRICE
        builder.option(
            ConfigSettings.KINSWATHE_BELLRINGER_ABILITY_PRICE.key(),
            option ->
                option
                    .name(text("text.price"))
                    .description(text("category.roles.opt.bellringer.price.desc"))
                    .defaultValue(ConfigSettings.KINSWATHE_BELLRINGER_ABILITY_PRICE.fallback())
                    .controller(
                        Controllers.numberField(
                            Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)));

        /// ABILITY COOLDOWN
        builder.option(
            ConfigSettings.KINSWATHE_BELLRINGER_ABILITY_COOLDOWN.key(),
            option ->
                option
                    .name(text("text.cooldown"))
                    .description(text("category.roles.opt.bellringer.cooldown.desc"))
                    .defaultValue(ConfigSettings.KINSWATHE_BELLRINGER_ABILITY_COOLDOWN.fallback())
                    .controller(
                        Controllers.numberField(
                            Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)));
      }

      // Bodymaker
      case "kinswathe:bodymaker" -> {
        if (!cat.rezelyn.watheextended.api.config.kinswathe.ConfigHelper.isLoaded()) return;

        // Ability
        builder.entry(
            new EntryDefinition.FullWidthLabel(
                "roles.kinswathe:bodymaker.text.ability",
                text("text.ability").styled(style -> style.withColor(0xAAAAAA)),
                Text.empty(),
                ctx -> true));

        /// ABILITY COOLDOWN
        builder.option(
            ConfigSettings.KINSWATHE_BODYMAKER_ABILITY_COOLDOWN.key(),
            option ->
                option
                    .name(text("text.cooldown"))
                    .description(text("category.roles.opt.bodymaker.cooldown.desc"))
                    .defaultValue(ConfigSettings.KINSWATHE_BODYMAKER_ABILITY_COOLDOWN.fallback())
                    .controller(
                        Controllers.numberField(
                            Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)));

        /// CAN CREATE FAKE ROLES
        builder.option(
            ConfigSettings.KINSWATHE_BODYMAKER_ABILITY_FAKE_ROLE.key(),
            option ->
                option
                    .name(text("category.roles.opt.bodymaker.fakerole"))
                    .description(text("category.roles.opt.bodymaker.fakerole.desc"))
                    .defaultValue(ConfigSettings.KINSWATHE_BODYMAKER_ABILITY_FAKE_ROLE.fallback())
                    .controller(Controllers.bool(true))
                    .formatter(ConfigText::onOff));
      }

      // Cleaner
      case "kinswathe:cleaner" -> {
        if (!cat.rezelyn.watheextended.api.config.kinswathe.ConfigHelper.isLoaded()) return;

        /// BARREL COIN BONUS
        builder.option(
            ConfigSettings.CLEANER_ACID_BARREL_COIN_BONUS_ENABLED.key(),
            option ->
                option
                    .name(text("category.roles.opt.cleaner.acidbarrelbonusenabled"))
                    .description(text("category.roles.opt.cleaner.acidbarrelbonusenabled.desc"))
                    .defaultValue(ConfigSettings.CLEANER_ACID_BARREL_COIN_BONUS_ENABLED.fallback())
                    .controller(Controllers.bool(true))
                    .formatter(ConfigText::onOff));

        /// COIN BONUS AMOUNT
        builder.option(
            ConfigSettings.CLEANER_ACID_BARREL_COINS.key(),
            option ->
                option
                    .name(text("category.roles.opt.cleaner.acidbarrelcoins"))
                    .description(text("category.roles.opt.cleaner.acidbarrelcoins.desc"))
                    .defaultValue(ConfigSettings.CLEANER_ACID_BARREL_COINS.fallback())
                    .controller(
                        Controllers.numberField(
                            Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE))
                    .availability(ctx ->
                        Boolean.TRUE.equals(
                            ctx.get(
                                SettingKey.of(
                                    "watheextended.cleaner.acidBarrelCoinBonusEnabled",
                                    Boolean.class)))));

        // Ability
        builder.entry(
            new EntryDefinition.FullWidthLabel(
                "roles.kinswathe:cleaner.text.ability",
                text("text.ability").styled(style -> style.withColor(0xAAAAAA)),
                Text.empty(),
                ctx -> true));

        /// ABILITY PRICE
        builder.option(
            ConfigSettings.KINSWATHE_CLEANER_ABILITY_PRICE.key(),
            option ->
                option
                    .name(text("text.price"))
                    .description(text("category.roles.opt.cleaner.price.desc"))
                    .defaultValue(ConfigSettings.KINSWATHE_CLEANER_ABILITY_PRICE.fallback())
                    .controller(
                        Controllers.numberField(
                            Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)));

        /// ABILITY COOLDOWN
        builder.option(
            ConfigSettings.KINSWATHE_CLEANER_ABILITY_COOLDOWN.key(),
            option ->
                option
                    .name(text("text.cooldown"))
                    .description(text("category.roles.opt.cleaner.cooldown.desc"))
                    .defaultValue(ConfigSettings.KINSWATHE_CLEANER_ABILITY_COOLDOWN.fallback())
                    .controller(
                        Controllers.numberField(
                            Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)));

        /// ABILITY PLAYER LIMIT
        builder.option(
            ConfigSettings.CLEANER_PLAYER_LIMIT.key(),
            option ->
                option
                    .name(text("text.playerlimit"))
                    .description(text("category.roles.opt.cleaner.playerlimit.desc"))
                    .defaultValue(ConfigSettings.CLEANER_PLAYER_LIMIT.fallback())
                    .controller(
                        Controllers.numberField(
                            Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)));
      }

      // Detective
      case "kinswathe:detective" -> {
        if (!cat.rezelyn.watheextended.api.config.kinswathe.ConfigHelper.isLoaded()) return;

        // Ability
        builder.entry(
            new EntryDefinition.FullWidthLabel(
                "roles.kinswathe:detective.text.ability",
                text("text.ability").styled(style -> style.withColor(0xAAAAAA)),
                Text.empty(),
                ctx -> true));

        /// ABILITY PRICE
        builder.option(
            ConfigSettings.KINSWATHE_DETECTIVE_ABILITY_PRICE.key(),
            option ->
                option
                    .name(text("text.price"))
                    .description(text("category.roles.opt.detective.price.desc"))
                    .defaultValue(ConfigSettings.KINSWATHE_DETECTIVE_ABILITY_PRICE.fallback())
                    .controller(
                        Controllers.numberField(
                            Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)));

        /// ABILITY COOLDOWN
        builder.option(
            ConfigSettings.KINSWATHE_DETECTIVE_ABILITY_COOLDOWN.key(),
            option ->
                option
                    .name(text("text.cooldown"))
                    .description(text("category.roles.opt.detective.cooldown.desc"))
                    .defaultValue(ConfigSettings.KINSWATHE_DETECTIVE_ABILITY_COOLDOWN.fallback())
                    .controller(
                        Controllers.numberField(
                            Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)));
      }

      // Dreamer
      case "kinswathe:dreamer" -> {
        if (!cat.rezelyn.watheextended.api.config.kinswathe.ConfigHelper.isLoaded()) return;

        /// DREAM IMPRINT ITEM COUNT
        builder.option(
            ConfigSettings.KINSWATHE_DREAMER_INITIAL_ITEM_QUANTITY.key(),
            option ->
                option
                    .name(text("category.roles.opt.dreamer.initialquantity"))
                    .description(text("category.roles.opt.dreamer.initialquantity.desc"))
                    .defaultValue(ConfigSettings.KINSWATHE_DREAMER_INITIAL_ITEM_QUANTITY.fallback())
                    .controller(
                        Controllers.numberField(
                            Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)));

        /// IMPRINT NOTIFICATION
        builder.option(
            ConfigSettings.DREAMER_IMPRINT_NOTIFICATION_ENABLED.key(),
            option ->
                option
                    .name(text("category.roles.opt.dreamer.imprintnotification"))
                    .description(text("category.roles.opt.dreamer.imprintnotification.desc"))
                    .defaultValue(false)
                    .controller(Controllers.bool(true))
                    .formatter(ConfigText::onOff));
      }

      // Drugmaker
      case "kinswathe:drugmaker" -> {
        if (!cat.rezelyn.watheextended.api.config.kinswathe.ConfigHelper.isLoaded()) return;

        /// PLAYER LIMIT
        builder.option(
            ConfigSettings.KINSWATHE_DRUGMAKER_PLAYER_LIMIT.key(),
            option ->
                option
                    .name(text("text.playerlimit"))
                    .description(text("category.roles.opt.drugmaker.playerlimit.desc"))
                    .defaultValue(ConfigSettings.KINSWATHE_DRUGMAKER_PLAYER_LIMIT.fallback())
                    .controller(
                        Controllers.numberField(
                            Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)));

        /// HAS PASSIVE INCOME
        builder.option(
            ConfigSettings.KINSWATHE_DRUGMAKER_GET_COINS.key(),
            option ->
                option
                    .name(text("category.roles.opt.drugmaker.killincome"))
                    .description(text("category.roles.opt.drugmaker.killincome.desc"))
                    .defaultValue(ConfigSettings.KINSWATHE_DRUGMAKER_GET_COINS.fallback())
                    .controller(
                        Controllers.numberField(
                            Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)));
      }
      // Hacker
      case "kinswathe:hacker" -> {
        if (!cat.rezelyn.watheextended.api.config.kinswathe.ConfigHelper.isLoaded()) return;
        builder.option(
            ConfigSettings.KINSWATHE_HACKER_PLAYER_LIMIT.key(),
            option ->
                option
                    .name(text("text.playerlimit"))
                    .description(text("category.roles.opt.hacker.playerlimit.desc"))
                    .defaultValue(ConfigSettings.KINSWATHE_HACKER_PLAYER_LIMIT.fallback())
                    .controller(
                        Controllers.numberField(
                            Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)));
        builder.option(
            ConfigSettings.KINSWATHE_HACKER_GENERATE_WITH_MIMIC.key(),
            option ->
                option
                    .name(text("category.roles.opt.hacker.generatewithmimic"))
                    .description(text("category.roles.opt.hacker.generatewithmimic.desc"))
                    .defaultValue(ConfigSettings.KINSWATHE_HACKER_GENERATE_WITH_MIMIC.fallback())
                    .controller(Controllers.bool(true)));
        builder.option(
            ConfigSettings.KINSWATHE_HACKER_HACKING_TIME.key(),
            option ->
                option
                    .name(text("category.roles.opt.hacker.hackingtime"))
                    .description(text("category.roles.opt.hacker.hackingtime.desc"))
                    .defaultValue(ConfigSettings.KINSWATHE_HACKER_HACKING_TIME.fallback())
                    .controller(
                        Controllers.numberField(
                            Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)));
        builder.option(
            ConfigSettings.KINSWATHE_HACKER_HAS_SHOP.key(),
            option ->
                option
                    .name(text("text.hasshop"))
                    .description(text("category.roles.opt.hacker.hasshop.desc"))
                    .defaultValue(ConfigSettings.KINSWATHE_HACKER_HAS_SHOP.fallback())
                    .controller(Controllers.bool(true))
                    .formatter(ConfigText::onOff));
      }
      // Hunter
      case "kinswathe:hunter" -> {
        if (!cat.rezelyn.watheextended.api.config.kinswathe.ConfigHelper.isLoaded()) return;
        builder.entry(
            new EntryDefinition.FullWidthLabel(
                "roles.kinswathe:hunter.text.ability",
                text("text.ability").styled(style -> style.withColor(0xAAAAAA)),
                Text.empty(),
                ctx -> true));
        builder.option(
            ConfigSettings.KINSWATHE_HUNTER_ABILITY_PRICE.key(),
            option ->
                option
                    .name(text("text.price"))
                    .description(text("category.roles.opt.hunter.price.desc"))
                    .defaultValue(ConfigSettings.KINSWATHE_HUNTER_ABILITY_PRICE.fallback())
                    .controller(
                        Controllers.numberField(
                            Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)));
        builder.option(
            ConfigSettings.KINSWATHE_HUNTER_ABILITY_COOLDOWN.key(),
            option ->
                option
                    .name(text("text.cooldown"))
                    .description(text("category.roles.opt.hunter.cooldown.desc"))
                    .defaultValue(ConfigSettings.KINSWATHE_HUNTER_ABILITY_COOLDOWN.fallback())
                    .controller(
                        Controllers.numberField(
                            Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)));
      }
      // Judge
      case "kinswathe:judge" -> {
        if (!cat.rezelyn.watheextended.api.config.kinswathe.ConfigHelper.isLoaded()) return;
        builder.entry(
            new EntryDefinition.FullWidthLabel(
                "roles.kinswathe:judge.text.ability",
                text("text.ability").styled(style -> style.withColor(0xAAAAAA)),
                Text.empty(),
                ctx -> true));
        builder.option(
            ConfigSettings.KINSWATHE_JUDGE_ABILITY_PRICE.key(),
            option ->
                option
                    .name(text("text.price"))
                    .description(text("category.roles.opt.judge.price.desc"))
                    .defaultValue(ConfigSettings.KINSWATHE_JUDGE_ABILITY_PRICE.fallback())
                    .controller(
                        Controllers.numberField(
                            Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)));
        builder.option(
            ConfigSettings.KINSWATHE_JUDGE_ABILITY_COOLDOWN.key(),
            option ->
                option
                    .name(text("text.cooldown"))
                    .description(text("category.roles.opt.judge.cooldown.desc"))
                    .defaultValue(ConfigSettings.KINSWATHE_JUDGE_ABILITY_COOLDOWN.fallback())
                    .controller(
                        Controllers.numberField(
                            Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)));
        builder.option(
            ConfigSettings.KINSWATHE_JUDGE_ABILITY_GLOWING.key(),
            option ->
                option
                    .name(text("text.duration"))
                    .description(text("category.roles.opt.judge.duration.desc"))
                    .defaultValue(ConfigSettings.KINSWATHE_JUDGE_ABILITY_GLOWING.fallback())
                    .controller(
                        Controllers.numberField(
                            Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)));
      }
      // Licensed Villian
      case "kinswathe:licensed_villain" -> {
        if (!cat.rezelyn.watheextended.api.config.kinswathe.ConfigHelper.isLoaded()) return;
        builder.option(
            ConfigSettings.KINSWATHE_LICENSED_VILLAIN_PLAYER_LIMIT.key(),
            option ->
                option
                    .name(text("text.playerlimit"))
                    .description(text("category.roles.opt.licensedvillain.playerlimit.desc"))
                    .defaultValue(ConfigSettings.KINSWATHE_LICENSED_VILLAIN_PLAYER_LIMIT.fallback())
                    .controller(
                        Controllers.numberField(
                            Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)));
      }
      // Physician
      case "kinswathe:physician" -> {
        if (!cat.rezelyn.watheextended.api.config.kinswathe.ConfigHelper.isLoaded()) return;
        builder.option(
            ConfigSettings.KINSWATHE_PHYSICIAN_SELF_HEAL.key(),
            option ->
                option
                    .name(text("category.roles.opt.physician.selfheal"))
                    .description(text("category.roles.opt.physician.selfheal.desc"))
                    .defaultValue(ConfigSettings.KINSWATHE_PHYSICIAN_SELF_HEAL.fallback())
                    .controller(Controllers.bool(true))
                    .formatter(ConfigText::onOff));
        builder.option(
            ConfigSettings.KINSWATHE_DISABLE_PHYSICIAN_DEATH_REASON.key(),
            option ->
                option
                    .name(text("category.roles.opt.physician.disabledeathreason"))
                    .description(text("category.roles.opt.physician.disabledeathreason.desc"))
                    .defaultValue(ConfigSettings.KINSWATHE_DISABLE_PHYSICIAN_DEATH_REASON.fallback())
                    .controller(Controllers.bool(true))
                    .formatter(ConfigText::onOff));
        builder.option(
            ConfigSettings.MEDICAL_KIT_VISIBLE_PLAYER_COUNT.key(),
            option ->
                option
                    .name(text("category.roles.opt.physician.medicalkitcountvisible"))
                    .description(text("category.roles.opt.physician.medicalkitcountvisible.desc"))
                    .defaultValue(ConfigSettings.MEDICAL_KIT_VISIBLE_PLAYER_COUNT.fallback())
                    .controller(
                        Controllers.numberField(
                            Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)));
      }
      // Robot
      case "kinswathe:robot" -> {
        if (!cat.rezelyn.watheextended.api.config.kinswathe.ConfigHelper.isLoaded()) return;
        builder.entry(
            new EntryDefinition.FullWidthLabel(
                "roles.kinswathe:robot.text.ability",
                text("text.ability").styled(style -> style.withColor(0xAAAAAA)),
                Text.empty(),
                ctx -> true));
        builder.option(
            ConfigSettings.KINSWATHE_ROBOT_ABILITY_COOLDOWN.key(),
            option ->
                option
                    .name(text("text.cooldown"))
                    .description(text("category.roles.opt.robot.cooldown.desc"))
                    .defaultValue(ConfigSettings.KINSWATHE_ROBOT_ABILITY_COOLDOWN.fallback())
                    .controller(
                        Controllers.numberField(
                            Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)));
        builder.option(
            ConfigSettings.KINSWATHE_ROBOT_ABILITY_DURATION.key(),
            option ->
                option
                    .name(text("text.duration"))
                    .description(text("category.roles.opt.robot.duration.desc"))
                    .defaultValue(ConfigSettings.KINSWATHE_ROBOT_ABILITY_DURATION.fallback())
                    .controller(
                        Controllers.numberField(
                            Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)));
      }
      // Voodoo
      case "noellesroles:voodoo" -> {
        if (!cat.rezelyn.watheextended.api.config.noellesroles.ConfigHelper.isLoaded()) return;
        builder.option(
            ConfigSettings.NOELLESROLES_VOODOO_SHOT_LIKE_EVIL.key(),
            option ->
                option
                    .name(text("category.roles.opt.voodoo.shotlikeevil"))
                    .description(text("category.roles.opt.voodoo.shotlikeevil.desc"))
                    .defaultValue(ConfigSettings.NOELLESROLES_VOODOO_SHOT_LIKE_EVIL.fallback())
                    .controller(Controllers.bool(true))
                    .formatter(ConfigText::onOff));
        builder.entry(
            new EntryDefinition.FullWidthLabel(
                "roles.noellesroles:voodoo.text.ability",
                text("text.ability").styled(style -> style.withColor(0xAAAAAA)),
                Text.empty(),
                ctx -> true));
        builder.option(
            ConfigSettings.NOELLESROLES_VOODOO_NON_KILLER_DEATHS.key(),
            option ->
                option
                    .name(text("category.roles.opt.voodoo.nonkillerdeaths"))
                    .description(text("category.roles.opt.voodoo.nonkillerdeaths.desc"))
                    .defaultValue(ConfigSettings.NOELLESROLES_VOODOO_NON_KILLER_DEATHS.fallback())
                    .controller(Controllers.bool(true))
                    .formatter(ConfigText::onOff));
      }
      // Morphling
      case "noellesroles:morphling" -> {
        if (!cat.rezelyn.watheextended.api.config.noellesroles.ConfigHelper.isLoaded()) return;
        builder.alias(
            "roles.noellesroles.insanePlayersSeeMorphs",
            ConfigSettings.NOELLESROLES_INSANE_PLAYERS_SEE_MORPHS.key(),
            text("category.roles.opt.morphling.morphpsychosis"),
            text("category.roles.opt.morphling.morphpsychosis.desc"));
        builder.entry(
            new EntryDefinition.FullWidthLabel(
                "roles.noellesroles:morphling.text.ability",
                text("text.ability").styled(style -> style.withColor(0xAAAAAA)),
                Text.empty(),
                ctx -> true));
        builder.option(
            ConfigSettings.MORPHLING_CAN_CANCEL_ABILITY.key(),
            option ->
                option
                    .name(text("text.cancancelability"))
                    .description(text("category.roles.opt.morphling.cancancelability.desc"))
                    .defaultValue(ConfigSettings.MORPHLING_CAN_CANCEL_ABILITY.fallback())
                    .controller(Controllers.bool(true))
                    .formatter(ConfigText::onOff));
        builder.option(
            ConfigSettings.MORPHLING_ABILITY_COOLDOWN.key(),
            option ->
                option
                    .name(text("text.cooldown"))
                    .description(text("category.roles.opt.morphling.cooldown.desc"))
                    .defaultValue(ConfigSettings.MORPHLING_ABILITY_COOLDOWN.fallback())
                    .controller(
                        Controllers.numberField(
                            Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)));
        builder.option(
            ConfigSettings.MORPHLING_ABILITY_DURATION.key(),
            option ->
                option
                    .name(text("text.duration"))
                    .description(text("category.roles.opt.morphling.duration.desc"))
                    .defaultValue(ConfigSettings.MORPHLING_ABILITY_DURATION.fallback())
                    .controller(
                        Controllers.numberField(
                            Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)));
      }
      // Phantom
      case "noellesroles:phantom" -> {
        if (!cat.rezelyn.watheextended.api.config.noellesroles.ConfigHelper.isLoaded()) return;
        builder.entry(
            new EntryDefinition.FullWidthLabel(
                "roles.noellesroles:phantom.text.ability",
                text("text.ability").styled(style -> style.withColor(0xAAAAAA)),
                Text.empty(),
                ctx -> true));
        builder.option(
            ConfigSettings.PHANTOM_CAN_CANCEL_ABILITY.key(),
            option ->
                option
                    .name(text("text.cancancelability"))
                    .description(text("category.roles.opt.phantom.cancancelability.desc"))
                    .defaultValue(ConfigSettings.PHANTOM_CAN_CANCEL_ABILITY.fallback())
                    .controller(Controllers.bool(true))
                    .formatter(ConfigText::onOff));
        builder.option(
            ConfigSettings.PHANTOM_ABILITY_COOLDOWN.key(),
            option ->
                option
                    .name(text("text.cooldown"))
                    .description(text("category.roles.opt.phantom.cooldown.desc"))
                    .defaultValue(60)
                    .controller(
                        Controllers.numberField(
                            Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)));
        builder.option(
            ConfigSettings.PHANTOM_ABILITY_DURATION.key(),
            option ->
                option
                    .name(text("text.duration"))
                    .description(text("category.roles.opt.phantom.duration.desc"))
                    .defaultValue(ConfigSettings.PHANTOM_ABILITY_DURATION.fallback())
                    .controller(
                        Controllers.numberField(
                            Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)));
      }
      // Conductor
      case "noellesroles:conductor" -> {
        if (!cat.rezelyn.watheextended.api.config.noellesroles.ConfigHelper.isLoaded()) return;
        builder.option(
            ConfigSettings.NOELLESROLES_PLAYER_COUNT_TO_MAKE_CONDUCTER_KEY_VISIBLE.key(),
            option ->
                option
                    .name(text("category.roles.opt.conductor.keycountvisible"))
                    .description(text("category.roles.opt.conductor.keycountvisible.desc"))
                    .defaultValue(ConfigSettings.NOELLESROLES_PLAYER_COUNT_TO_MAKE_CONDUCTER_KEY_VISIBLE.fallback())
                    .controller(
                        Controllers.numberField(
                            Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)));
      }
      // Bartender
      case "noellesroles:bartender" -> {
        if (!cat.rezelyn.watheextended.api.config.noellesroles.ConfigHelper.isLoaded()) return;
        builder.option(
            ConfigSettings.NOELLESROLES_MAXIMUM_DEFENSE_VIALS.key(),
            option ->
                option
                    .name(text("category.roles.opt.bartender.maxdefensevials"))
                    .description(text("category.roles.opt.bartender.maxdefensevials.desc"))
                    .defaultValue(ConfigSettings.NOELLESROLES_MAXIMUM_DEFENSE_VIALS.fallback())
                    .controller(
                        Controllers.numberField(
                            Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)));
        builder.alias(
            "roles.noellesroles.defenseVialPrice",
            ConfigSettings.NOELLESROLES_DEFENSE_VIAL_PRICE.key(),
            text("category.roles.opt.bartender.defensevialprice"),
            text("category.roles.opt.bartender.defensevialprice.desc"));
        builder.option(
            ConfigSettings.NOELLESROLES_DEFENSE_MAXIMUM_TIME.key(),
            option ->
                option
                    .name(text("category.roles.opt.bartender.defensemaximumtime"))
                    .description(text("category.roles.opt.bartender.defensemaximumtime.desc"))
                    .defaultValue(ConfigSettings.NOELLESROLES_DEFENSE_MAXIMUM_TIME.fallback())
                    .controller(
                        Controllers.numberField(
                            Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)));
      }
      // Trapper
      case "noellesroles:trapper" -> {
        if (!cat.rezelyn.watheextended.api.config.noellesroles.ConfigHelper.isLoaded()) return;
        builder.option(
            ConfigSettings.NOELLESROLES_TRAPPER_SEES_NAMES.key(),
            option ->
                option
                    .name(text("text.seesnames"))
                    .description(text("category.roles.opt.trapper.seesnames.desc"))
                    .defaultValue(ConfigSettings.NOELLESROLES_TRAPPER_SEES_NAMES.fallback())
                    .controller(Controllers.bool(true))
                    .formatter(ConfigText::onOff));
        builder.alias(
            "roles.noellesroles.roleMinePrice",
            ConfigSettings.NOELLESROLES_ROLE_MINE_PRICE.key(),
            text("category.roles.opt.trapper.mineprice"),
            text("category.roles.opt.trapper.mineprice.desc"));
      }
      // Guesser
      case "noellesroles:guesser" -> {
        if (!cat.rezelyn.watheextended.api.config.noellesroles.ConfigHelper.isLoaded()) return;
        builder.option(
            ConfigSettings.NOELLESROLES_GUESSER_CAN_USE_INSTINCT.key(),
            option ->
                option
                    .name(text("category.roles.opt.guesser.canuseinstinct"))
                    .description(text("category.roles.opt.guesser.canuseinstinct.desc"))
                    .defaultValue(ConfigSettings.NOELLESROLES_GUESSER_CAN_USE_INSTINCT.fallback())
                    .controller(Controllers.bool(true))
                    .formatter(ConfigText::onOff));
      }
      // Infected
      case "noellesroles:infected" -> {
        if (!cat.rezelyn.watheextended.api.config.noellesroles.ConfigHelper.isLoaded()) return;
        builder.option(
            ConfigSettings.NOELLESROLES_INFECTED_KILL_TIME.key(),
            option ->
                option
                    .name(text("category.roles.opt.infected.killtime"))
                    .description(text("category.roles.opt.infected.killtime.desc"))
                    .defaultValue(ConfigSettings.NOELLESROLES_INFECTED_KILL_TIME.fallback())
                    .controller(
                        Controllers.numberField(
                            Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)));
        builder.option(
            ConfigSettings.NOELLESROLES_INFECTED_COUGH_CHANCE.key(),
            option ->
                option
                    .name(text("category.roles.opt.infected.coughchance"))
                    .description(text("category.roles.opt.infected.coughchance.desc"))
                    .defaultValue(ConfigSettings.NOELLESROLES_INFECTED_COUGH_CHANCE.fallback())
                    .controller(Controllers.numberSlider(Integer.class, 0, 100, 1, false))
                    .formatter(value -> Text.literal(value + "%"))
                    .validator(value -> range(value, 0, 100)));
      }
      // Recon
      case "noellesroles:recon" -> {
        if (!cat.rezelyn.watheextended.api.config.noellesroles.ConfigHelper.isLoaded()) return;
        builder.option(
            ConfigSettings.NOELLESROLES_RECONS_SEE_NAMES.key(),
            option ->
                option
                    .name(text("text.seesnames"))
                    .description(text("category.roles.opt.recon.seesnames.desc"))
                    .defaultValue(ConfigSettings.NOELLESROLES_RECONS_SEE_NAMES.fallback())
                    .controller(Controllers.bool(true))
                    .formatter(ConfigText::onOff));
      }
      // Executioner
      case "noellesroles:executioner" -> {
        if (!cat.rezelyn.watheextended.api.config.noellesroles.ConfigHelper.isLoaded()) return;
        builder.option(
            ConfigSettings.NOELLESROLES_EXECUTION_CAN_PICK_UP_GUN.key(),
            option ->
                option
                    .name(text("category.roles.opt.executioner.canpickupgun"))
                    .description(text("category.roles.opt.executioner.canpickupgun.desc"))
                    .defaultValue(ConfigSettings.NOELLESROLES_EXECUTION_CAN_PICK_UP_GUN.fallback())
                    .controller(Controllers.bool(true))
                    .formatter(ConfigText::onOff));
      }
      case "stupid_express:avaricious" -> {
        builder.entry(
            new EntryDefinition.FullWidthLabel(
                "roles.stupid_express:avaricious.text.ability",
                text("text.ability").styled(style -> style.withColor(0xAAAAAA)),
                Text.empty(),
                ctx -> true));

        builder.option(
            ConfigSettings.AVARICIOUS_ABILITY_COOLDOWN.key(),
            option ->
                option
                    .name(text("text.cooldown"))
                    .description(text("category.roles.opt.avaricious.cooldown.desc"))
                    .defaultValue(ConfigSettings.AVARICIOUS_ABILITY_COOLDOWN.fallback())
                    .controller(Controllers.numberField(Integer.class, 0, Integer.MAX_VALUE / 20)));

        builder.option(
            ConfigSettings.AVARICIOUS_BASE_INCOME.key(),
            option ->
                option
                    .name(text("category.roles.opt.avaricious.baseIncome"))
                    .description(text("category.roles.opt.avaricious.baseIncome.desc"))
                    .defaultValue(ConfigSettings.AVARICIOUS_BASE_INCOME.fallback())
                    .controller(Controllers.numberField(Integer.class, 1, Integer.MAX_VALUE)));

        builder.option(
            ConfigSettings.AVARICIOUS_MAX_DISTANCE.key(),
            option ->
                option
                    .name(text("category.roles.opt.avaricious.maxDistance"))
                    .description(text("category.roles.opt.avaricious.maxDistance.desc"))
                    .defaultValue(ConfigSettings.AVARICIOUS_MAX_DISTANCE.fallback())
                    .controller(Controllers.numberField(Float.class, 0f, Float.MAX_VALUE)));

        builder.option(
            ConfigSettings.AVARICIOUS_INCOME_STEP.key(),
            option ->
                option
                    .name(text("category.roles.opt.avaricious.incomeStep"))
                    .description(text("category.roles.opt.avaricious.incomeStep.desc"))
                    .defaultValue(ConfigSettings.AVARICIOUS_INCOME_STEP.fallback())
                    .controller(Controllers.numberField(Float.class, 0f, Float.MAX_VALUE)));
      }

      // Necromancer
      case "stupid_express:necromancer" -> {
        if (!ConfigHelper.isLoaded()) return;
        builder.option(
            ConfigSettings.STUPIDEXPRESS_NECROMANCER_HAS_SHOP.key(),
            option ->
                option
                    .name(text("text.hasshop"))
                    .description(text("category.roles.opt.necromancer.hasshop.desc"))
                    .defaultValue(ConfigSettings.STUPIDEXPRESS_NECROMANCER_HAS_SHOP.fallback())
                    .controller(Controllers.bool(true))
                    .formatter(ConfigText::onOff));
        builder.option(
            ConfigSettings.NECROMANCER_ABILITY_COOLDOWN.key(),
            option ->
                option
                    .name(text("text.cooldown"))
                    .description(text("category.roles.opt.necromancer.cooldown.desc"))
                    .defaultValue(ConfigSettings.NECROMANCER_ABILITY_COOLDOWN.fallback())
                    .controller(Controllers.numberField(Integer.class, 0, Integer.MAX_VALUE / 20)));
      }
      // Arsonist
      case "stupid_express:arsonist" -> {
        if (!ConfigHelper.isLoaded()) return;
        builder.option(
            ConfigSettings.ARSONIST_DOUSED_NOTIFICATION_ENABLED.key(),
            option ->
                option
                    .name(text("category.roles.opt.arsonist.dousednotification"))
                    .description(text("category.roles.opt.arsonist.dousednotification.desc"))
                    .defaultValue(ConfigSettings.ARSONIST_DOUSED_NOTIFICATION_ENABLED.fallback())
                    .controller(Controllers.bool(true))
                    .formatter(ConfigText::onOff));
        builder.option(
            ConfigSettings.ARSONIST_DOUSED_NOTIFICATION_DELAY.key(),
            option ->
                option
                    .name(text("category.roles.opt.arsonist.dousednotificationdelay"))
                    .description(text("category.roles.opt.arsonist.dousednotificationdelay.desc"))
                    .defaultValue(ConfigSettings.ARSONIST_DOUSED_NOTIFICATION_DELAY.fallback())
                    .controller(
                        Controllers.numberField(
                            Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE))
                    .availability(ctx ->
                        Boolean.TRUE.equals(
                            ctx.get(
                                SettingKey.of(
                                    "watheextended.arsonist.dousedNotificationEnabled",
                                    Boolean.class)))));
        builder.option(
            ConfigSettings.STUPIDEXPRESS_ARSONIST_KEEPS_GAME_GOING.key(),
            option ->
                option
                    .name(text("text.keepsgamegoing"))
                    .description(text("category.roles.opt.arsonist.keepsgamegoing.desc"))
                    .defaultValue(ConfigSettings.STUPIDEXPRESS_ARSONIST_KEEPS_GAME_GOING.fallback())
                    .controller(Controllers.bool(true))
                    .formatter(ConfigText::onOff));
      }
      // Amnesiac
      case "stupid_express:amnesiac" -> {
        if (!ConfigHelper.isLoaded()) return;
        builder.option(
            ConfigSettings.STUPIDEXPRESS_AMNESIAC_KEEPS_GAME_GOING.key(),
            option ->
                option
                    .name(text("text.keepsgamegoing"))
                    .description(text("category.roles.opt.amnesiac.keepsgamegoing.desc"))
                    .defaultValue(ConfigSettings.STUPIDEXPRESS_AMNESIAC_KEEPS_GAME_GOING.fallback())
                    .controller(Controllers.bool(true))
                    .formatter(ConfigText::onOff));
        builder.option(
            ConfigSettings.STUPIDEXPRESS_BODIES_GLOW_TO_AMNESIAC.key(),
            option ->
                option
                    .name(text("category.roles.opt.amnesiac.bodiesglow"))
                    .description(text("category.roles.opt.amnesiac.bodiesglow.desc"))
                    .defaultValue(ConfigSettings.STUPIDEXPRESS_BODIES_GLOW_TO_AMNESIAC.fallback())
                    .controller(Controllers.bool(true))
                    .formatter(ConfigText::onOff));
        builder.option(
            ConfigSettings.STUPIDEXPRESS_AMNESIAC_GLOWS_DIFFERENTLY.key(),
            option ->
                option
                    .name(text("category.roles.opt.amnesiac.glowsdifferently"))
                    .description(text("category.roles.opt.amnesiac.glowsdifferently.desc"))
                    .defaultValue(ConfigSettings.STUPIDEXPRESS_AMNESIAC_GLOWS_DIFFERENTLY.fallback())
                    .controller(Controllers.bool(true))
                    .formatter(ConfigText::onOff));
      }
      // Starstruck
      case "starexpress:starstruck" -> {
        if (!cat.rezelyn.watheextended.api.config.starexpress.ConfigHelper.isLoaded()) return;
        builder.entry(
            new EntryDefinition.FullWidthLabel(
                "roles.starexpress:starstruck.text.ability",
                text("text.ability").styled(style -> style.withColor(0xAAAAAA)),
                Text.empty(),
                ctx -> true));
        builder.option(
            ConfigSettings.STAREXPRESS_ABILITY_COOLDOWN.key(),
            option ->
                option
                    .name(text("text.cooldown"))
                    .description(text("category.roles.opt.starstruck.cooldown.desc"))
                    .defaultValue(ConfigSettings.STAREXPRESS_ABILITY_COOLDOWN.fallback())
                    .controller(
                        Controllers.numberField(
                            Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)));
        builder.option(
            ConfigSettings.STAREXPRESS_ABILITY_DURATION.key(),
            option ->
                option
                    .name(text("text.duration"))
                    .description(text("category.roles.opt.starstruck.duration.desc"))
                    .defaultValue(ConfigSettings.STAREXPRESS_ABILITY_DURATION.fallback())
                    .controller(
                        Controllers.numberField(
                            Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)));
        builder.option(
            ConfigSettings.STAREXPRESS_TASK_REDUCES_COOLDOWN.key(),
            option ->
                option
                    .name(text("category.roles.opt.starstruck.taskreducescooldown"))
                    .description(text("category.roles.opt.starstruck.taskreducescooldown.desc"))
                    .defaultValue(ConfigSettings.STAREXPRESS_TASK_REDUCES_COOLDOWN.fallback())
                    .controller(Controllers.bool(true))
                    .formatter(ConfigText::onOff));
        builder.option(
            ConfigSettings.STAREXPRESS_TASK_COOLDOWN_REDUCTION.key(),
            option ->
                option
                    .name(text("category.roles.opt.starstruck.taskcooldownreduction"))
                    .description(text("category.roles.opt.starstruck.taskcooldownreduction.desc"))
                    .defaultValue(ConfigSettings.STAREXPRESS_TASK_COOLDOWN_REDUCTION.fallback())
                    .controller(
                        Controllers.numberField(
                            Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)));
        builder.option(
            ConfigSettings.STAREXPRESS_ABILITY_AFFECTS_MOVEMENT_SPEED.key(),
            option ->
                option
                    .name(text("category.roles.opt.starstruck.affectsmovementspeed"))
                    .description(text("category.roles.opt.starstruck.affectsmovementspeed.desc"))
                    .defaultValue(ConfigSettings.STAREXPRESS_ABILITY_AFFECTS_MOVEMENT_SPEED.fallback())
                    .controller(Controllers.bool(true))
                    .formatter(ConfigText::onOff));
        builder.option(
            ConfigSettings.STAREXPRESS_ABILITY_WALK_SPEED.key(),
            option ->
                option
                    .name(text("category.roles.opt.starstruck.walkspeed"))
                    .description(text("category.roles.opt.starstruck.walkspeed.desc"))
                    .defaultValue(ConfigSettings.STAREXPRESS_ABILITY_WALK_SPEED.fallback())
                    .controller(
                        Controllers.numberField(Float.class, -Float.MAX_VALUE, Float.MAX_VALUE))
                    .formatter(value -> Text.literal(ScreenUtils.format(value)))
                    .validator(value -> range(value, -Float.MAX_VALUE, Float.MAX_VALUE)));
        builder.option(
            ConfigSettings.STAREXPRESS_ABILITY_SPRINT_SPEED.key(),
            option ->
                option
                    .name(text("category.roles.opt.starstruck.sprintspeed"))
                    .description(text("category.roles.opt.starstruck.sprintspeed.desc"))
                    .defaultValue(ConfigSettings.STAREXPRESS_ABILITY_SPRINT_SPEED.fallback())
                    .controller(
                        Controllers.numberField(Float.class, -Float.MAX_VALUE, Float.MAX_VALUE))
                    .formatter(value -> Text.literal(ScreenUtils.format(value)))
                    .validator(value -> range(value, -Float.MAX_VALUE, Float.MAX_VALUE)));
      }
    }
  }
}
