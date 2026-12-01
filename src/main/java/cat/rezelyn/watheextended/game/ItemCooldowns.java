package cat.rezelyn.watheextended.game;

import cat.rezelyn.watheextended.WatheExtendedServerConfig;
import cat.rezelyn.watheextended.api.config.stupidexpress.ConfigHelper;
import cat.rezelyn.watheextended.network.ConfigSchema;
import cat.rezelyn.watheextended.network.ConfigSettings;
import dev.doctor4t.wathe.game.GameConstants;
import dev.doctor4t.wathe.index.WatheItems;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;

public final class ItemCooldowns {

  private static final List<Runnable> appliers = new ArrayList<>();

  private ItemCooldowns() {}

  public static void registerAll() {
    register(
        () -> {
          setCooldown(WatheItems.KNIFE, WatheExtendedServerConfig.knifeCooldown);
          setCooldown(WatheItems.REVOLVER, WatheExtendedServerConfig.revolverCooldown);
          setCooldown(WatheItems.PSYCHO_MODE, WatheExtendedServerConfig.psychoModeCooldown);
          setCooldown(WatheItems.LOCKPICK, WatheExtendedServerConfig.lockpickCooldown);
          setCooldown(WatheItems.CROWBAR, WatheExtendedServerConfig.crowbarCooldown);
          setCooldown(WatheItems.BODY_BAG, WatheExtendedServerConfig.bodyBagCooldown);
          setCooldown(WatheItems.BLACKOUT, WatheExtendedServerConfig.blackoutCooldown);
        });

    ConfigSchema.global(
        ConfigSettings.GRENADE_COOLDOWN,
        () -> WatheExtendedServerConfig.grenadeCooldown,
        value -> WatheExtendedServerConfig.set("grenadeCooldown", value));
    ConfigSchema.global(
        ConfigSettings.KNIFE_COOLDOWN,
        () -> WatheExtendedServerConfig.knifeCooldown,
        value -> {
          WatheExtendedServerConfig.set("knifeCooldown", value);
          applyAll();
        });
    ConfigSchema.global(
        ConfigSettings.REVOLVER_COOLDOWN,
        () -> WatheExtendedServerConfig.revolverCooldown,
        value -> {
          WatheExtendedServerConfig.set("revolverCooldown", value);
          applyAll();
        });
    ConfigSchema.global(
        ConfigSettings.PSYCHO_MODE_COOLDOWN,
        () -> WatheExtendedServerConfig.psychoModeCooldown,
        value -> {
          WatheExtendedServerConfig.set("psychoModeCooldown", value);
          applyAll();
        });
    ConfigSchema.global(
        ConfigSettings.LOCKPICK_COOLDOWN,
        () -> WatheExtendedServerConfig.lockpickCooldown,
        value -> {
          WatheExtendedServerConfig.set("lockpickCooldown", value);
          applyAll();
        });
    ConfigSchema.global(
        ConfigSettings.CROWBAR_COOLDOWN,
        () -> WatheExtendedServerConfig.crowbarCooldown,
        value -> {
          WatheExtendedServerConfig.set("crowbarCooldown", value);
          applyAll();
        });
    ConfigSchema.global(
        ConfigSettings.BODY_BAG_COOLDOWN,
        () -> WatheExtendedServerConfig.bodyBagCooldown,
        value -> {
          WatheExtendedServerConfig.set("bodyBagCooldown", value);
          applyAll();
        });
    ConfigSchema.global(
        ConfigSettings.BLACKOUT_COOLDOWN,
        () -> WatheExtendedServerConfig.blackoutCooldown,
        value -> {
          WatheExtendedServerConfig.set("blackoutCooldown", value);
          applyAll();
        });

    if (cat.rezelyn.watheextended.api.config.kinswathe.ConfigHelper.isLoaded()) {
      register(
          () -> {
            setCooldown(
                "kinswathe",
                "sulfuric_acid_barrel",
                WatheExtendedServerConfig.sulfuricAcidBarrelCooldown);
            setCooldown(
                "kinswathe", "hunting_knife", WatheExtendedServerConfig.huntingKnifeCooldown);
            setCooldown("kinswathe", "medical_kit", WatheExtendedServerConfig.medicalKitCooldown);
            setCooldown("kinswathe", "pan", WatheExtendedServerConfig.panCooldown);
            setCooldown(
                "kinswathe", "poison_injector", WatheExtendedServerConfig.poisonInjectorCooldown);
            setCooldown("kinswathe", "pill", WatheExtendedServerConfig.pillCooldown);
            setCooldown("kinswathe", "blowgun", WatheExtendedServerConfig.blowgunCooldown);
            setCooldown(
                "kinswathe", "knockout_drug", WatheExtendedServerConfig.knockoutDrugCooldown);
            setCooldown(
                "kinswathe", "capture_device", WatheExtendedServerConfig.captureDeviceCooldown);
            setCooldown("kinswathe", "wrench", WatheExtendedServerConfig.wrenchCooldown);
            setCooldown(
                "kinswathe",
                "icon_power_restoration",
                WatheExtendedServerConfig.powerRestorationCooldown);
            setCooldown(
                "kinswathe",
                "icon_weapon_cooldown_refresh",
                WatheExtendedServerConfig.refreshWeaponCooldownCooldown);
            setCooldown(
                "kinswathe",
                "icon_ability_cooldown_refresh",
                WatheExtendedServerConfig.refreshAbilityCooldownCooldown);
            setCooldown(
                "kinswathe",
                "icon_potion_effect_refresh",
                WatheExtendedServerConfig.refreshPotionEffectCooldown);
          });

      ConfigSchema.global(
          ConfigSettings.SULFURIC_ACID_BARREL_COOLDOWN,
          () -> WatheExtendedServerConfig.sulfuricAcidBarrelCooldown,
          value -> {
            WatheExtendedServerConfig.set("sulfuricAcidBarrelCooldown", value);
            applyAll();
          });
      ConfigSchema.global(
          ConfigSettings.HUNTING_KNIFE_COOLDOWN,
          () -> WatheExtendedServerConfig.huntingKnifeCooldown,
          value -> {
            WatheExtendedServerConfig.set("huntingKnifeCooldown", value);
            applyAll();
          });
      ConfigSchema.global(
          ConfigSettings.MEDICAL_KIT_COOLDOWN,
          () -> WatheExtendedServerConfig.medicalKitCooldown,
          value -> {
            WatheExtendedServerConfig.set("medicalKitCooldown", value);
            applyAll();
          });
      ConfigSchema.global(
          ConfigSettings.MEDICAL_KIT_VISIBLE_PLAYER_COUNT,
          () -> WatheExtendedServerConfig.medicalKitVisiblePlayerCount,
          value -> WatheExtendedServerConfig.set("medicalKitVisiblePlayerCount", value));
      ConfigSchema.global(
          ConfigSettings.PAN_COOLDOWN,
          () -> WatheExtendedServerConfig.panCooldown,
          value -> {
            WatheExtendedServerConfig.set("panCooldown", value);
            applyAll();
          });
      ConfigSchema.global(
          ConfigSettings.POISON_INJECTOR_COOLDOWN,
          () -> WatheExtendedServerConfig.poisonInjectorCooldown,
          value -> {
            WatheExtendedServerConfig.set("poisonInjectorCooldown", value);
            applyAll();
          });
      ConfigSchema.global(
          ConfigSettings.PILL_COOLDOWN,
          () -> WatheExtendedServerConfig.pillCooldown,
          value -> {
            WatheExtendedServerConfig.set("pillCooldown", value);
            applyAll();
          });
      ConfigSchema.global(
          ConfigSettings.BLOWGUN_COOLDOWN,
          () -> WatheExtendedServerConfig.blowgunCooldown,
          value -> {
            WatheExtendedServerConfig.set("blowgunCooldown", value);
            applyAll();
          });
      ConfigSchema.global(
          ConfigSettings.KNOCKOUT_DRUG_COOLDOWN,
          () -> WatheExtendedServerConfig.knockoutDrugCooldown,
          value -> {
            WatheExtendedServerConfig.set("knockoutDrugCooldown", value);
            applyAll();
          });
      ConfigSchema.global(
          ConfigSettings.CAPTURE_DEVICE_COOLDOWN,
          () -> WatheExtendedServerConfig.captureDeviceCooldown,
          value -> {
            WatheExtendedServerConfig.set("captureDeviceCooldown", value);
            applyAll();
          });
      ConfigSchema.global(
          ConfigSettings.WRENCH_COOLDOWN,
          () -> WatheExtendedServerConfig.wrenchCooldown,
          value -> {
            WatheExtendedServerConfig.set("wrenchCooldown", value);
            applyAll();
          });
      ConfigSchema.global(
          ConfigSettings.POWER_RESTORATION_COOLDOWN,
          () -> WatheExtendedServerConfig.powerRestorationCooldown,
          value -> {
            WatheExtendedServerConfig.set("powerRestorationCooldown", value);
            applyAll();
          });
      ConfigSchema.global(
          ConfigSettings.REFRESH_WEAPON_COOLDOWN_COOLDOWN,
          () -> WatheExtendedServerConfig.refreshWeaponCooldownCooldown,
          value -> {
            WatheExtendedServerConfig.set("refreshWeaponCooldownCooldown", value);
            applyAll();
          });
      ConfigSchema.global(
          ConfigSettings.REFRESH_ABILITY_COOLDOWN_COOLDOWN,
          () -> WatheExtendedServerConfig.refreshAbilityCooldownCooldown,
          value -> {
            WatheExtendedServerConfig.set("refreshAbilityCooldownCooldown", value);
            applyAll();
          });
      ConfigSchema.global(
          ConfigSettings.REFRESH_POTION_EFFECT_COOLDOWN,
          () -> WatheExtendedServerConfig.refreshPotionEffectCooldown,
          value -> {
            WatheExtendedServerConfig.set("refreshPotionEffectCooldown", value);
            applyAll();
          });
    }

    if (cat.rezelyn.watheextended.api.config.starexpress.ConfigHelper.isLoaded()) {
      register(
          () ->
              cat.rezelyn.watheextended.api.config.starexpress.ConfigHelper
                  .applyMuzzlerTapeCooldown(WatheExtendedServerConfig.tapeCooldown));

      ConfigSchema.global(
          ConfigSettings.STAREXPRESS_TAPE_COOLDOWN,
          () -> WatheExtendedServerConfig.tapeCooldown,
          cat.rezelyn.watheextended.api.config.starexpress.ConfigHelper::setMuzzlerTapeCooldown);
    }

    if (ConfigHelper.isLoaded()) {
      ConfigSchema.global(
          ConfigSettings.STUPIDEXPRESS_JERRY_CAN_COOLDOWN,
          () -> WatheExtendedServerConfig.jerryCanCooldown,
          value -> WatheExtendedServerConfig.set("jerryCanCooldown", value));
      ConfigSchema.global(
          ConfigSettings.STUPIDEXPRESS_LIGHTER_COOLDOWN,
          () -> WatheExtendedServerConfig.lighterCooldown,
          value -> WatheExtendedServerConfig.set("lighterCooldown", value));
    }
  }

  public static void register(Runnable applier) {
    appliers.add(applier);
  }

  public static void applyAll() {
    for (Runnable applier : appliers) {
      try {
        applier.run();
      } catch (Throwable ignored) {
      }
    }
  }

  public static void setCooldown(Item item, int seconds) {
    GameConstants.ITEM_COOLDOWNS.put(item, seconds * 20);
  }

  public static void setCooldown(String namespace, String path, int seconds) {
    Item item = Registries.ITEM.get(Identifier.of(namespace, path));
    if (item != Items.AIR) GameConstants.ITEM_COOLDOWNS.put(item, seconds * 20);
  }
}
