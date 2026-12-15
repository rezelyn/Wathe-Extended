package cat.rezelyn.watheextended.client.screen.config;

import cat.rezelyn.watheextended.client.screen.ScreenUtils;

import cat.rezelyn.orelib.api.config.ConfigBuilder.CategoryBuilder;
import cat.rezelyn.orelib.api.controller.Controllers;
import cat.rezelyn.watheextended.WatheExtendedServerConfig;
import cat.rezelyn.watheextended.client.render.icon.IconRenderer;
import cat.rezelyn.watheextended.network.ServerNetworking.isLoaded;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.text.Text;

import static cat.rezelyn.watheextended.client.screen.ScreenUtils.range;
import static cat.rezelyn.watheextended.client.screen.ScreenUtils.text;

public class ItemsCategory {

    private ItemsCategory() {
    }

    public static void build(CategoryBuilder builder) {
        builder.name(text("category.items")).description(text("category.items.tooltip"));

        // Roleplay Items
        if (FabricLoader.getInstance().isModLoaded("watheextraitems")) {
            builder.group("items.roleplayItems", roleplayItems -> {
                roleplayItems
                        .name(text("category.items.group.roleplay_items"))
                        .description(text("category.items.group.roleplay_items.tooltip"));
                WatheExtendedServerConfig.ROLEPLAY_ITEM_DEFAULTS.forEach((id, def) -> {
                    var setting = WatheExtendedServerConfig.roleplayItem(id);
                    roleplayItems.option(setting.key(), option -> option
                            .name(IconRenderer.Item("watheextraitems:" + id, Text.translatable("item.watheextraitems." + id)))
                            .description(Text.translatable(def
                                    ? "gui.watheextended.config.category.items.group.roleplay_items.opt.item.desc.on"
                                    : "gui.watheextended.config.category.items.group.roleplay_items.opt.item.desc.off"))
                            .defaultValue(def)
                            .controller(Controllers.bool(true))
                            .formatter(ScreenUtils::onOff));
                });
                roleplayItems.collapsed(true);
            });
        }

        // Knife
        builder.group("items.knife", group -> group
                .name(itemGroup("knife", "wathe:knife"))
                .description(Text.empty())
                /// PRICE
                .option(WatheExtendedServerConfig.KNIFE_PRICE.key(), option -> option
                        .name(text("text.price"))
                        .description(text("category.items.group.knife.price"))
                        .defaultValue(WatheExtendedServerConfig.KNIFE_PRICE.fileDefault())
                        .controller(Controllers.numberField(Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)))
                /// COOLDOWN
                .option(WatheExtendedServerConfig.KNIFE_COOLDOWN.key(), option -> option
                        .name(text("text.cooldown"))
                        .description(text("category.items.group.knife.cooldown"))
                        .defaultValue(WatheExtendedServerConfig.KNIFE_COOLDOWN.fileDefault())
                        .controller(Controllers.numberField(Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)))
                .collapsed(true));

        // Revolver
        builder.group("items.revolver", group -> group
                .name(itemGroup("revolver", "wathe:revolver"))
                .description(Text.empty())
                /// PRICE
                .option(WatheExtendedServerConfig.REVOLVER_PRICE.key(), option -> option
                        .name(text("text.price"))
                        .description(text("category.items.group.revolver.price"))
                        .defaultValue(WatheExtendedServerConfig.REVOLVER_PRICE.fileDefault())
                        .controller(Controllers.numberField(Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)))
                /// COOLDOWN
                .option(WatheExtendedServerConfig.REVOLVER_COOLDOWN.key(), option -> option
                        .name(text("text.cooldown"))
                        .description(text("category.items.group.revolver.cooldown"))
                        .defaultValue(WatheExtendedServerConfig.REVOLVER_COOLDOWN.fileDefault())
                        .controller(Controllers.numberField(Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)))
                /// BACKFIRE CHANCE
                .alias("items.command.backfire", WatheExtendedServerConfig.COMMAND_BACKFIRE.key(),
                        text("category.game.group.wathe_options.opt.backfire"),
                        text("category.game.group.wathe_options.opt.backfire.desc"))
                .collapsed(true));

        // Grenade
        builder.group("items.grenade", group -> group
                .name(itemGroup("grenade", "wathe:grenade"))
                .description(Text.empty())
                /// PRICE
                .option(WatheExtendedServerConfig.GRENADE_PRICE.key(), option -> option
                        .name(text("text.price"))
                        .description(text("category.items.group.grenade.price"))
                        .defaultValue(WatheExtendedServerConfig.GRENADE_PRICE.fileDefault())
                        .controller(Controllers.numberField(Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)))
                /// COOLDOWN
                .option(WatheExtendedServerConfig.GRENADE_COOLDOWN.key(), option -> option
                        .name(text("text.cooldown"))
                        .description(text("category.items.group.grenade.cooldown"))
                        .defaultValue(WatheExtendedServerConfig.GRENADE_COOLDOWN.fileDefault())
                        .controller(Controllers.numberField(Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)))
                .collapsed(true));

        // Psycho Mode
        builder.group("items.psychomode", group -> group
                .name(itemGroup("psychomode", "wathe:psycho_mode"))
                .description(Text.empty())
                /// PRICE
                .option(WatheExtendedServerConfig.PSYCHO_MODE_PRICE.key(), option -> option
                        .name(text("text.price"))
                        .description(text("category.items.group.psychomode.price"))
                        .defaultValue(WatheExtendedServerConfig.PSYCHO_MODE_PRICE.fileDefault())
                        .controller(Controllers.numberField(Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)))
                /// COOLDOWN
                .option(WatheExtendedServerConfig.PSYCHO_MODE_COOLDOWN.key(), option -> option
                        .name(text("text.cooldown"))
                        .description(text("category.items.group.psychomode.cooldown"))
                        .defaultValue(WatheExtendedServerConfig.PSYCHO_MODE_COOLDOWN.fileDefault())
                        .controller(Controllers.numberField(Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)))
                .collapsed(true));

        // Poison Vial
        builder.group("items.poison_vial", group -> group
                .name(itemGroup("poison_vial", "wathe:poison_vial"))
                .description(Text.empty())
                /// PRICE
                .option(WatheExtendedServerConfig.POISON_VIAL_PRICE.key(), option -> option
                        .name(text("text.price"))
                        .description(text("category.items.group.poison_vial.price"))
                        .defaultValue(WatheExtendedServerConfig.POISON_VIAL_PRICE.fileDefault())
                        .controller(Controllers.numberField(Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)))
                .collapsed(true));

        // Scorpion
        builder.group("items.scorpion", group -> group
                .name(itemGroup("scorpion", "wathe:scorpion"))
                .description(Text.empty())
                /// PRICE
                .option(WatheExtendedServerConfig.SCORPION_PRICE.key(), option -> option
                        .name(text("text.price"))
                        .description(text("category.items.group.scorpion.price"))
                        .defaultValue(WatheExtendedServerConfig.SCORPION_PRICE.fileDefault())
                        .controller(Controllers.numberField(Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)))
                .collapsed(true));

        // Firecracker
        builder.group("items.firecracker", group -> group
                .name(itemGroup("firecracker", "wathe:firecracker"))
                .description(Text.empty())
                /// PRICE
                .option(WatheExtendedServerConfig.FIRECRACKER_PRICE.key(), option -> option
                        .name(text("text.price"))
                        .description(text("category.items.group.firecracker.price"))
                        .defaultValue(WatheExtendedServerConfig.FIRECRACKER_PRICE.fileDefault())
                        .controller(Controllers.numberField(Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)))
                .collapsed(true));

        // Note
        builder.group("items.note", group -> group
                .name(itemGroup("note", "wathe:note"))
                .description(Text.empty())
                /// PRICE
                .option(WatheExtendedServerConfig.NOTE_PRICE.key(), option -> option
                        .name(text("text.price"))
                        .description(text("category.items.group.note.price"))
                        .defaultValue(WatheExtendedServerConfig.NOTE_PRICE.fileDefault())
                        .controller(Controllers.numberField(Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)))
                .collapsed(true));

        // Lockpick
        builder.group("items.lockpick", group -> group
                .name(itemGroup("lockpick", "wathe:lockpick"))
                .description(Text.empty())
                /// PRICE
                .option(WatheExtendedServerConfig.LOCKPICK_PRICE.key(), option -> option
                        .name(text("text.price"))
                        .description(text("category.items.group.lockpick.price"))
                        .defaultValue(WatheExtendedServerConfig.LOCKPICK_PRICE.fileDefault())
                        .controller(Controllers.numberField(Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)))
                /// COOLDOWN
                .option(WatheExtendedServerConfig.LOCKPICK_COOLDOWN.key(), option -> option
                        .name(text("text.cooldown"))
                        .description(text("category.items.group.lockpick.cooldown"))
                        .defaultValue(WatheExtendedServerConfig.LOCKPICK_COOLDOWN.fileDefault())
                        .controller(Controllers.numberField(Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)))
                .collapsed(true));

        // Crowbar
        builder.group("items.crowbar", group -> group
                .name(itemGroup("crowbar", "wathe:crowbar"))
                .description(Text.empty())
                /// PRICE
                .option(WatheExtendedServerConfig.CROWBAR_PRICE.key(), option -> option
                        .name(text("text.price"))
                        .description(text("category.items.group.crowbar.price"))
                        .defaultValue(WatheExtendedServerConfig.CROWBAR_PRICE.fileDefault())
                        .controller(Controllers.numberField(Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)))
                /// COOLDOWN
                .option(WatheExtendedServerConfig.CROWBAR_COOLDOWN.key(), option -> option
                        .name(text("text.cooldown"))
                        .description(text("category.items.group.crowbar.cooldown"))
                        .defaultValue(WatheExtendedServerConfig.CROWBAR_COOLDOWN.fileDefault())
                        .controller(Controllers.numberField(Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)))
                .collapsed(true));

        // Body Bag
        builder.group("items.bodybag", group -> group
                .name(itemGroup("bodybag", "wathe:body_bag"))
                .description(Text.empty())
                /// PRICE
                .option(WatheExtendedServerConfig.BODY_BAG_PRICE.key(), option -> option
                        .name(text("text.price"))
                        .description(text("category.items.group.bodybag.price"))
                        .defaultValue(WatheExtendedServerConfig.BODY_BAG_PRICE.fileDefault())
                        .controller(Controllers.numberField(Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)))
                /// COOLDOWN
                .option(WatheExtendedServerConfig.BODY_BAG_COOLDOWN.key(), option -> option
                        .name(text("text.cooldown"))
                        .description(text("category.items.group.bodybag.cooldown"))
                        .defaultValue(WatheExtendedServerConfig.BODY_BAG_COOLDOWN.fileDefault())
                        .controller(Controllers.numberField(Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)))
                .collapsed(true));

        // Blackout
        builder.group("items.blackout", group -> group
                .name(itemGroup("blackout", "wathe:blackout"))
                .description(Text.empty())
                /// PRICE
                .option(WatheExtendedServerConfig.BLACKOUT_PRICE.key(), option -> option
                        .name(text("text.price"))
                        .description(text("category.items.group.blackout.price"))
                        .defaultValue(WatheExtendedServerConfig.BLACKOUT_PRICE.fileDefault())
                        .controller(Controllers.numberField(Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)))
                /// COOLDOWN
                .option(WatheExtendedServerConfig.BLACKOUT_COOLDOWN.key(), option -> option
                        .name(text("text.cooldown"))
                        .description(text("category.items.group.blackout.cooldown"))
                        .defaultValue(WatheExtendedServerConfig.BLACKOUT_COOLDOWN.fileDefault())
                        .controller(Controllers.numberField(Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)))
                .collapsed(true));

        // Kin's Wathe Support
        if (isLoaded.KinsWathe) {
            // Sulfuric Acid Barrel
            builder.group("items.sulfuricacidbarrel", group -> group
                    .name(itemGroup("sulfuricacidbarrel", "kinswathe:sulfuric_acid_barrel"))
                    .description(Text.empty())
                    /// COOLDOWN
                    .option(WatheExtendedServerConfig.SULFURIC_ACID_BARREL_COOLDOWN.key(), option -> option
                            .name(text("text.cooldown"))
                            .description(text("category.items.group.sulfuricacidbarrel.cooldown"))
                            .defaultValue(WatheExtendedServerConfig.SULFURIC_ACID_BARREL_COOLDOWN.fileDefault())
                            .controller(Controllers.numberField(Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)))
                    .collapsed(true));

            // Hunting Knife
            builder.group("items.huntingknife", group -> group
                    .name(itemGroup("huntingknife", "kinswathe:hunting_knife"))
                    .description(Text.empty())
                    /// PRICE
                    .option(WatheExtendedServerConfig.HUNTING_KNIFE_PRICE.key(), option -> option
                            .name(text("text.price"))
                            .description(text("category.items.group.huntingknife.price"))
                            .defaultValue(WatheExtendedServerConfig.HUNTING_KNIFE_PRICE.fileDefault())
                            .controller(Controllers.numberField(Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)))
                    /// COOLDOWN
                    .option(WatheExtendedServerConfig.HUNTING_KNIFE_COOLDOWN.key(), option -> option
                            .name(text("text.cooldown"))
                            .description(text("category.items.group.huntingknife.cooldown"))
                            .defaultValue(WatheExtendedServerConfig.HUNTING_KNIFE_COOLDOWN.fileDefault())
                            .controller(Controllers.numberField(Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)))
                    .collapsed(true));

            // Medical Kit
            builder.group("items.medicalkit", group -> group
                    .name(itemGroup("medicalkit", "kinswathe:medical_kit"))
                    .description(Text.empty())
                    /// COOLDOWN
                    .option(WatheExtendedServerConfig.MEDICAL_KIT_COOLDOWN.key(), option -> option
                            .name(text("text.cooldown"))
                            .description(text("category.items.group.medicalkit.cooldown"))
                            .defaultValue(WatheExtendedServerConfig.MEDICAL_KIT_COOLDOWN.fileDefault())
                            .controller(Controllers.numberField(Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)))
                    .collapsed(true));

            // Pan
            builder.group("items.pan", group -> group
                    .name(itemGroup("pan", "kinswathe:pan"))
                    .description(Text.empty())
                    /// PRICE
                    .option(WatheExtendedServerConfig.PAN_PRICE.key(), option -> option
                            .name(text("text.price"))
                            .description(text("category.items.group.pan.price"))
                            .defaultValue(WatheExtendedServerConfig.PAN_PRICE.fileDefault())
                            .controller(Controllers.numberField(Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)))
                    /// COOLDOWN
                    .option(WatheExtendedServerConfig.PAN_COOLDOWN.key(), option -> option
                            .name(text("text.cooldown"))
                            .description(text("category.items.group.pan.cooldown"))
                            .defaultValue(WatheExtendedServerConfig.PAN_COOLDOWN.fileDefault())
                            .controller(Controllers.numberField(Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)))
                    .collapsed(true));

            // Poison Injector
            builder.group("items.poisoninjector", group -> group
                    .name(itemGroup("poisoninjector", "kinswathe:poison_injector"))
                    .description(Text.empty())
                    /// PRICE
                    .option(WatheExtendedServerConfig.POISON_INJECTOR_PRICE.key(), option -> option
                            .name(text("text.price"))
                            .description(text("category.items.group.poisoninjector.price"))
                            .defaultValue(WatheExtendedServerConfig.POISON_INJECTOR_PRICE.fileDefault())
                            .controller(Controllers.numberField(Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)))
                    /// COOLDOWN
                    .option(WatheExtendedServerConfig.POISON_INJECTOR_COOLDOWN.key(), option -> option
                            .name(text("text.cooldown"))
                            .description(text("category.items.group.poisoninjector.cooldown"))
                            .defaultValue(WatheExtendedServerConfig.POISON_INJECTOR_COOLDOWN.fileDefault())
                            .controller(Controllers.numberField(Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)))
                    .collapsed(true));

            // Pill
            builder.group("items.pill", group -> group
                    .name(itemGroup("pill", "kinswathe:pill"))
                    .description(Text.empty())
                    /// PRICE
                    .option(WatheExtendedServerConfig.PILL_PRICE.key(), option -> option
                            .name(text("text.price"))
                            .description(text("category.items.group.pill.price"))
                            .defaultValue(WatheExtendedServerConfig.PILL_PRICE.fileDefault())
                            .controller(Controllers.numberField(Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)))
                    /// COOLDOWN
                    .option(WatheExtendedServerConfig.PILL_COOLDOWN.key(), option -> option
                            .name(text("text.cooldown"))
                            .description(text("category.items.group.pill.cooldown"))
                            .defaultValue(WatheExtendedServerConfig.PILL_COOLDOWN.fileDefault())
                            .controller(Controllers.numberField(Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)))
                    .collapsed(true));

            // Blowgun
            builder.group("items.blowgun", group -> group
                    .name(itemGroup("blowgun", "kinswathe:blowgun"))
                    .description(Text.empty())
                    /// PRICE
                    .option(WatheExtendedServerConfig.BLOWGUN_PRICE.key(), option -> option
                            .name(text("text.price"))
                            .description(text("category.items.group.blowgun.price"))
                            .defaultValue(WatheExtendedServerConfig.BLOWGUN_PRICE.fileDefault())
                            .controller(Controllers.numberField(Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)))
                    /// COOLDOWN
                    .option(WatheExtendedServerConfig.BLOWGUN_COOLDOWN.key(), option -> option
                            .name(text("text.cooldown"))
                            .description(text("category.items.group.blowgun.cooldown"))
                            .defaultValue(WatheExtendedServerConfig.BLOWGUN_COOLDOWN.fileDefault())
                            .controller(Controllers.numberField(Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)))
                    .collapsed(true));

            // Knockout Drug
            builder.group("items.knockoutdrug", group -> group
                    .name(itemGroup("knockoutdrug", "kinswathe:knockout_drug"))
                    .description(Text.empty())
                    /// PRICE
                    .option(WatheExtendedServerConfig.KNOCKOUT_DRUG_PRICE.key(), option -> option
                            .name(text("text.price"))
                            .description(text("category.items.group.knockoutdrug.price"))
                            .defaultValue(WatheExtendedServerConfig.KNOCKOUT_DRUG_PRICE.fileDefault())
                            .controller(Controllers.numberField(Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)))
                    /// COOLDOWN
                    .option(WatheExtendedServerConfig.KNOCKOUT_DRUG_COOLDOWN.key(), option -> option
                            .name(text("text.cooldown"))
                            .description(text("category.items.group.knockoutdrug.cooldown"))
                            .defaultValue(WatheExtendedServerConfig.KNOCKOUT_DRUG_COOLDOWN.fileDefault())
                            .controller(Controllers.numberField(Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)))
                    .collapsed(true));

            // Capture Device
            builder.group("items.capturedevice", group -> group
                    .name(itemGroup("capturedevice", "kinswathe:capture_device"))
                    .description(Text.empty())
                    /// PRICE
                    .option(WatheExtendedServerConfig.CAPTURE_DEVICE_PRICE.key(), option -> option
                            .name(text("text.price"))
                            .description(text("category.items.group.capturedevice.price"))
                            .defaultValue(WatheExtendedServerConfig.CAPTURE_DEVICE_PRICE.fileDefault())
                            .controller(Controllers.numberField(Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)))
                    /// COOLDOWN
                    .option(WatheExtendedServerConfig.CAPTURE_DEVICE_COOLDOWN.key(), option -> option
                            .name(text("text.cooldown"))
                            .description(text("category.items.group.capturedevice.cooldown"))
                            .defaultValue(WatheExtendedServerConfig.CAPTURE_DEVICE_COOLDOWN.fileDefault())
                            .controller(Controllers.numberField(Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)))
                    .collapsed(true));

            // Wrench
            builder.group("items.wrench", group -> group
                    .name(itemGroup("wrench", "kinswathe:wrench"))
                    .description(Text.empty())
                    /// PRICE
                    .option(WatheExtendedServerConfig.WRENCH_PRICE.key(), option -> option
                            .name(text("text.price"))
                            .description(text("category.items.group.wrench.price"))
                            .defaultValue(WatheExtendedServerConfig.WRENCH_PRICE.fileDefault())
                            .controller(Controllers.numberField(Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)))
                    /// COOLDOWN
                    .option(WatheExtendedServerConfig.WRENCH_COOLDOWN.key(), option -> option
                            .name(text("text.cooldown"))
                            .description(text("category.items.group.wrench.cooldown"))
                            .defaultValue(WatheExtendedServerConfig.WRENCH_COOLDOWN.fileDefault())
                            .controller(Controllers.numberField(Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)))
                    .collapsed(true));

            // Power Restoration
            builder.group("items.powerrestoration", group -> group
                    .name(itemGroup("powerrestoration", "kinswathe:icon_power_restoration"))
                    .description(Text.empty())
                    /// PRICE
                    .option(WatheExtendedServerConfig.POWER_RESTORATION_PRICE.key(), option -> option
                            .name(text("text.price"))
                            .description(text("category.items.group.powerrestoration.price"))
                            .defaultValue(WatheExtendedServerConfig.POWER_RESTORATION_PRICE.fileDefault())
                            .controller(Controllers.numberField(Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)))
                    /// COOLDOWN
                    .option(WatheExtendedServerConfig.POWER_RESTORATION_COOLDOWN.key(), option -> option
                            .name(text("text.cooldown"))
                            .description(text("category.items.group.powerrestoration.cooldown"))
                            .defaultValue(WatheExtendedServerConfig.POWER_RESTORATION_COOLDOWN.fileDefault())
                            .controller(Controllers.numberField(Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)))
                    .collapsed(true));

            // Refresh Weapon Cooldown
            builder.group("items.refreshweaponcooldown", group -> group
                    .name(itemGroup("refreshweaponcooldown", "kinswathe:icon_weapon_cooldown_refresh"))
                    .description(Text.empty())
                    /// PRICE
                    .option(WatheExtendedServerConfig.REFRESH_WEAPON_COOLDOWN_PRICE.key(), option -> option
                            .name(text("text.price"))
                            .description(text("category.items.group.refreshweaponcooldown.price"))
                            .defaultValue(WatheExtendedServerConfig.REFRESH_WEAPON_COOLDOWN_PRICE.fileDefault())
                            .controller(Controllers.numberField(Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)))
                    /// COOLDOWN
                    .option(WatheExtendedServerConfig.REFRESH_WEAPON_COOLDOWN_COOLDOWN.key(), option -> option
                            .name(text("text.cooldown"))
                            .description(text("category.items.group.refreshweaponcooldown.cooldown"))
                            .defaultValue(WatheExtendedServerConfig.REFRESH_WEAPON_COOLDOWN_COOLDOWN.fileDefault())
                            .controller(Controllers.numberField(Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)))
                    .collapsed(true));

            // Refresh Ability Cooldown
            builder.group("items.refreshabilitycooldown", group -> group
                    .name(itemGroup("refreshabilitycooldown", "kinswathe:icon_ability_cooldown_refresh"))
                    .description(Text.empty())
                    /// PRICE
                    .option(WatheExtendedServerConfig.REFRESH_ABILITY_COOLDOWN_PRICE.key(), option -> option
                            .name(text("text.price"))
                            .description(text("category.items.group.refreshabilitycooldown.price"))
                            .defaultValue(WatheExtendedServerConfig.REFRESH_ABILITY_COOLDOWN_PRICE.fileDefault())
                            .controller(Controllers.numberField(Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)))
                    /// COOLDOWN
                    .option(WatheExtendedServerConfig.REFRESH_ABILITY_COOLDOWN_COOLDOWN.key(), option -> option
                            .name(text("text.cooldown"))
                            .description(text("category.items.group.refreshabilitycooldown.cooldown"))
                            .defaultValue(WatheExtendedServerConfig.REFRESH_ABILITY_COOLDOWN_COOLDOWN.fileDefault())
                            .controller(Controllers.numberField(Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)))
                    .collapsed(true));

            // Refresh Potion Effect
            builder.group("items.refreshpotioneffect", group -> group
                    .name(itemGroup("refreshpotioneffect", "kinswathe:icon_potion_effect_refresh"))
                    .description(Text.empty())
                    /// PRICE
                    .option(WatheExtendedServerConfig.REFRESH_POTION_EFFECT_PRICE.key(), option -> option
                            .name(text("text.price"))
                            .description(text("category.items.group.refreshpotioneffect.price"))
                            .defaultValue(WatheExtendedServerConfig.REFRESH_POTION_EFFECT_PRICE.fileDefault())
                            .controller(Controllers.numberField(Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)))
                    /// COOLDOWN
                    .option(WatheExtendedServerConfig.REFRESH_POTION_EFFECT_COOLDOWN.key(), option -> option
                            .name(text("text.cooldown"))
                            .description(text("category.items.group.refreshpotioneffect.cooldown"))
                            .defaultValue(WatheExtendedServerConfig.REFRESH_POTION_EFFECT_COOLDOWN.fileDefault())
                            .controller(Controllers.numberField(Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)))
                    .collapsed(true));
        }

        // Noelle's Roles
        if (isLoaded.NoellesRoles) {
            // Defense Vial
            builder.group("items.defense_vial", group -> group
                    .name(itemGroup("defense_vial", "noellesroles:defense_vial"))
                    .description(Text.empty())
                    /// PRICE
                    .option(WatheExtendedServerConfig.NOELLESROLES_DEFENSE_VIAL_PRICE.key(), option -> option
                            .name(text("text.price"))
                            .description(text("category.items.group.defense_vial.price"))
                            .defaultValue(WatheExtendedServerConfig.NOELLESROLES_DEFENSE_VIAL_PRICE.fileDefault())
                            .controller(Controllers.numberField(Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)))
                    .collapsed(true));

            // Delusion Vial
            builder.group("items.delusion_vial", group -> group
                    .name(itemGroup("delusion_vial", "noellesroles:delusion_vial"))
                    .description(Text.empty())
                    /// PRICE
                    .option(WatheExtendedServerConfig.NOELLESROLES_DELUSION_VIAL_PRICE.key(), option -> option
                            .name(text("text.price"))
                            .description(text("category.items.group.delusion_vial.price"))
                            .defaultValue(WatheExtendedServerConfig.NOELLESROLES_DELUSION_VIAL_PRICE.fileDefault())
                            .controller(Controllers.numberField(Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)))
                    .collapsed(true));

            // Role Mine
            builder.group("items.role_mine", group -> group
                    .name(itemGroup("role_mine", "noellesroles:role_mine"))
                    .description(Text.empty())
                    /// PRICE
                    .option(WatheExtendedServerConfig.NOELLESROLES_ROLE_MINE_PRICE.key(), option -> option
                            .name(text("text.price"))
                            .description(text("category.items.group.role_mine.price"))
                            .defaultValue(WatheExtendedServerConfig.NOELLESROLES_ROLE_MINE_PRICE.fileDefault())
                            .controller(Controllers.numberField(Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)))
                    .collapsed(true));
        }

        // Starry Express
        if (isLoaded.StarExpress) {
            // Tape
            builder.group("items.tape", group -> group
                    .name(itemGroup("tape", "starexpress:tape"))
                    .description(Text.empty())
                    /// PRICE
                    .option(WatheExtendedServerConfig.STAREXPRESS_TAPE_PRICE.key(), option -> option
                            .name(text("text.price"))
                            .description(text("category.items.group.tape.price"))
                            .defaultValue(WatheExtendedServerConfig.STAREXPRESS_TAPE_PRICE.fileDefault())
                            .controller(Controllers.numberField(Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)))
                    /// COOLDOWN
                    .option(WatheExtendedServerConfig.STAREXPRESS_TAPE_COOLDOWN.key(), option -> option
                            .name(text("text.cooldown"))
                            .description(text("category.items.group.tape.cooldown"))
                            .defaultValue(WatheExtendedServerConfig.STAREXPRESS_TAPE_COOLDOWN.fileDefault())
                            .controller(Controllers.numberField(Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)))
                    /// SUFFOCATION TIME
                    .option(WatheExtendedServerConfig.STAREXPRESS_SUFFOCATION_TIME.key(), option -> option
                            .name(text("category.items.group.tape.suffocationtime"))
                            .description(text("category.items.group.tape.suffocationtime.desc"))
                            .defaultValue(WatheExtendedServerConfig.STAREXPRESS_SUFFOCATION_TIME.fallback())
                            .controller(Controllers.numberField(Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)))
                    /// TEAR CHECK COUNT
                    .option(WatheExtendedServerConfig.STAREXPRESS_TAPE_TEAR_CHECK_COUNT.key(), option -> option
                            .name(text("category.items.group.tape.tapetearcheckcount"))
                            .description(text("category.items.group.tape.tapetearcheckcount.desc"))
                            .defaultValue(WatheExtendedServerConfig.STAREXPRESS_TAPE_TEAR_CHECK_COUNT.fallback())
                            .controller(Controllers.numberField(Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)))
                    /// TEAR MOOD CHANGE
                    .option(WatheExtendedServerConfig.STAREXPRESS_TAPE_TEAR_MOOD_CHANGE.key(), option -> option
                            .name(text("category.items.group.tape.tapetearmoodchange"))
                            .description(text("category.items.group.tape.tapetearmoodchange.desc"))
                            .defaultValue(WatheExtendedServerConfig.STAREXPRESS_TAPE_TEAR_MOOD_CHANGE.fallback())
                            .controller(Controllers.numberSlider(Float.class, 0.0f, 1.0f, 0.1f, true))
                            .formatter(ScreenUtils::percent)
                            .validator(value -> range(value, 0.0f, 1.0f)))
                    /// KILL IF CHERCHEK AT ZERO
                    .option(WatheExtendedServerConfig.STAREXPRESS_KILL_IF_CHECKED_AT_ZERO.key(), option -> option
                            .name(text("category.items.group.tape.killifcheckedatzero"))
                            .description(text("category.items.group.tape.killifcheckedatzero.desc"))
                            .defaultValue(WatheExtendedServerConfig.STAREXPRESS_KILL_IF_CHECKED_AT_ZERO.fallback())
                            .controller(Controllers.bool(true))
                            .formatter(ScreenUtils::onOff))
                    /// SILENCED TIP DELAY
                    .option(WatheExtendedServerConfig.STAREXPRESS_DISPLAY_SILENCED_TIP_DELAY.key(), option -> option
                            .name(text("category.items.group.tape.displaysilencedtipdelay"))
                            .description(text("category.items.group.tape.displaysilencedtipdelay.desc"))
                            .defaultValue(WatheExtendedServerConfig.STAREXPRESS_DISPLAY_SILENCED_TIP_DELAY.fallback())
                            .controller(Controllers.numberField(Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)))
                    .collapsed(true));
        }

        // Stupid Express
        if (isLoaded.StupidExpress) {
            // Jerry Can
            builder.group("items.jerry_can", group -> group
                    .name(itemGroup("jerry_can", "stupid_express:jerry_can"))
                    .description(Text.empty())
                    /// COOLDOWN
                    .option(WatheExtendedServerConfig.STUPIDEXPRESS_JERRY_CAN_COOLDOWN.key(), option -> option
                            .name(text("text.cooldown"))
                            .description(text("category.items.group.jerry_can.cooldown"))
                            .defaultValue(WatheExtendedServerConfig.STUPIDEXPRESS_JERRY_CAN_COOLDOWN.fileDefault())
                            .controller(Controllers.numberField(Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)))
                    .collapsed(true));

            // Lighter
            builder.group("items.lighter", group -> group
                    .name(itemGroup("lighter", "stupid_express:lighter"))
                    .description(Text.empty())
                    /// COOLDOWN
                    .option(WatheExtendedServerConfig.STUPIDEXPRESS_LIGHTER_COOLDOWN.key(), option -> option
                            .name(text("text.cooldown"))
                            .description(text("category.items.group.lighter.cooldown"))
                            .defaultValue(WatheExtendedServerConfig.STUPIDEXPRESS_LIGHTER_COOLDOWN.fileDefault())
                            .controller(Controllers.numberField(Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)))
                    .collapsed(true));
        }
    }

    private static Text itemGroup(String key, String itemId) {
        return IconRenderer.Item(itemId, text("category.items.group." + key));
    }
}
