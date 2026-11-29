package cat.rezelyn.watheextended.client.screen.config;

import static cat.rezelyn.watheextended.client.screen.config.ConfigText.*;

import cat.rezelyn.orelib.api.config.ConfigBuilder.CategoryBuilder;
import cat.rezelyn.orelib.api.controller.Controllers;
import cat.rezelyn.orelib.api.setting.SettingKey;
import cat.rezelyn.watheextended.WatheExtendedServerConfig;
import cat.rezelyn.watheextended.client.screen.ScreenUtils;
import cat.rezelyn.watheextended.network.ConfigSettings;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;

public class ItemsCategory {

  private ItemsCategory() {}

  public static void build(CategoryBuilder builder) {
    builder.name(text("category.items")).description(text("category.items.tooltip"));

    // Roleplay Items
    if (FabricLoader.getInstance().isModLoaded("watheextraitems")) {
      builder.group(
          "items.roleplayItems",
          roleplayItems -> {
            roleplayItems
                .name(withIcon("gui.watheextended.config.category.items.group.roleplay_items"))
                .description(text("category.items.group.roleplay_items.tooltip"));
            WatheExtendedServerConfig.ROLEPLAY_ITEM_DEFAULTS.forEach((id, def) -> {
              var setting = ConfigSettings.roleplayItem(id, def);
              roleplayItems.option(
                  setting.key(),
                  option ->
                      option
                          .name(Text.translatable("item.watheextraitems." + id))
                          .description(
                              Text.translatable(
                                  def
                                      ? "gui.watheextended.config.category.items.group.roleplay_items.opt.item.desc.on"
                                      : "gui.watheextended.config.category.items.group.roleplay_items.opt.item.desc.off"))
                          .defaultValue(def)
                          .controller(Controllers.bool(true))
                          .formatter(ConfigText::onOff));
            });
            roleplayItems.collapsed(true);
          });
    }

    // Knife
    builder.group(
        "items.knife",
        group ->
            group
                .name(withIcon("gui.watheextended.config.category.items.group.knife"))
                .description(Text.empty())
                .option(
                    ConfigSettings.KNIFE_PRICE.key(),
                    option ->
                        option
                            .name(text("text.price"))
                            .description(text("category.items.group.knife.price"))
                            .defaultValue(ConfigSettings.KNIFE_PRICE.fallback())
                            .controller(
                                Controllers.numberField(
                                    Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)))
                .option(
                    ConfigSettings.KNIFE_COOLDOWN.key(),
                    option ->
                        option
                            .name(text("text.cooldown"))
                            .description(text("category.items.group.knife.cooldown"))
                            .defaultValue(ConfigSettings.KNIFE_COOLDOWN.fallback())
                            .controller(
                                Controllers.numberField(
                                    Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)))
                .collapsed(true));

    // Revolver
    builder.group(
        "items.revolver",
        group ->
            group
                .name(withIcon("gui.watheextended.config.category.items.group.revolver"))
                .description(Text.empty())
                .option(
                    ConfigSettings.REVOLVER_PRICE.key(),
                    option ->
                        option
                            .name(text("text.price"))
                            .description(text("category.items.group.revolver.price"))
                            .defaultValue(ConfigSettings.REVOLVER_PRICE.fallback())
                            .controller(
                                Controllers.numberField(
                                    Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)))
                .option(
                    ConfigSettings.REVOLVER_COOLDOWN.key(),
                    option ->
                        option
                            .name(text("text.cooldown"))
                            .description(text("category.items.group.revolver.cooldown"))
                            .defaultValue(ConfigSettings.REVOLVER_COOLDOWN.fallback())
                            .controller(
                                Controllers.numberField(
                                    Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)))
                .alias(
                    "items.command.backfire",
                    SettingKey.of("command.backfire", Integer.class),
                    text("category.game.group.wathe_options.opt.backfire"),
                    text("category.game.group.wathe_options.opt.backfire.desc"))
                .collapsed(true));

    // Grenade
    builder.group(
        "items.grenade",
        group ->
            group
                .name(withIcon("gui.watheextended.config.category.items.group.grenade"))
                .description(Text.empty())
                .option(
                    ConfigSettings.GRENADE_PRICE.key(),
                    option ->
                        option
                            .name(text("text.price"))
                            .description(text("category.items.group.grenade.price"))
                            .defaultValue(ConfigSettings.GRENADE_PRICE.fallback())
                            .controller(
                                Controllers.numberField(
                                    Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)))
                .option(
                    ConfigSettings.GRENADE_COOLDOWN.key(),
                    option ->
                        option
                            .name(text("text.cooldown"))
                            .description(text("category.items.group.grenade.cooldown"))
                            .defaultValue(ConfigSettings.GRENADE_COOLDOWN.fallback())
                            .controller(
                                Controllers.numberField(
                                    Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)))
                .collapsed(true));

    // Psycho Mode
    builder.group(
        "items.psychomode",
        group ->
            group
                .name(withIcon("gui.watheextended.config.category.items.group.psychomode"))
                .description(Text.empty())
                .option(
                    ConfigSettings.PSYCHO_MODE_PRICE.key(),
                    option ->
                        option
                            .name(text("text.price"))
                            .description(text("category.items.group.psychomode.price"))
                            .defaultValue(ConfigSettings.PSYCHO_MODE_PRICE.fallback())
                            .controller(
                                Controllers.numberField(
                                    Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)))
                .option(
                    ConfigSettings.PSYCHO_MODE_COOLDOWN.key(),
                    option ->
                        option
                            .name(text("text.cooldown"))
                            .description(text("category.items.group.psychomode.cooldown"))
                            .defaultValue(ConfigSettings.PSYCHO_MODE_COOLDOWN.fallback())
                            .controller(
                                Controllers.numberField(
                                    Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)))
                .collapsed(true));

    // Poison Vial
    builder.group(
        "items.poison_vial",
        group ->
            group
                .name(withIcon("gui.watheextended.config.category.items.group.poison_vial"))
                .description(Text.empty())
                .option(
                    ConfigSettings.POISON_VIAL_PRICE.key(),
                    option ->
                        option
                            .name(text("text.price"))
                            .description(text("category.items.group.poison_vial.price"))
                            .defaultValue(ConfigSettings.POISON_VIAL_PRICE.fallback())
                            .controller(
                                Controllers.numberField(
                                    Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)))
                .collapsed(true));

    // Scorpion
    builder.group(
        "items.scorpion",
        group ->
            group
                .name(withIcon("gui.watheextended.config.category.items.group.scorpion"))
                .description(Text.empty())
                .option(
                    ConfigSettings.SCORPION_PRICE.key(),
                    option ->
                        option
                            .name(text("text.price"))
                            .description(text("category.items.group.scorpion.price"))
                            .defaultValue(ConfigSettings.SCORPION_PRICE.fallback())
                            .controller(
                                Controllers.numberField(
                                    Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)))
                .collapsed(true));

    // Firecracker
    builder.group(
        "items.firecracker",
        group ->
            group
                .name(withIcon("gui.watheextended.config.category.items.group.firecracker"))
                .description(Text.empty())
                .option(
                    ConfigSettings.FIRECRACKER_PRICE.key(),
                    option ->
                        option
                            .name(text("text.price"))
                            .description(text("category.items.group.firecracker.price"))
                            .defaultValue(ConfigSettings.FIRECRACKER_PRICE.fallback())
                            .controller(
                                Controllers.numberField(
                                    Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)))
                .collapsed(true));

    // Note
    builder.group(
        "items.note",
        group ->
            group
                .name(withIcon("gui.watheextended.config.category.items.group.note"))
                .description(Text.empty())
                .option(
                    ConfigSettings.NOTE_PRICE.key(),
                    option ->
                        option
                            .name(text("text.price"))
                            .description(text("category.items.group.note.price"))
                            .defaultValue(ConfigSettings.NOTE_PRICE.fallback())
                            .controller(
                                Controllers.numberField(
                                    Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)))
                .collapsed(true));

    // Lockpick
    builder.group(
        "items.lockpick",
        group ->
            group
                .name(withIcon("gui.watheextended.config.category.items.group.lockpick"))
                .description(Text.empty())
                .option(
                    ConfigSettings.LOCKPICK_PRICE.key(),
                    option ->
                        option
                            .name(text("text.price"))
                            .description(text("category.items.group.lockpick.price"))
                            .defaultValue(ConfigSettings.LOCKPICK_PRICE.fallback())
                            .controller(
                                Controllers.numberField(
                                    Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)))
                .option(
                    ConfigSettings.LOCKPICK_COOLDOWN.key(),
                    option ->
                        option
                            .name(text("text.cooldown"))
                            .description(text("category.items.group.lockpick.cooldown"))
                            .defaultValue(ConfigSettings.LOCKPICK_COOLDOWN.fallback())
                            .controller(
                                Controllers.numberField(
                                    Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)))
                .collapsed(true));

    // Crowbar
    builder.group(
        "items.crowbar",
        group ->
            group
                .name(withIcon("gui.watheextended.config.category.items.group.crowbar"))
                .description(Text.empty())
                .option(
                    ConfigSettings.CROWBAR_PRICE.key(),
                    option ->
                        option
                            .name(text("text.price"))
                            .description(text("category.items.group.crowbar.price"))
                            .defaultValue(ConfigSettings.CROWBAR_PRICE.fallback())
                            .controller(
                                Controllers.numberField(
                                    Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)))
                .option(
                    ConfigSettings.CROWBAR_COOLDOWN.key(),
                    option ->
                        option
                            .name(text("text.cooldown"))
                            .description(text("category.items.group.crowbar.cooldown"))
                            .defaultValue(ConfigSettings.CROWBAR_COOLDOWN.fallback())
                            .controller(
                                Controllers.numberField(
                                    Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)))
                .collapsed(true));

    // Body Bag
    builder.group(
        "items.bodybag",
        group ->
            group
                .name(withIcon("gui.watheextended.config.category.items.group.bodybag"))
                .description(Text.empty())
                .option(
                    ConfigSettings.BODY_BAG_PRICE.key(),
                    option ->
                        option
                            .name(text("text.price"))
                            .description(text("category.items.group.bodybag.price"))
                            .defaultValue(ConfigSettings.BODY_BAG_PRICE.fallback())
                            .controller(
                                Controllers.numberField(
                                    Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)))
                .option(
                    ConfigSettings.BODY_BAG_COOLDOWN.key(),
                    option ->
                        option
                            .name(text("text.cooldown"))
                            .description(text("category.items.group.bodybag.cooldown"))
                            .defaultValue(ConfigSettings.BODY_BAG_COOLDOWN.fallback())
                            .controller(
                                Controllers.numberField(
                                    Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)))
                .collapsed(true));

    // Blackout
    builder.group(
        "items.blackout",
        group ->
            group
                .name(withIcon("gui.watheextended.config.category.items.group.blackout"))
                .description(Text.empty())
                .option(
                    ConfigSettings.BLACKOUT_PRICE.key(),
                    option ->
                        option
                            .name(text("text.price"))
                            .description(text("category.items.group.blackout.price"))
                            .defaultValue(ConfigSettings.BLACKOUT_PRICE.fallback())
                            .controller(
                                Controllers.numberField(
                                    Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)))
                .option(
                    ConfigSettings.BLACKOUT_COOLDOWN.key(),
                    option ->
                        option
                            .name(text("text.cooldown"))
                            .description(text("category.items.group.blackout.cooldown"))
                            .defaultValue(ConfigSettings.BLACKOUT_COOLDOWN.fallback())
                            .controller(
                                Controllers.numberField(
                                    Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)))
                .collapsed(true));

    if (cat.rezelyn.watheextended.api.config.kinswathe.ConfigHelper.isLoaded()) {
      // Sulfuric Acid Barrel
      builder.group(
          "items.sulfuricacidbarrel",
          group ->
              group
                  .name(
                      withIcon("gui.watheextended.config.category.items.group.sulfuricacidbarrel"))
                  .description(Text.empty())
                  .option(
                      ConfigSettings.SULFURIC_ACID_BARREL_COOLDOWN.key(),
                      option ->
                          option
                              .name(text("text.cooldown"))
                              .description(text("category.items.group.sulfuricacidbarrel.cooldown"))
                              .defaultValue(ConfigSettings.SULFURIC_ACID_BARREL_COOLDOWN.fallback())
                              .controller(
                                  Controllers.numberField(
                                      Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)))
                  .collapsed(true));

      // Hunting Knife
      builder.group(
          "items.huntingknife",
          group ->
              group
                  .name(withIcon("gui.watheextended.config.category.items.group.huntingknife"))
                  .description(Text.empty())
                  .option(
                      ConfigSettings.HUNTING_KNIFE_PRICE.key(),
                      option ->
                          option
                              .name(text("text.price"))
                              .description(text("category.items.group.huntingknife.price"))
                              .defaultValue(ConfigSettings.HUNTING_KNIFE_PRICE.fallback())
                              .controller(
                                  Controllers.numberField(
                                      Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)))
                  .option(
                      ConfigSettings.HUNTING_KNIFE_COOLDOWN.key(),
                      option ->
                          option
                              .name(text("text.cooldown"))
                              .description(text("category.items.group.huntingknife.cooldown"))
                              .defaultValue(ConfigSettings.HUNTING_KNIFE_COOLDOWN.fallback())
                              .controller(
                                  Controllers.numberField(
                                      Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)))
                  .collapsed(true));

      // Medical Kit
      builder.group(
          "items.medicalkit",
          group ->
              group
                  .name(withIcon("gui.watheextended.config.category.items.group.medicalkit"))
                  .description(Text.empty())
                  .option(
                      ConfigSettings.MEDICAL_KIT_COOLDOWN.key(),
                      option ->
                          option
                              .name(text("text.cooldown"))
                              .description(text("category.items.group.medicalkit.cooldown"))
                              .defaultValue(ConfigSettings.MEDICAL_KIT_COOLDOWN.fallback())
                              .controller(
                                  Controllers.numberField(
                                      Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)))
                  .collapsed(true));

      // Pan
      builder.group(
          "items.pan",
          group ->
              group
                  .name(withIcon("gui.watheextended.config.category.items.group.pan"))
                  .description(Text.empty())
                  .option(
                      ConfigSettings.PAN_PRICE.key(),
                      option ->
                          option
                              .name(text("text.price"))
                              .description(text("category.items.group.pan.price"))
                              .defaultValue(ConfigSettings.PAN_PRICE.fallback())
                              .controller(
                                  Controllers.numberField(
                                      Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)))
                  .option(
                      ConfigSettings.PAN_COOLDOWN.key(),
                      option ->
                          option
                              .name(text("text.cooldown"))
                              .description(text("category.items.group.pan.cooldown"))
                              .defaultValue(ConfigSettings.PAN_COOLDOWN.fallback())
                              .controller(
                                  Controllers.numberField(
                                      Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)))
                  .collapsed(true));

      // Poison Injector
      builder.group(
          "items.poisoninjector",
          group ->
              group
                  .name(withIcon("gui.watheextended.config.category.items.group.poisoninjector"))
                  .description(Text.empty())
                  .option(
                      ConfigSettings.POISON_INJECTOR_PRICE.key(),
                      option ->
                          option
                              .name(text("text.price"))
                              .description(text("category.items.group.poisoninjector.price"))
                              .defaultValue(ConfigSettings.POISON_INJECTOR_PRICE.fallback())
                              .controller(
                                  Controllers.numberField(
                                      Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)))
                  .option(
                      ConfigSettings.POISON_INJECTOR_COOLDOWN.key(),
                      option ->
                          option
                              .name(text("text.cooldown"))
                              .description(text("category.items.group.poisoninjector.cooldown"))
                              .defaultValue(ConfigSettings.POISON_INJECTOR_COOLDOWN.fallback())
                              .controller(
                                  Controllers.numberField(
                                      Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)))
                  .collapsed(true));

      // Pill
      builder.group(
          "items.pill",
          group ->
              group
                  .name(withIcon("gui.watheextended.config.category.items.group.pill"))
                  .description(Text.empty())
                  .option(
                      ConfigSettings.PILL_PRICE.key(),
                      option ->
                          option
                              .name(text("text.price"))
                              .description(text("category.items.group.pill.price"))
                              .defaultValue(ConfigSettings.PILL_PRICE.fallback())
                              .controller(
                                  Controllers.numberField(
                                      Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)))
                  .option(
                      ConfigSettings.PILL_COOLDOWN.key(),
                      option ->
                          option
                              .name(text("text.cooldown"))
                              .description(text("category.items.group.pill.cooldown"))
                              .defaultValue(ConfigSettings.PILL_COOLDOWN.fallback())
                              .controller(
                                  Controllers.numberField(
                                      Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)))
                  .collapsed(true));

      // Blowgun
      builder.group(
          "items.blowgun",
          group ->
              group
                  .name(withIcon("gui.watheextended.config.category.items.group.blowgun"))
                  .description(Text.empty())
                  .option(
                      ConfigSettings.BLOWGUN_PRICE.key(),
                      option ->
                          option
                              .name(text("text.price"))
                              .description(text("category.items.group.blowgun.price"))
                              .defaultValue(ConfigSettings.BLOWGUN_PRICE.fallback())
                              .controller(
                                  Controllers.numberField(
                                      Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)))
                  .option(
                      ConfigSettings.BLOWGUN_COOLDOWN.key(),
                      option ->
                          option
                              .name(text("text.cooldown"))
                              .description(text("category.items.group.blowgun.cooldown"))
                              .defaultValue(ConfigSettings.BLOWGUN_COOLDOWN.fallback())
                              .controller(
                                  Controllers.numberField(
                                      Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)))
                  .collapsed(true));

      // Knockout Drug
      builder.group(
          "items.knockoutdrug",
          group ->
              group
                  .name(withIcon("gui.watheextended.config.category.items.group.knockoutdrug"))
                  .description(Text.empty())
                  .option(
                      ConfigSettings.KNOCKOUT_DRUG_PRICE.key(),
                      option ->
                          option
                              .name(text("text.price"))
                              .description(text("category.items.group.knockoutdrug.price"))
                              .defaultValue(ConfigSettings.KNOCKOUT_DRUG_PRICE.fallback())
                              .controller(
                                  Controllers.numberField(
                                      Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)))
                  .option(
                      ConfigSettings.KNOCKOUT_DRUG_COOLDOWN.key(),
                      option ->
                          option
                              .name(text("text.cooldown"))
                              .description(text("category.items.group.knockoutdrug.cooldown"))
                              .defaultValue(ConfigSettings.KNOCKOUT_DRUG_COOLDOWN.fallback())
                              .controller(
                                  Controllers.numberField(
                                      Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)))
                  .collapsed(true));

      // Capture Device
      builder.group(
          "items.capturedevice",
          group ->
              group
                  .name(withIcon("gui.watheextended.config.category.items.group.capturedevice"))
                  .description(Text.empty())
                  .option(
                      ConfigSettings.CAPTURE_DEVICE_PRICE.key(),
                      option ->
                          option
                              .name(text("text.price"))
                              .description(text("category.items.group.capturedevice.price"))
                              .defaultValue(ConfigSettings.CAPTURE_DEVICE_PRICE.fallback())
                              .controller(
                                  Controllers.numberField(
                                      Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)))
                  .option(
                      ConfigSettings.CAPTURE_DEVICE_COOLDOWN.key(),
                      option ->
                          option
                              .name(text("text.cooldown"))
                              .description(text("category.items.group.capturedevice.cooldown"))
                              .defaultValue(ConfigSettings.CAPTURE_DEVICE_COOLDOWN.fallback())
                              .controller(
                                  Controllers.numberField(
                                      Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)))
                  .collapsed(true));

      // Wrench
      builder.group(
          "items.wrench",
          group ->
              group
                  .name(withIcon("gui.watheextended.config.category.items.group.wrench"))
                  .description(Text.empty())
                  .option(
                      ConfigSettings.WRENCH_PRICE.key(),
                      option ->
                          option
                              .name(text("text.price"))
                              .description(text("category.items.group.wrench.price"))
                              .defaultValue(ConfigSettings.WRENCH_PRICE.fallback())
                              .controller(
                                  Controllers.numberField(
                                      Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)))
                  .option(
                      ConfigSettings.WRENCH_COOLDOWN.key(),
                      option ->
                          option
                              .name(text("text.cooldown"))
                              .description(text("category.items.group.wrench.cooldown"))
                              .defaultValue(ConfigSettings.WRENCH_COOLDOWN.fallback())
                              .controller(
                                  Controllers.numberField(
                                      Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)))
                  .collapsed(true));

      // Power Restoration
      builder.group(
          "items.powerrestoration",
          group ->
              group
                  .name(withIcon("gui.watheextended.config.category.items.group.powerrestoration"))
                  .description(Text.empty())
                  .option(
                      ConfigSettings.POWER_RESTORATION_PRICE.key(),
                      option ->
                          option
                              .name(text("text.price"))
                              .description(text("category.items.group.powerrestoration.price"))
                              .defaultValue(ConfigSettings.POWER_RESTORATION_PRICE.fallback())
                              .controller(
                                  Controllers.numberField(
                                      Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)))
                  .option(
                      ConfigSettings.POWER_RESTORATION_COOLDOWN.key(),
                      option ->
                          option
                              .name(text("text.cooldown"))
                              .description(text("category.items.group.powerrestoration.cooldown"))
                              .defaultValue(ConfigSettings.POWER_RESTORATION_COOLDOWN.fallback())
                              .controller(
                                  Controllers.numberField(
                                      Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)))
                  .collapsed(true));

      // Refresh Weapon Cooldown
      builder.group(
          "items.refreshweaponcooldown",
          group ->
              group
                  .name(
                      withIcon(
                          "gui.watheextended.config.category.items.group.refreshweaponcooldown"))
                  .option(
                      ConfigSettings.REFRESH_WEAPON_COOLDOWN_PRICE.key(),
                      option ->
                          option
                              .name(text("text.price"))
                              .description(text("category.items.group.refreshweaponcooldown.price"))
                              .defaultValue(ConfigSettings.REFRESH_WEAPON_COOLDOWN_PRICE.fallback())
                              .controller(
                                  Controllers.numberField(
                                      Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)))
                  .option(
                      ConfigSettings.REFRESH_WEAPON_COOLDOWN_COOLDOWN.key(),
                      option ->
                          option
                              .name(text("text.cooldown"))
                              .description(
                                  text("category.items.group.refreshweaponcooldown.cooldown"))
                              .defaultValue(ConfigSettings.REFRESH_WEAPON_COOLDOWN_COOLDOWN.fallback())
                              .controller(
                                  Controllers.numberField(
                                      Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)))
                  .collapsed(true));

      // Refresh Ability Cooldown
      builder.group(
          "items.refreshabilitycooldown",
          group ->
              group
                  .name(
                      withIcon(
                          "gui.watheextended.config.category.items.group.refreshabilitycooldown"))
                  .option(
                      ConfigSettings.REFRESH_ABILITY_COOLDOWN_PRICE.key(),
                      option ->
                          option
                              .name(text("text.price"))
                              .description(
                                  text("category.items.group.refreshabilitycooldown.price"))
                              .defaultValue(ConfigSettings.REFRESH_ABILITY_COOLDOWN_PRICE.fallback())
                              .controller(
                                  Controllers.numberField(
                                      Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)))
                  .option(
                      ConfigSettings.REFRESH_ABILITY_COOLDOWN_COOLDOWN.key(),
                      option ->
                          option
                              .name(text("text.cooldown"))
                              .description(
                                  text("category.items.group.refreshabilitycooldown.cooldown"))
                              .defaultValue(ConfigSettings.REFRESH_ABILITY_COOLDOWN_COOLDOWN.fallback())
                              .controller(
                                  Controllers.numberField(
                                      Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)))
                  .collapsed(true));

      // Refresh Potion Effect
      builder.group(
          "items.refreshpotioneffect",
          group ->
              group
                  .name(
                      withIcon("gui.watheextended.config.category.items.group.refreshpotioneffect"))
                  .description(Text.empty())
                  .option(
                      ConfigSettings.REFRESH_POTION_EFFECT_PRICE.key(),
                      option ->
                          option
                              .name(text("text.price"))
                              .description(text("category.items.group.refreshpotioneffect.price"))
                              .defaultValue(ConfigSettings.REFRESH_POTION_EFFECT_PRICE.fallback())
                              .controller(
                                  Controllers.numberField(
                                      Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)))
                  .option(
                      ConfigSettings.REFRESH_POTION_EFFECT_COOLDOWN.key(),
                      option ->
                          option
                              .name(text("text.cooldown"))
                              .description(
                                  text("category.items.group.refreshpotioneffect.cooldown"))
                              .defaultValue(ConfigSettings.REFRESH_POTION_EFFECT_COOLDOWN.fallback())
                              .controller(
                                  Controllers.numberField(
                                      Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)))
                  .collapsed(true));
    }

    if (cat.rezelyn.watheextended.api.config.noellesroles.ConfigHelper.isLoaded()) {
      // Defense Vial
      builder.group(
          "items.defense_vial",
          group ->
              group
                  .name(withIcon("gui.watheextended.config.category.items.group.defense_vial"))
                  .description(Text.empty())
                  .option(
                      ConfigSettings.NOELLESROLES_DEFENSE_VIAL_PRICE.key(),
                      option ->
                          option
                              .name(text("text.price"))
                              .description(text("category.items.group.defense_vial.price"))
                              .defaultValue(ConfigSettings.NOELLESROLES_DEFENSE_VIAL_PRICE.fallback())
                              .controller(
                                  Controllers.numberField(
                                      Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)))
                  .collapsed(true));

      // Delusion Vial
      builder.group(
          "items.delusion_vial",
          group ->
              group
                  .name(withIcon("gui.watheextended.config.category.items.group.delusion_vial"))
                  .description(Text.empty())
                  .option(
                      ConfigSettings.NOELLESROLES_DELUSION_VIAL_PRICE.key(),
                      option ->
                          option
                              .name(text("text.price"))
                              .description(text("category.items.group.delusion_vial.price"))
                              .defaultValue(ConfigSettings.NOELLESROLES_DELUSION_VIAL_PRICE.fallback())
                              .controller(
                                  Controllers.numberField(
                                      Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)))
                  .collapsed(true));

      // Role Mine
      builder.group(
          "items.role_mine",
          group ->
              group
                  .name(withIcon("gui.watheextended.config.category.items.group.role_mine"))
                  .description(Text.empty())
                  .option(
                      ConfigSettings.NOELLESROLES_ROLE_MINE_PRICE.key(),
                      option ->
                          option
                              .name(text("text.price"))
                              .description(text("category.items.group.role_mine.price"))
                              .defaultValue(ConfigSettings.NOELLESROLES_ROLE_MINE_PRICE.fallback())
                              .controller(
                                  Controllers.numberField(
                                      Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)))
                  .collapsed(true));
    }

    if (cat.rezelyn.watheextended.api.config.starexpress.ConfigHelper.isLoaded()) {
      // Tape
      builder.group(
          "items.tape",
          group ->
              group
                  .name(withIcon("gui.watheextended.config.category.items.group.tape"))
                  .description(Text.empty())
                  .option(
                      ConfigSettings.STAREXPRESS_TAPE_PRICE.key(),
                      option ->
                          option
                              .name(text("text.price"))
                              .description(text("category.items.group.tape.price"))
                              .defaultValue(ConfigSettings.STAREXPRESS_TAPE_PRICE.fallback())
                              .controller(
                                  Controllers.numberField(
                                      Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)))
                  .option(
                      ConfigSettings.STAREXPRESS_TAPE_COOLDOWN.key(),
                      option ->
                          option
                              .name(text("text.cooldown"))
                              .description(text("category.items.group.tape.cooldown"))
                              .defaultValue(ConfigSettings.STAREXPRESS_TAPE_COOLDOWN.fallback())
                              .controller(
                                  Controllers.numberField(
                                      Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)))
                  .option(
                      ConfigSettings.STAREXPRESS_SUFFOCATION_TIME.key(),
                      option ->
                          option
                              .name(text("category.items.group.tape.suffocationtime"))
                              .description(text("category.items.group.tape.suffocationtime.desc"))
                              .defaultValue(ConfigSettings.STAREXPRESS_SUFFOCATION_TIME.fallback())
                              .controller(
                                  Controllers.numberField(
                                      Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)))
                  .option(
                      ConfigSettings.STAREXPRESS_TAPE_TEAR_CHECK_COUNT.key(),
                      option ->
                          option
                              .name(text("category.items.group.tape.tapetearcheckcount"))
                              .description(
                                  text("category.items.group.tape.tapetearcheckcount.desc"))
                              .defaultValue(ConfigSettings.STAREXPRESS_TAPE_TEAR_CHECK_COUNT.fallback())
                              .controller(
                                  Controllers.numberField(
                                      Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)))
                  .option(
                      ConfigSettings.STAREXPRESS_TAPE_TEAR_MOOD_CHANGE.key(),
                      option ->
                          option
                              .name(text("category.items.group.tape.tapetearmoodchange"))
                              .description(
                                  text("category.items.group.tape.tapetearmoodchange.desc"))
                              .defaultValue(ConfigSettings.STAREXPRESS_TAPE_TEAR_MOOD_CHANGE.fallback())
                              .controller(
                                  Controllers.numberSlider(Float.class, 0.0f, 1.0f, 0.1f, true))
                              .formatter(ConfigText::percent)
                              .validator(value -> range(value, 0.0f, 1.0f)))
                  .option(
                      ConfigSettings.STAREXPRESS_KILL_IF_CHECKED_AT_ZERO.key(),
                      option ->
                          option
                              .name(text("category.items.group.tape.killifcheckedatzero"))
                              .description(
                                  text("category.items.group.tape.killifcheckedatzero.desc"))
                              .defaultValue(ConfigSettings.STAREXPRESS_KILL_IF_CHECKED_AT_ZERO.fallback())
                              .controller(Controllers.bool(true))
                              .formatter(ConfigText::onOff))
                  .option(
                      ConfigSettings.STAREXPRESS_DISPLAY_SILENCED_TIP_DELAY.key(),
                      option ->
                          option
                              .name(text("category.items.group.tape.displaysilencedtipdelay"))
                              .description(
                                  text("category.items.group.tape.displaysilencedtipdelay.desc"))
                              .defaultValue(ConfigSettings.STAREXPRESS_DISPLAY_SILENCED_TIP_DELAY.fallback())
                              .controller(
                                  Controllers.numberField(
                                      Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)))
                  .collapsed(true));
    }

    if (cat.rezelyn.watheextended.api.config.stupidexpress.ConfigHelper.isLoaded()) {
      // Jerry Can
      builder.group(
          "items.jerry_can",
          group ->
              group
                  .name(withIcon("gui.watheextended.config.category.items.group.jerry_can"))
                  .description(Text.empty())
                  .option(
                      ConfigSettings.STUPIDEXPRESS_JERRY_CAN_COOLDOWN.key(),
                      option ->
                          option
                              .name(text("text.cooldown"))
                              .description(text("category.items.group.jerry_can.cooldown"))
                              .defaultValue(ConfigSettings.STUPIDEXPRESS_JERRY_CAN_COOLDOWN.fallback())
                              .controller(
                                  Controllers.numberField(
                                      Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)))
                  .collapsed(true));

      // Lighter
      builder.group(
          "items.lighter",
          group ->
              group
                  .name(withIcon("gui.watheextended.config.category.items.group.lighter"))
                  .description(Text.empty())
                  .option(
                      ConfigSettings.STUPIDEXPRESS_LIGHTER_COOLDOWN.key(),
                      option ->
                          option
                              .name(text("text.cooldown"))
                              .description(text("category.items.group.lighter.cooldown"))
                              .defaultValue(ConfigSettings.STUPIDEXPRESS_LIGHTER_COOLDOWN.fallback())
                              .controller(
                                  Controllers.numberField(
                                      Integer.class, Integer.MIN_VALUE, Integer.MAX_VALUE)))
                  .collapsed(true));
    }
  }

  private static Text withIcon(String langKey) {
    String text = Text.translatable(langKey).getString();
    if (text.isEmpty()) return Text.empty();

    MutableText result = Text.empty();
    StringBuilder segment = new StringBuilder();
    boolean isIcon = false;

    for (int i = 0; i < text.length(); i++) {
      char c = text.charAt(i);
      boolean isIconChar = c >= '\uE000' && c <= '\uF8FF';

      if (i == 0) {
        isIcon = isIconChar;
      } else if (isIconChar != isIcon) {
        flush(result, segment.toString(), isIcon);
        segment.setLength(0);
        isIcon = isIconChar;
      }
      segment.append(c);
    }

    if (!segment.isEmpty()) flush(result, segment.toString(), isIcon);
    return result;
  }

  private static void flush(MutableText into, String text, boolean isIcon) {
    if (text.isEmpty()) return;
    if (isIcon) {
      into.append(Text.literal(text).setStyle(ScreenUtils.ICON_STYLE));
    } else {
      into.append(Text.literal(text).styled(style -> style.withColor(0xFFFFFF)));
    }
  }
}
