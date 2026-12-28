package cat.rezelyn.watheextended.client.screen.config;

import cat.rezelyn.orelib.api.config.ConfigBuilder.CategoryBuilder;
import cat.rezelyn.orelib.api.config.ConfigBuilder.GroupBuilder;
import cat.rezelyn.orelib.api.controller.Controllers;
import cat.rezelyn.orelib.api.model.EntryDefinition;
import cat.rezelyn.watheextended.WatheExtendedServerConfig;
import cat.rezelyn.watheextended.api.AbilityCue;
import cat.rezelyn.watheextended.api.RolesDisplay;
import cat.rezelyn.watheextended.api.RolesId;
import cat.rezelyn.watheextended.client.screen.ScreenUtils;
import cat.rezelyn.watheextended.network.ServerNetworking.isLoaded;
import net.minecraft.text.Text;

import java.util.*;

import static cat.rezelyn.watheextended.client.screen.ScreenUtils.range;
import static cat.rezelyn.watheextended.client.screen.ScreenUtils.text;

public final class RolesCategory {

    private RolesCategory() {
    }

    public static void build(CategoryBuilder builder, Set<String> denylist) {
        builder.name(text("category.roles")).description(text("category.roles.tooltip"));

        try {
            Set<String> roleId = new LinkedHashSet<>();
            for (String ID : RolesId.get()) {
                if (!ScreenUtils.isDenied(ID, denylist)) roleId.add(ID);
            }

            if (roleId.isEmpty()) {
                builder.entry(new EntryDefinition.FullWidthLabel(
                        "category.roles.empty",
                        text("category.roles.empty").styled(style -> style.withColor(0xFF5555)),
                        Text.empty(),
                        ctx -> true));
            } else {
                Map<String, RolesDisplay.RoleDisplay> roleName = RolesDisplay.get();
                List<String> roles = new ArrayList<>(roleId);

                roles.sort(Comparator.comparingInt(id -> {
                    RolesDisplay.RoleDisplay display = roleName.get(id);
                    return display != null
                            ? display.side().ordinal()
                            : RolesDisplay.Side.NEUTRAL.ordinal();
                }));

                for (String id : roles) {
                    RolesDisplay.RoleDisplay display = roleName.get(id);

                    boolean enabledByDefault = !WatheExtendedServerConfig.HML_DISABLED_ROLES.fallback().contains(id);
                    var chance = WatheExtendedServerConfig.roleChance(id);

                    Text label = (display != null
                            ? display.display().copy().styled(style -> style.withColor(display.color()))
                            : Text.literal(RolesDisplay.prettyName(id)));

                    // Roles
                    builder.group("roles." + id, group -> {
                        group.name(label)
                                .description(Text.empty())
                                .collapsed(true);

                        /// STATE
                        group.option(WatheExtendedServerConfig.roleEnabledKey(id), option -> option
                                .name(text("text.enabled"))
                                .description(Text.literal(id).styled(style -> style.withColor(0x505050)))
                                .defaultValue(enabledByDefault)
                                .controller(Controllers.bool(true))
                                .formatter(ScreenUtils::onOff));

                        /// CHANCE
                        group.option(chance.key(), option -> option
                                .name(text("text.chance"))
                                .description(text("category.roles.chance.desc"))
                                .availability(ctx -> Boolean.TRUE.equals(ctx.get(WatheExtendedServerConfig.roleEnabledKey(id))))
                                .defaultValue(chance.fallback())
                                .controller(Controllers.numberSlider(Float.class, 0.0f, 1.0f, 0.01f, false))
                                .formatter(ScreenUtils::percent)
                                .validator(value -> range(value, 0.0f, 1.0f)));

                        /// OPTIONS
                        roleOptions(id, group);
                    });
                }
            }
        } catch (Throwable throwable) {
            builder.entry(new EntryDefinition.FullWidthLabel(
                    "category.roles.error",
                    text("category.roles.error").styled(style -> style.withColor(0xFF5555)),
                    Text.empty(),
                    ctx -> true));
        }
    }

    private static void roleOptions(String id, GroupBuilder builder) {
        switch (id) {

            // Bellringer
            case "kinswathe:bellringer" -> {
                if (!isLoaded.KinsWathe) return;

                // Ability
                builder.entry(new EntryDefinition.FullWidthLabel(
                        "roles.kinswathe:bellringer.text.ability",
                        text("text.ability").styled(style -> style.withColor(0xAAAAAA)),
                        Text.empty(),
                        ctx -> true));

                /// PRICE
                builder.option(WatheExtendedServerConfig.KINSWATHE_BELLRINGER_ABILITY_PRICE.key(), option -> option
                        .name(text("text.price"))
                        .description(text("category.roles.opt.bellringer.price.desc"))
                        .defaultValue(WatheExtendedServerConfig.KINSWATHE_BELLRINGER_ABILITY_PRICE.fallback())
                        .controller(Controllers.numberField(Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)));

                /// COOLDOWN
                builder.option(WatheExtendedServerConfig.KINSWATHE_BELLRINGER_ABILITY_COOLDOWN.key(), option -> option
                        .name(text("text.cooldown"))
                        .description(text("category.roles.opt.bellringer.cooldown.desc"))
                        .defaultValue(WatheExtendedServerConfig.KINSWATHE_BELLRINGER_ABILITY_COOLDOWN.fallback())
                        .controller(Controllers.numberField(Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)));
            }

            // Bodymaker
            case "kinswathe:bodymaker" -> {
                if (!isLoaded.KinsWathe) return;

                // Ability
                builder.entry(new EntryDefinition.FullWidthLabel(
                        "roles.kinswathe:bodymaker.text.ability",
                        text("text.ability").styled(style -> style.withColor(0xAAAAAA)),
                        Text.empty(),
                        ctx -> true));

                /// COOLDOWN
                builder.option(WatheExtendedServerConfig.KINSWATHE_BODYMAKER_ABILITY_COOLDOWN.key(), option -> option
                        .name(text("text.cooldown"))
                        .description(text("category.roles.opt.bodymaker.cooldown.desc"))
                        .defaultValue(WatheExtendedServerConfig.KINSWATHE_BODYMAKER_ABILITY_COOLDOWN.fallback())
                        .controller(Controllers.numberField(Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)));

                /// CAN CREATE FAKE ROLES
                builder.option(WatheExtendedServerConfig.KINSWATHE_BODYMAKER_ABILITY_FAKE_ROLE.key(), option -> option
                        .name(text("category.roles.opt.bodymaker.fakerole"))
                        .description(text("category.roles.opt.bodymaker.fakerole.desc"))
                        .defaultValue(WatheExtendedServerConfig.KINSWATHE_BODYMAKER_ABILITY_FAKE_ROLE.fallback())
                        .controller(Controllers.bool(true))
                        .formatter(ScreenUtils::onOff));
            }

            // Cleaner
            case "kinswathe:cleaner" -> {
                if (!isLoaded.KinsWathe) return;

                /// BARREL COIN BONUS
                builder.option(WatheExtendedServerConfig.CLEANER_ACID_BARREL_COIN_BONUS_ENABLED.key(), option -> option
                        .name(text("category.roles.opt.cleaner.acidbarrelbonusenabled"))
                        .description(text("category.roles.opt.cleaner.acidbarrelbonusenabled.desc"))
                        .defaultValue(WatheExtendedServerConfig.CLEANER_ACID_BARREL_COIN_BONUS_ENABLED.fileDefault())
                        .controller(Controllers.bool(true))
                        .formatter(ScreenUtils::onOff));

                /// COIN BONUS AMOUNT
                builder.option(WatheExtendedServerConfig.CLEANER_ACID_BARREL_COINS.key(), option -> option
                        .name(text("category.roles.opt.cleaner.acidbarrelcoins"))
                        .description(text("category.roles.opt.cleaner.acidbarrelcoins.desc"))
                        .defaultValue(WatheExtendedServerConfig.CLEANER_ACID_BARREL_COINS.fileDefault())
                        .controller(Controllers.numberField(Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE))
                        .availability(ctx -> Boolean.TRUE.equals(ctx.get(
                                WatheExtendedServerConfig.CLEANER_ACID_BARREL_COIN_BONUS_ENABLED.key()))));

                // Ability
                builder.entry(new EntryDefinition.FullWidthLabel(
                        "roles.kinswathe:cleaner.text.ability",
                        text("text.ability").styled(style -> style.withColor(0xAAAAAA)),
                        Text.empty(),
                        ctx -> true));

                /// PRICE
                builder.option(WatheExtendedServerConfig.KINSWATHE_CLEANER_ABILITY_PRICE.key(), option -> option
                        .name(text("text.price"))
                        .description(text("category.roles.opt.cleaner.price.desc"))
                        .defaultValue(WatheExtendedServerConfig.KINSWATHE_CLEANER_ABILITY_PRICE.fallback())
                        .controller(Controllers.numberField(Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)));

                /// COOLDOWN
                builder.option(WatheExtendedServerConfig.KINSWATHE_CLEANER_ABILITY_COOLDOWN.key(), option -> option
                        .name(text("text.cooldown"))
                        .description(text("category.roles.opt.cleaner.cooldown.desc"))
                        .defaultValue(WatheExtendedServerConfig.KINSWATHE_CLEANER_ABILITY_COOLDOWN.fallback())
                        .controller(Controllers.numberField(Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)));

                /// PLAYER LIMIT
                builder.option(WatheExtendedServerConfig.CLEANER_PLAYER_LIMIT.key(), option -> option
                        .name(text("text.playerlimit"))
                        .description(text("category.roles.opt.cleaner.playerlimit.desc"))
                        .defaultValue(WatheExtendedServerConfig.CLEANER_PLAYER_LIMIT.fileDefault())
                        .controller(Controllers.numberField(Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)));
            }

            // Detective
            case "kinswathe:detective" -> {
                if (!isLoaded.KinsWathe) return;

                // Ability
                builder.entry(new EntryDefinition.FullWidthLabel(
                        "roles.kinswathe:detective.text.ability",
                        text("text.ability").styled(style -> style.withColor(0xAAAAAA)),
                        Text.empty(),
                        ctx -> true));

                /// PRICE
                builder.option(WatheExtendedServerConfig.KINSWATHE_DETECTIVE_ABILITY_PRICE.key(), option -> option
                        .name(text("text.price"))
                        .description(text("category.roles.opt.detective.price.desc"))
                        .defaultValue(WatheExtendedServerConfig.KINSWATHE_DETECTIVE_ABILITY_PRICE.fallback())
                        .controller(Controllers.numberField(Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)));

                /// COOLDOWN
                builder.option(WatheExtendedServerConfig.KINSWATHE_DETECTIVE_ABILITY_COOLDOWN.key(), option -> option
                        .name(text("text.cooldown"))
                        .description(text("category.roles.opt.detective.cooldown.desc"))
                        .defaultValue(WatheExtendedServerConfig.KINSWATHE_DETECTIVE_ABILITY_COOLDOWN.fallback())
                        .controller(Controllers.numberField(Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)));
            }

            // Dreamer
            case "kinswathe:dreamer" -> {
                if (!isLoaded.KinsWathe) return;

                /// DREAM IMPRINT ITEM COUNT
                builder.option(WatheExtendedServerConfig.KINSWATHE_DREAMER_INITIAL_ITEM_QUANTITY.key(), option -> option
                        .name(text("category.roles.opt.dreamer.initialquantity"))
                        .description(text("category.roles.opt.dreamer.initialquantity.desc"))
                        .defaultValue(WatheExtendedServerConfig.KINSWATHE_DREAMER_INITIAL_ITEM_QUANTITY.fallback())
                        .controller(Controllers.numberField(Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)));

                /// IMPRINT NOTIFICATION
                builder.option(WatheExtendedServerConfig.DREAMER_IMPRINT_NOTIFICATION_ENABLED.key(), option -> option
                        .name(text("category.roles.opt.dreamer.imprintnotification"))
                        .description(text("category.roles.opt.dreamer.imprintnotification.desc"))
                        .defaultValue(WatheExtendedServerConfig.DREAMER_IMPRINT_NOTIFICATION_ENABLED.fileDefault())
                        .controller(Controllers.bool(true))
                        .formatter(ScreenUtils::onOff));
            }

            // Drugmaker
            case "kinswathe:drugmaker" -> {
                if (!isLoaded.KinsWathe) return;

                /// PLAYER LIMIT
                builder.option(WatheExtendedServerConfig.KINSWATHE_DRUGMAKER_PLAYER_LIMIT.key(), option -> option
                        .name(text("text.playerlimit"))
                        .description(text("category.roles.opt.drugmaker.playerlimit.desc"))
                        .defaultValue(WatheExtendedServerConfig.KINSWATHE_DRUGMAKER_PLAYER_LIMIT.fallback())
                        .controller(Controllers.numberField(Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)));

                /// HAS PASSIVE INCOME
                builder.option(WatheExtendedServerConfig.KINSWATHE_DRUGMAKER_GET_COINS.key(), option -> option
                        .name(text("category.roles.opt.drugmaker.killincome"))
                        .description(text("category.roles.opt.drugmaker.killincome.desc"))
                        .defaultValue(WatheExtendedServerConfig.KINSWATHE_DRUGMAKER_GET_COINS.fallback())
                        .controller(Controllers.numberField(Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)));
            }

            // Hacker
            case "kinswathe:hacker" -> {
                if (!isLoaded.KinsWathe) return;

                /// PLAYER LIMIT
                builder.option(WatheExtendedServerConfig.KINSWATHE_HACKER_PLAYER_LIMIT.key(), option -> option
                        .name(text("text.playerlimit"))
                        .description(text("category.roles.opt.hacker.playerlimit.desc"))
                        .defaultValue(WatheExtendedServerConfig.KINSWATHE_HACKER_PLAYER_LIMIT.fallback())
                        .controller(Controllers.numberField(Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)));

                /// GENERATE WITH MIMIC
                builder.option(WatheExtendedServerConfig.KINSWATHE_HACKER_GENERATE_WITH_MIMIC.key(), option -> option
                        .name(text("category.roles.opt.hacker.generatewithmimic"))
                        .description(text("category.roles.opt.hacker.generatewithmimic.desc"))
                        .defaultValue(WatheExtendedServerConfig.KINSWATHE_HACKER_GENERATE_WITH_MIMIC.fallback())
                        .controller(Controllers.bool(true)));

                /// HACKING TIME
                builder.option(WatheExtendedServerConfig.KINSWATHE_HACKER_HACKING_TIME.key(), option -> option
                        .name(text("category.roles.opt.hacker.hackingtime"))
                        .description(text("category.roles.opt.hacker.hackingtime.desc"))
                        .defaultValue(WatheExtendedServerConfig.KINSWATHE_HACKER_HACKING_TIME.fallback())
                        .controller(Controllers.numberField(Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)));

                /// HAS SHOP
                builder.option(WatheExtendedServerConfig.KINSWATHE_HACKER_HAS_SHOP.key(), option -> option
                        .name(text("text.hasshop"))
                        .description(text("category.roles.opt.hacker.hasshop.desc"))
                        .defaultValue(WatheExtendedServerConfig.KINSWATHE_HACKER_HAS_SHOP.fallback())
                        .controller(Controllers.bool(true))
                        .formatter(ScreenUtils::onOff));
            }

            // Hunter
            case "kinswathe:hunter" -> {
                if (!isLoaded.KinsWathe) return;

                // Ability
                builder.entry(new EntryDefinition.FullWidthLabel(
                        "roles.kinswathe:hunter.text.ability",
                        text("text.ability").styled(style -> style.withColor(0xAAAAAA)),
                        Text.empty(),
                        ctx -> true));

                /// PRICE
                builder.option(WatheExtendedServerConfig.KINSWATHE_HUNTER_ABILITY_PRICE.key(), option -> option
                        .name(text("text.price"))
                        .description(text("category.roles.opt.hunter.price.desc"))
                        .defaultValue(WatheExtendedServerConfig.KINSWATHE_HUNTER_ABILITY_PRICE.fallback())
                        .controller(Controllers.numberField(Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)));

                /// COOLDOWN
                builder.option(WatheExtendedServerConfig.KINSWATHE_HUNTER_ABILITY_COOLDOWN.key(), option -> option
                        .name(text("text.cooldown"))
                        .description(text("category.roles.opt.hunter.cooldown.desc"))
                        .defaultValue(WatheExtendedServerConfig.KINSWATHE_HUNTER_ABILITY_COOLDOWN.fallback())
                        .controller(Controllers.numberField(Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)));
            }

            // Judge
            case "kinswathe:judge" -> {
                if (!isLoaded.KinsWathe) return;

                // Ability
                builder.entry(new EntryDefinition.FullWidthLabel(
                        "roles.kinswathe:judge.text.ability",
                        text("text.ability").styled(style -> style.withColor(0xAAAAAA)),
                        Text.empty(),
                        ctx -> true));

                /// PRICE
                builder.option(WatheExtendedServerConfig.KINSWATHE_JUDGE_ABILITY_PRICE.key(), option -> option
                        .name(text("text.price"))
                        .description(text("category.roles.opt.judge.price.desc"))
                        .defaultValue(WatheExtendedServerConfig.KINSWATHE_JUDGE_ABILITY_PRICE.fallback())
                        .controller(Controllers.numberField(Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)));

                /// COOLDOWN
                builder.option(WatheExtendedServerConfig.KINSWATHE_JUDGE_ABILITY_COOLDOWN.key(), option -> option
                        .name(text("text.cooldown"))
                        .description(text("category.roles.opt.judge.cooldown.desc"))
                        .defaultValue(WatheExtendedServerConfig.KINSWATHE_JUDGE_ABILITY_COOLDOWN.fallback())
                        .controller(Controllers.numberField(Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)));

                /// DURATION
                builder.option(WatheExtendedServerConfig.KINSWATHE_JUDGE_ABILITY_GLOWING.key(), option -> option
                        .name(text("text.duration"))
                        .description(text("category.roles.opt.judge.duration.desc"))
                        .defaultValue(WatheExtendedServerConfig.KINSWATHE_JUDGE_ABILITY_GLOWING.fallback())
                        .controller(Controllers.numberField(Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)));
            }

            // Licensed Villian
            case "kinswathe:licensed_villain" -> {
                if (!isLoaded.KinsWathe) return;

                /// PLAYER LIMIT
                builder.option(WatheExtendedServerConfig.KINSWATHE_LICENSED_VILLAIN_PLAYER_LIMIT.key(), option -> option
                        .name(text("text.playerlimit"))
                        .description(text("category.roles.opt.licensedvillain.playerlimit.desc"))
                        .defaultValue(WatheExtendedServerConfig.KINSWATHE_LICENSED_VILLAIN_PLAYER_LIMIT.fallback())
                        .controller(Controllers.numberField(Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)));
            }

            // Physician
            case "kinswathe:physician" -> {
                if (!isLoaded.KinsWathe) return;

                /// SELF-HEAL
                builder.option(WatheExtendedServerConfig.KINSWATHE_PHYSICIAN_SELF_HEAL.key(), option -> option
                        .name(text("category.roles.opt.physician.selfheal"))
                        .description(text("category.roles.opt.physician.selfheal.desc"))
                        .defaultValue(WatheExtendedServerConfig.KINSWATHE_PHYSICIAN_SELF_HEAL.fileDefault())
                        .controller(Controllers.bool(true))
                        .formatter(ScreenUtils::onOff));

                /// DISABLE DEATH REASON
                builder.option(WatheExtendedServerConfig.KINSWATHE_DISABLE_PHYSICIAN_DEATH_REASON.key(), option -> option
                        .name(text("category.roles.opt.physician.disabledeathreason"))
                        .description(text("category.roles.opt.physician.disabledeathreason.desc"))
                        .defaultValue(WatheExtendedServerConfig.KINSWATHE_DISABLE_PHYSICIAN_DEATH_REASON.fileDefault())
                        .controller(Controllers.bool(true))
                        .formatter(ScreenUtils::onOff));

                /// MEDICAL KIT VISIBLE PLAYER LIMIT
                builder.option(WatheExtendedServerConfig.MEDICAL_KIT_VISIBLE_PLAYER_COUNT.key(), option -> option
                        .name(text("category.roles.opt.physician.medicalkitcountvisible"))
                        .description(text("category.roles.opt.physician.medicalkitcountvisible.desc"))
                        .defaultValue(WatheExtendedServerConfig.MEDICAL_KIT_VISIBLE_PLAYER_COUNT.fileDefault())
                        .controller(Controllers.numberField(Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)));
            }

            // Robot
            case "kinswathe:robot" -> {
                if (!isLoaded.KinsWathe) return;

                // Ability
                builder.entry(new EntryDefinition.FullWidthLabel(
                        "roles.kinswathe:robot.text.ability",
                        text("text.ability").styled(style -> style.withColor(0xAAAAAA)),
                        Text.empty(),
                        ctx -> true));

                /// COOLDOWN
                builder.option(WatheExtendedServerConfig.KINSWATHE_ROBOT_ABILITY_COOLDOWN.key(), option -> option
                        .name(text("text.cooldown"))
                        .description(text("category.roles.opt.robot.cooldown.desc"))
                        .defaultValue(WatheExtendedServerConfig.KINSWATHE_ROBOT_ABILITY_COOLDOWN.fallback())
                        .controller(Controllers.numberField(Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)));

                /// DURATION
                builder.option(WatheExtendedServerConfig.KINSWATHE_ROBOT_ABILITY_DURATION.key(), option -> option
                        .name(text("text.duration"))
                        .description(text("category.roles.opt.robot.duration.desc"))
                        .defaultValue(WatheExtendedServerConfig.KINSWATHE_ROBOT_ABILITY_DURATION.fallback())
                        .controller(Controllers.numberField(Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)));
            }

            // Voodoo
            case "noellesroles:voodoo" -> {
                if (!isLoaded.NoellesRoles) return;

                /// SHOT LIKE EVIL
                builder.option(WatheExtendedServerConfig.NOELLESROLES_VOODOO_SHOT_LIKE_EVIL.key(), option -> option
                        .name(text("category.roles.opt.voodoo.shotlikeevil"))
                        .description(text("category.roles.opt.voodoo.shotlikeevil.desc"))
                        .defaultValue(WatheExtendedServerConfig.NOELLESROLES_VOODOO_SHOT_LIKE_EVIL.fallback())
                        .controller(Controllers.bool(true))
                        .formatter(ScreenUtils::onOff));

                // Ability
                builder.entry(new EntryDefinition.FullWidthLabel(
                        "roles.noellesroles:voodoo.text.ability",
                        text("text.ability").styled(style -> style.withColor(0xAAAAAA)),
                        Text.empty(),
                        ctx -> true));

                /// ALLOW NATURAL DEATH
                builder.option(WatheExtendedServerConfig.NOELLESROLES_VOODOO_NON_KILLER_DEATHS.key(), option -> option
                        .name(text("category.roles.opt.voodoo.nonkillerdeaths"))
                        .description(text("category.roles.opt.voodoo.nonkillerdeaths.desc"))
                        .defaultValue(WatheExtendedServerConfig.NOELLESROLES_VOODOO_NON_KILLER_DEATHS.fallback())
                        .controller(Controllers.bool(true))
                        .formatter(ScreenUtils::onOff));
            }

            // Morphling
            case "noellesroles:morphling" -> {
                if (!isLoaded.NoellesRoles) return;

                /// MORPH PSYCHOSIS
                builder.alias(
                        "roles.noellesroles.insanePlayersSeeMorphs",
                        WatheExtendedServerConfig.NOELLESROLES_INSANE_PLAYERS_SEE_MORPHS.key(),
                        text("category.roles.opt.morphling.morphpsychosis"),
                        text("category.roles.opt.morphling.morphpsychosis.desc"));

                // Ability
                builder.entry(new EntryDefinition.FullWidthLabel(
                        "roles.noellesroles:morphling.text.ability",
                        text("text.ability").styled(style -> style.withColor(0xAAAAAA)),
                        Text.empty(),
                        ctx -> true));

                /// COOLDOWN
                builder.option(WatheExtendedServerConfig.MORPHLING_ABILITY_COOLDOWN.key(), option -> option
                        .name(text("text.cooldown"))
                        .description(text("category.roles.opt.morphling.cooldown.desc"))
                        .defaultValue(WatheExtendedServerConfig.MORPHLING_ABILITY_COOLDOWN.fileDefault())
                        .controller(Controllers.numberField(Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)));

                /// DURATION
                builder.option(WatheExtendedServerConfig.MORPHLING_ABILITY_DURATION.key(), option -> option
                        .name(text("text.duration"))
                        .description(text("category.roles.opt.morphling.duration.desc"))
                        .defaultValue(WatheExtendedServerConfig.MORPHLING_ABILITY_DURATION.fileDefault())
                        .controller(Controllers.numberField(Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)));

                /// CAN CANCEL
                builder.option(WatheExtendedServerConfig.MORPHLING_CAN_CANCEL_ABILITY.key(), option -> option
                        .name(text("text.cancancelability"))
                        .description(text("category.roles.opt.morphling.cancancelability.desc"))
                        .defaultValue(WatheExtendedServerConfig.MORPHLING_CAN_CANCEL_ABILITY.fileDefault())
                        .controller(Controllers.bool(true))
                        .formatter(ScreenUtils::onOff));
            }

            // Phantom
            case "noellesroles:phantom" -> {
                if (!isLoaded.NoellesRoles) return;

                // Ability
                builder.entry(new EntryDefinition.FullWidthLabel(
                        "roles.noellesroles:phantom.text.ability",
                        text("text.ability").styled(style -> style.withColor(0xAAAAAA)),
                        Text.empty(),
                        ctx -> true));

                /// COOLDOWN
                builder.option(WatheExtendedServerConfig.PHANTOM_ABILITY_COOLDOWN.key(), option -> option
                        .name(text("text.cooldown"))
                        .description(text("category.roles.opt.phantom.cooldown.desc"))
                        .defaultValue(WatheExtendedServerConfig.PHANTOM_ABILITY_COOLDOWN.fileDefault())
                        .controller(Controllers.numberField(Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)));

                /// DURATION
                builder.option(WatheExtendedServerConfig.PHANTOM_ABILITY_DURATION.key(), option -> option
                        .name(text("text.duration"))
                        .description(text("category.roles.opt.phantom.duration.desc"))
                        .defaultValue(WatheExtendedServerConfig.PHANTOM_ABILITY_DURATION.fileDefault())
                        .controller(Controllers.numberField(Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)));

                /// CAN CANCEL
                builder.option(WatheExtendedServerConfig.PHANTOM_CAN_CANCEL_ABILITY.key(), option -> option
                        .name(text("text.cancancelability"))
                        .description(text("category.roles.opt.phantom.cancancelability.desc"))
                        .defaultValue(WatheExtendedServerConfig.PHANTOM_CAN_CANCEL_ABILITY.fileDefault())
                        .controller(Controllers.bool(true))
                        .formatter(ScreenUtils::onOff));
            }

            // Conductor
            case "noellesroles:conductor" -> {
                if (!isLoaded.NoellesRoles) return;

                /// KEY VISIBLE PLAYER LIMIT
                builder.option(WatheExtendedServerConfig.NOELLESROLES_PLAYER_COUNT_TO_MAKE_CONDUCTER_KEY_VISIBLE.key(), option -> option
                        .name(text("category.roles.opt.conductor.keycountvisible"))
                        .description(text("category.roles.opt.conductor.keycountvisible.desc"))
                        .defaultValue(WatheExtendedServerConfig.NOELLESROLES_PLAYER_COUNT_TO_MAKE_CONDUCTER_KEY_VISIBLE.fallback())
                        .controller(Controllers.numberField(Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)));
            }

            // Bartender
            case "noellesroles:bartender" -> {
                if (!isLoaded.NoellesRoles) return;

                /// MAXIMUM DEFENSE VIALS
                builder.option(WatheExtendedServerConfig.NOELLESROLES_MAXIMUM_DEFENSE_VIALS.key(), option -> option
                        .name(text("category.roles.opt.bartender.maxdefensevials"))
                        .description(text("category.roles.opt.bartender.maxdefensevials.desc"))
                        .defaultValue(WatheExtendedServerConfig.NOELLESROLES_MAXIMUM_DEFENSE_VIALS.fallback())
                        .controller(Controllers.numberField(Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)));

                /// DEFENSE VIAL PRICE
                builder.alias(
                        "roles.noellesroles.defenseVialPrice",
                        WatheExtendedServerConfig.NOELLESROLES_DEFENSE_VIAL_PRICE.key(),
                        text("category.roles.opt.bartender.defensevialprice"),
                        text("category.roles.opt.bartender.defensevialprice.desc"));

                /// DEFENSE VIAL TIME
                builder.option(WatheExtendedServerConfig.NOELLESROLES_DEFENSE_MAXIMUM_TIME.key(), option -> option
                        .name(text("category.roles.opt.bartender.defensemaximumtime"))
                        .description(text("category.roles.opt.bartender.defensemaximumtime.desc"))
                        .defaultValue(WatheExtendedServerConfig.NOELLESROLES_DEFENSE_MAXIMUM_TIME.fallback())
                        .controller(Controllers.numberField(Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)));
            }

            // Trapper
            case "noellesroles:trapper" -> {
                if (!isLoaded.NoellesRoles) return;

                /// SEES NAMES
                builder.option(WatheExtendedServerConfig.NOELLESROLES_TRAPPER_SEES_NAMES.key(), option -> option
                        .name(text("text.seesnames"))
                        .description(text("category.roles.opt.trapper.seesnames.desc"))
                        .defaultValue(WatheExtendedServerConfig.NOELLESROLES_TRAPPER_SEES_NAMES.fallback())
                        .controller(Controllers.bool(true))
                        .formatter(ScreenUtils::onOff));

                /// ROLE MINE PRICE
                builder.alias(
                        "roles.noellesroles.roleMinePrice",
                        WatheExtendedServerConfig.NOELLESROLES_ROLE_MINE_PRICE.key(),
                        text("category.roles.opt.trapper.mineprice"),
                        text("category.roles.opt.trapper.mineprice.desc"));
            }

            // Infected
            case "noellesroles:infected" -> {
                if (!isLoaded.NoellesRoles) return;

                /// INFECTED KILL TIME
                builder.option(WatheExtendedServerConfig.NOELLESROLES_INFECTED_KILL_TIME.key(), option -> option
                        .name(text("category.roles.opt.infected.killtime"))
                        .description(text("category.roles.opt.infected.killtime.desc"))
                        .defaultValue(WatheExtendedServerConfig.NOELLESROLES_INFECTED_KILL_TIME.fallback())
                        .controller(Controllers.numberField(Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)));

                /// COUGH CHANGE
                builder.option(WatheExtendedServerConfig.NOELLESROLES_INFECTED_COUGH_CHANCE.key(), option -> option
                        .name(text("category.roles.opt.infected.coughchance"))
                        .description(text("category.roles.opt.infected.coughchance.desc"))
                        .defaultValue(WatheExtendedServerConfig.NOELLESROLES_INFECTED_COUGH_CHANCE.fallback())
                        .controller(Controllers.numberSlider(Integer.class, 0, 100, 1, false))
                        .formatter(value -> Text.literal(value + "%"))
                        .validator(value -> range(value, 0, 100)));
            }

            // Recon
            case "noellesroles:recon" -> {
                if (!isLoaded.NoellesRoles) return;

                /// SEES NAMES
                builder.option(WatheExtendedServerConfig.NOELLESROLES_RECONS_SEE_NAMES.key(), option -> option
                        .name(text("text.seesnames"))
                        .description(text("category.roles.opt.recon.seesnames.desc"))
                        .defaultValue(WatheExtendedServerConfig.NOELLESROLES_RECONS_SEE_NAMES.fallback())
                        .controller(Controllers.bool(true))
                        .formatter(ScreenUtils::onOff));
            }

            // Executioner
            case "noellesroles:executioner" -> {
                if (!isLoaded.NoellesRoles) return;

                /// CAN PICK UP GUN
                builder.option(WatheExtendedServerConfig.NOELLESROLES_EXECUTION_CAN_PICK_UP_GUN.key(), option -> option
                        .name(text("category.roles.opt.executioner.canpickupgun"))
                        .description(text("category.roles.opt.executioner.canpickupgun.desc"))
                        .defaultValue(WatheExtendedServerConfig.NOELLESROLES_EXECUTION_CAN_PICK_UP_GUN.fallback())
                        .controller(Controllers.bool(true))
                        .formatter(ScreenUtils::onOff));
            }

            // Avaricious
            case "stupid_express:avaricious" -> {
                if (!isLoaded.StupidExpress) return;

                // Ability
                builder.entry(new EntryDefinition.FullWidthLabel(
                        "roles.stupid_express:avaricious.text.ability",
                        text("text.ability").styled(style -> style.withColor(0xAAAAAA)),
                        Text.empty(),
                        ctx -> true));

                /// COOLDOWN
                builder.option(WatheExtendedServerConfig.AVARICIOUS_ABILITY_COOLDOWN.key(), option -> option
                        .name(text("text.cooldown"))
                        .description(text("category.roles.opt.avaricious.cooldown.desc"))
                        .defaultValue(WatheExtendedServerConfig.AVARICIOUS_ABILITY_COOLDOWN.fileDefault())
                        .controller(Controllers.numberField(Integer.class, 0, Integer.MAX_VALUE / 20)));

                /// INCOME
                builder.option(WatheExtendedServerConfig.AVARICIOUS_BASE_INCOME.key(), option -> option
                        .name(text("category.roles.opt.avaricious.baseIncome"))
                        .description(text("category.roles.opt.avaricious.baseIncome.desc"))
                        .defaultValue(WatheExtendedServerConfig.AVARICIOUS_BASE_INCOME.fileDefault())
                        .controller(Controllers.numberField(Integer.class, 1, Integer.MAX_VALUE)));

                /// INCOME MULTIPLIER
                builder.option(WatheExtendedServerConfig.AVARICIOUS_INCOME_STEP.key(), option -> option
                        .name(text("category.roles.opt.avaricious.incomeStep"))
                        .description(text("category.roles.opt.avaricious.incomeStep.desc"))
                        .defaultValue(WatheExtendedServerConfig.AVARICIOUS_INCOME_STEP.fileDefault())
                        .controller(Controllers.numberField(Float.class, 0f, Float.MAX_VALUE)));

                /// MAXIMUM DISTANCE
                builder.option(WatheExtendedServerConfig.AVARICIOUS_MAX_DISTANCE.key(), option -> option
                        .name(text("category.roles.opt.avaricious.maxDistance"))
                        .description(text("category.roles.opt.avaricious.maxDistance.desc"))
                        .defaultValue(WatheExtendedServerConfig.AVARICIOUS_MAX_DISTANCE.fileDefault())
                        .controller(Controllers.numberField(Float.class, 0f, Float.MAX_VALUE)));
            }

            // Necromancer
            case "stupid_express:necromancer" -> {
                if (!isLoaded.StupidExpress) return;

                /// HAS SHOP
                builder.option(WatheExtendedServerConfig.STUPIDEXPRESS_NECROMANCER_HAS_SHOP.key(), option -> option
                        .name(text("text.hasshop"))
                        .description(text("category.roles.opt.necromancer.hasshop.desc"))
                        .defaultValue(WatheExtendedServerConfig.STUPIDEXPRESS_NECROMANCER_HAS_SHOP.fallback())
                        .controller(Controllers.bool(true))
                        .formatter(ScreenUtils::onOff));

                // Ability
                builder.entry(new EntryDefinition.FullWidthLabel(
                        "roles.stupid_express:necromancer.text.ability",
                        text("text.ability").styled(style -> style.withColor(0xAAAAAA)),
                        Text.empty(),
                        ctx -> true));

                /// COOLDOWN
                builder.option(WatheExtendedServerConfig.NECROMANCER_ABILITY_COOLDOWN.key(), option -> option
                        .name(text("text.cooldown"))
                        .description(text("category.roles.opt.necromancer.cooldown.desc"))
                        .defaultValue(WatheExtendedServerConfig.NECROMANCER_ABILITY_COOLDOWN.fileDefault())
                        .controller(Controllers.numberField(Integer.class, 0, Integer.MAX_VALUE / 20)));
            }

            // Thief
            case "stupid_express:thief" -> {
                if (!isLoaded.StupidExpress) return;

                // Ability
                builder.entry(new EntryDefinition.FullWidthLabel(
                        "roles.stupid_express:thief.text.ability",
                        text("text.ability").styled(style -> style.withColor(0xAAAAAA)),
                        Text.empty(),
                        ctx -> true));

                /// COOLDOWN
                builder.option(WatheExtendedServerConfig.THIEF_ABILITY_COOLDOWN.key(), option -> option
                        .name(text("text.cooldown"))
                        .description(text("category.roles.opt.thief.cooldown.desc"))
                        .defaultValue(WatheExtendedServerConfig.THIEF_ABILITY_COOLDOWN.fileDefault())
                        .controller(Controllers.numberField(Integer.class, 0, Integer.MAX_VALUE / 20)));
            }

            // Arsonist
            case "stupid_express:arsonist" -> {
                if (!isLoaded.StupidExpress) return;

                /// DOUSED NOTIFICATION
                builder.option(WatheExtendedServerConfig.ARSONIST_DOUSED_NOTIFICATION_ENABLED.key(), option -> option
                        .name(text("category.roles.opt.arsonist.dousednotification"))
                        .description(text("category.roles.opt.arsonist.dousednotification.desc"))
                        .defaultValue(WatheExtendedServerConfig.ARSONIST_DOUSED_NOTIFICATION_ENABLED.fileDefault())
                        .controller(Controllers.bool(true))
                        .formatter(ScreenUtils::onOff));

                /// DOUSED NOTIFICATION DELAY
                builder.option(WatheExtendedServerConfig.ARSONIST_DOUSED_NOTIFICATION_DELAY.key(), option -> option
                        .name(text("category.roles.opt.arsonist.dousednotificationdelay"))
                        .description(text("category.roles.opt.arsonist.dousednotificationdelay.desc"))
                        .defaultValue(WatheExtendedServerConfig.ARSONIST_DOUSED_NOTIFICATION_DELAY.fileDefault())
                        .controller(Controllers.numberField(Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE))
                        .availability(ctx -> Boolean.TRUE.equals(ctx.get(
                                WatheExtendedServerConfig.ARSONIST_DOUSED_NOTIFICATION_ENABLED.key()))));

                /// KEEPS GAME GOING
                builder.option(WatheExtendedServerConfig.STUPIDEXPRESS_ARSONIST_KEEPS_GAME_GOING.key(), option -> option
                        .name(text("text.keepsgamegoing"))
                        .description(text("category.roles.opt.arsonist.keepsgamegoing.desc"))
                        .defaultValue(WatheExtendedServerConfig.STUPIDEXPRESS_ARSONIST_KEEPS_GAME_GOING.fallback())
                        .controller(Controllers.bool(true))
                        .formatter(ScreenUtils::onOff));
            }

            // Amnesiac
            case "stupid_express:amnesiac" -> {
                if (!isLoaded.StupidExpress) return;

                /// KEEPS GAME GOING
                builder.option(WatheExtendedServerConfig.STUPIDEXPRESS_AMNESIAC_KEEPS_GAME_GOING.key(), option -> option
                        .name(text("text.keepsgamegoing"))
                        .description(text("category.roles.opt.amnesiac.keepsgamegoing.desc"))
                        .defaultValue(WatheExtendedServerConfig.STUPIDEXPRESS_AMNESIAC_KEEPS_GAME_GOING.fileDefault())
                        .controller(Controllers.bool(true))
                        .formatter(ScreenUtils::onOff));

                /// BODIES GLOW
                builder.option(WatheExtendedServerConfig.STUPIDEXPRESS_BODIES_GLOW_TO_AMNESIAC.key(), option -> option
                        .name(text("category.roles.opt.amnesiac.bodiesglow"))
                        .description(text("category.roles.opt.amnesiac.bodiesglow.desc"))
                        .defaultValue(WatheExtendedServerConfig.STUPIDEXPRESS_BODIES_GLOW_TO_AMNESIAC.fallback())
                        .controller(Controllers.bool(true))
                        .formatter(ScreenUtils::onOff));

                /// GLOWS DIFFERENTLY
                builder.option(WatheExtendedServerConfig.STUPIDEXPRESS_AMNESIAC_GLOWS_DIFFERENTLY.key(), option -> option
                        .name(text("category.roles.opt.amnesiac.glowsdifferently"))
                        .description(text("category.roles.opt.amnesiac.glowsdifferently.desc"))
                        .defaultValue(WatheExtendedServerConfig.STUPIDEXPRESS_AMNESIAC_GLOWS_DIFFERENTLY.fallback())
                        .controller(Controllers.bool(true))
                        .formatter(ScreenUtils::onOff));
            }

            // Starstruck
            case "starexpress:starstruck" -> {
                if (!isLoaded.StarExpress) return;

                // Ability
                builder.entry(new EntryDefinition.FullWidthLabel(
                        "roles.starexpress:starstruck.text.ability",
                        text("text.ability").styled(style -> style.withColor(0xAAAAAA)),
                        Text.empty(),
                        ctx -> true));

                /// COOLDOWN
                builder.option(WatheExtendedServerConfig.STAREXPRESS_ABILITY_COOLDOWN.key(), option -> option
                        .name(text("text.cooldown"))
                        .description(text("category.roles.opt.starstruck.cooldown.desc"))
                        .defaultValue(WatheExtendedServerConfig.STAREXPRESS_ABILITY_COOLDOWN.fallback())
                        .controller(Controllers.numberField(Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)));

                /// DURATION
                builder.option(WatheExtendedServerConfig.STAREXPRESS_ABILITY_DURATION.key(), option -> option
                        .name(text("text.duration"))
                        .description(text("category.roles.opt.starstruck.duration.desc"))
                        .defaultValue(WatheExtendedServerConfig.STAREXPRESS_ABILITY_DURATION.fallback())
                        .controller(Controllers.numberField(Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)));

                /// TASK RECUDE COOLDOWN
                builder.option(WatheExtendedServerConfig.STAREXPRESS_TASK_REDUCES_COOLDOWN.key(), option -> option
                        .name(text("category.roles.opt.starstruck.taskreducescooldown"))
                        .description(text("category.roles.opt.starstruck.taskreducescooldown.desc"))
                        .defaultValue(WatheExtendedServerConfig.STAREXPRESS_TASK_REDUCES_COOLDOWN.fallback())
                        .controller(Controllers.bool(true))
                        .formatter(ScreenUtils::onOff));

                /// TASK COOLDOWN REDUCTION
                builder.option(WatheExtendedServerConfig.STAREXPRESS_TASK_COOLDOWN_REDUCTION.key(), option -> option
                        .name(text("category.roles.opt.starstruck.taskcooldownreduction"))
                        .description(text("category.roles.opt.starstruck.taskcooldownreduction.desc"))
                        .defaultValue(WatheExtendedServerConfig.STAREXPRESS_TASK_COOLDOWN_REDUCTION.fallback())
                        .controller(Controllers.numberField(Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE))
                        .availability(ctx -> Boolean.TRUE.equals(ctx.get(
                                WatheExtendedServerConfig.STAREXPRESS_TASK_REDUCES_COOLDOWN.key()))));

                /// AFFECTS MOVEMENT SPEED
                builder.option(WatheExtendedServerConfig.STAREXPRESS_ABILITY_AFFECTS_MOVEMENT_SPEED.key(), option -> option
                        .name(text("category.roles.opt.starstruck.affectsmovementspeed"))
                        .description(text("category.roles.opt.starstruck.affectsmovementspeed.desc"))
                        .defaultValue(WatheExtendedServerConfig.STAREXPRESS_ABILITY_AFFECTS_MOVEMENT_SPEED.fallback())
                        .controller(Controllers.bool(true))
                        .formatter(ScreenUtils::onOff));

                /// WALK SPEED
                builder.option(WatheExtendedServerConfig.STAREXPRESS_ABILITY_WALK_SPEED.key(), option -> option
                        .name(text("category.roles.opt.starstruck.walkspeed"))
                        .description(text("category.roles.opt.starstruck.walkspeed.desc"))
                        .defaultValue(WatheExtendedServerConfig.STAREXPRESS_ABILITY_WALK_SPEED.fallback())
                        .controller(Controllers.numberField(Float.class, -Float.MAX_VALUE, Float.MAX_VALUE))
                        .formatter(value -> Text.literal(ScreenUtils.format(value)))
                        .validator(value -> range(value, -Float.MAX_VALUE, Float.MAX_VALUE))
                        .availability(ctx -> Boolean.TRUE.equals(ctx.get(
                                WatheExtendedServerConfig.STAREXPRESS_ABILITY_AFFECTS_MOVEMENT_SPEED.key()))));

                /// SPRINT SPEED
                builder.option(WatheExtendedServerConfig.STAREXPRESS_ABILITY_SPRINT_SPEED.key(), option -> option
                        .name(text("category.roles.opt.starstruck.sprintspeed"))
                        .description(text("category.roles.opt.starstruck.sprintspeed.desc"))
                        .defaultValue(WatheExtendedServerConfig.STAREXPRESS_ABILITY_SPRINT_SPEED.fallback())
                        .controller(Controllers.numberField(Float.class, -Float.MAX_VALUE, Float.MAX_VALUE))
                        .formatter(value -> Text.literal(ScreenUtils.format(value)))
                        .validator(value -> range(value, -Float.MAX_VALUE, Float.MAX_VALUE))
                        .availability(ctx -> Boolean.TRUE.equals(ctx.get(
                                WatheExtendedServerConfig.STAREXPRESS_ABILITY_AFFECTS_MOVEMENT_SPEED.key()))));
            }
        }

        for (AbilityCue cue : AbilityCue.values()) {
            if (!cue.role.toString().equals(id)) continue;
            var setting = WatheExtendedServerConfig.audibleAbilityCue(cue.role);
            builder.option(setting.key(), option -> option
                    .name(text("category.roles.opt.audibleabilitysound"))
                    .description(text("category.roles.opt.audibleabilitysound.desc"))
                    .defaultValue(setting.fallback())
                    .controller(Controllers.bool(true))
                    .formatter(ScreenUtils::onOff));
            break;
        }
    }
}
