package cat.rezelyn.watheextended.game;

import cat.rezelyn.watheextended.WatheExtendedServerConfig;
import cat.rezelyn.watheextended.api.config.noellesroles.ConfigHelper;
import cat.rezelyn.watheextended.mixin.game.shop.ShopEntryAccessor;
import cat.rezelyn.watheextended.network.ConfigSchema;
import cat.rezelyn.watheextended.network.ConfigSettings;
import dev.doctor4t.wathe.game.GameConstants;
import dev.doctor4t.wathe.index.WatheItems;
import dev.doctor4t.wathe.util.ShopEntry;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.item.Item;
import net.minecraft.world.World;

public final class ItemPrices {

  private static final List<Runnable> appliers = new ArrayList<>();
  private static final List<Consumer<World>> worldAppliers = new ArrayList<>();

  private ItemPrices() {}

  public static void registerAll() {
    register(
        () -> {
          setWatheShopPrice(WatheItems.KNIFE, WatheExtendedServerConfig.knifePrice);
          setWatheShopPrice(WatheItems.REVOLVER, WatheExtendedServerConfig.revolverPrice);
          setWatheShopPrice(WatheItems.GRENADE, WatheExtendedServerConfig.grenadePrice);
          setWatheShopPrice(WatheItems.PSYCHO_MODE, WatheExtendedServerConfig.psychoModePrice);
          setWatheShopPrice(WatheItems.POISON_VIAL, WatheExtendedServerConfig.poisonVialPrice);
          setWatheShopPrice(WatheItems.SCORPION, WatheExtendedServerConfig.scorpionPrice);
          setWatheShopPrice(WatheItems.FIRECRACKER, WatheExtendedServerConfig.firecrackerPrice);
          setWatheShopPrice(WatheItems.LOCKPICK, WatheExtendedServerConfig.lockpickPrice);
          setWatheShopPrice(WatheItems.CROWBAR, WatheExtendedServerConfig.crowbarPrice);
          setWatheShopPrice(WatheItems.BODY_BAG, WatheExtendedServerConfig.bodyBagPrice);
          setWatheShopPrice(WatheItems.BLACKOUT, WatheExtendedServerConfig.blackoutPrice);
          setWatheShopPrice(WatheItems.NOTE, WatheExtendedServerConfig.notePrice);
        });

    ConfigSchema.global(
        ConfigSettings.KNIFE_PRICE,
        () -> WatheExtendedServerConfig.knifePrice,
        value -> {
          WatheExtendedServerConfig.set("knifePrice", value);
          applyAll();
        });
    ConfigSchema.global(
        ConfigSettings.REVOLVER_PRICE,
        () -> WatheExtendedServerConfig.revolverPrice,
        value -> {
          WatheExtendedServerConfig.set("revolverPrice", value);
          applyAll();
        });
    ConfigSchema.global(
        ConfigSettings.GRENADE_PRICE,
        () -> WatheExtendedServerConfig.grenadePrice,
        value -> {
          WatheExtendedServerConfig.set("grenadePrice", value);
          applyAll();
        });
    ConfigSchema.global(
        ConfigSettings.PSYCHO_MODE_PRICE,
        () -> WatheExtendedServerConfig.psychoModePrice,
        value -> {
          WatheExtendedServerConfig.set("psychoModePrice", value);
          applyAll();
        });
    ConfigSchema.global(
        ConfigSettings.POISON_VIAL_PRICE,
        () -> WatheExtendedServerConfig.poisonVialPrice,
        value -> {
          WatheExtendedServerConfig.set("poisonVialPrice", value);
          applyAll();
        });
    ConfigSchema.global(
        ConfigSettings.SCORPION_PRICE,
        () -> WatheExtendedServerConfig.scorpionPrice,
        value -> {
          WatheExtendedServerConfig.set("scorpionPrice", value);
          applyAll();
        });
    ConfigSchema.global(
        ConfigSettings.FIRECRACKER_PRICE,
        () -> WatheExtendedServerConfig.firecrackerPrice,
        value -> {
          WatheExtendedServerConfig.set("firecrackerPrice", value);
          applyAll();
        });
    ConfigSchema.global(
        ConfigSettings.LOCKPICK_PRICE,
        () -> WatheExtendedServerConfig.lockpickPrice,
        value -> {
          WatheExtendedServerConfig.set("lockpickPrice", value);
          applyAll();
        });
    ConfigSchema.global(
        ConfigSettings.CROWBAR_PRICE,
        () -> WatheExtendedServerConfig.crowbarPrice,
        value -> {
          WatheExtendedServerConfig.set("crowbarPrice", value);
          applyAll();
        });
    ConfigSchema.global(
        ConfigSettings.BODY_BAG_PRICE,
        () -> WatheExtendedServerConfig.bodyBagPrice,
        value -> {
          WatheExtendedServerConfig.set("bodyBagPrice", value);
          applyAll();
        });
    ConfigSchema.global(
        ConfigSettings.BLACKOUT_PRICE,
        () -> WatheExtendedServerConfig.blackoutPrice,
        value -> {
          WatheExtendedServerConfig.set("blackoutPrice", value);
          applyAll();
        });
    ConfigSchema.global(
        ConfigSettings.NOTE_PRICE,
        () -> WatheExtendedServerConfig.notePrice,
        value -> {
          WatheExtendedServerConfig.set("notePrice", value);
          applyAll();
        });

    if (cat.rezelyn.watheextended.api.config.kinswathe.ConfigHelper.isLoaded()) {
      register(
          () -> {
            setConfigPrice(
                "org.BsXinQin.kinswathe.KinsWatheConfig",
                "CleanerGetCoins",
                WatheExtendedServerConfig.cleanerAcidBarrelCoinBonusEnabled
                    ? WatheExtendedServerConfig.cleanerAcidBarrelCoins
                    : 0);
            setConfigPrice(
                "org.BsXinQin.kinswathe.KinsWatheConfig",
                "CookPanPrice",
                WatheExtendedServerConfig.panPrice);
            setConfigPrice(
                "org.BsXinQin.kinswathe.KinsWatheConfig",
                "PhysicianPillPrice",
                WatheExtendedServerConfig.pillPrice);
            setConfigPrice(
                "org.BsXinQin.kinswathe.KinsWatheConfig",
                "LicensedVillainRevolverPrice",
                WatheExtendedServerConfig.revolverPrice);
            setConfigPrice(
                "org.BsXinQin.kinswathe.KinsWatheConfig",
                "DrugmakerPoisonInjectorPrice",
                WatheExtendedServerConfig.poisonInjectorPrice);
            setConfigPrice(
                "org.BsXinQin.kinswathe.KinsWatheConfig",
                "DrugmakerBlowgunPrice",
                WatheExtendedServerConfig.blowgunPrice);
            setConfigPrice(
                "org.BsXinQin.kinswathe.KinsWatheConfig",
                "KidnapperKnockoutDrugPrice",
                WatheExtendedServerConfig.knockoutDrugPrice);
            setConfigPrice(
                "org.BsXinQin.kinswathe.KinsWatheConfig",
                "TechnicianCaptureDevicePrice",
                WatheExtendedServerConfig.captureDevicePrice);
            setConfigPrice(
                "org.BsXinQin.kinswathe.KinsWatheConfig",
                "TechnicianWrenchPrice",
                WatheExtendedServerConfig.wrenchPrice);
            setConfigPrice(
                "org.BsXinQin.kinswathe.KinsWatheConfig",
                "TechnicianPowerRestorationPrice",
                WatheExtendedServerConfig.powerRestorationPrice);
            setConfigPrice(
                "org.BsXinQin.kinswathe.KinsWatheConfig",
                "HackerRefreshWeaponCooldownPrice",
                WatheExtendedServerConfig.refreshWeaponCooldownPrice);
            setConfigPrice(
                "org.BsXinQin.kinswathe.KinsWatheConfig",
                "HackerRefreshAbilityCooldownPrice",
                WatheExtendedServerConfig.refreshAbilityCooldownPrice);
            setConfigPrice(
                "org.BsXinQin.kinswathe.KinsWatheConfig",
                "HackerRefreshPotionEffectPrice",
                WatheExtendedServerConfig.refreshPotionEffectPrice);
          });

      registerWorldApplier(
          world -> {
            String cls = "org.BsXinQin.kinswathe.component.ConfigWorldComponent";
            setWorldComponentField(world, cls, "CookPanPrice", WatheExtendedServerConfig.panPrice);
            setWorldComponentField(
                world, cls, "PhysicianPillPrice", WatheExtendedServerConfig.pillPrice);
            setWorldComponentField(
                world,
                cls,
                "LicensedVillainRevolverPrice",
                WatheExtendedServerConfig.revolverPrice);
            setWorldComponentField(
                world,
                cls,
                "DrugmakerPoisonInjectorPrice",
                WatheExtendedServerConfig.poisonInjectorPrice);
            setWorldComponentField(
                world, cls, "DrugmakerBlowgunPrice", WatheExtendedServerConfig.blowgunPrice);
            setWorldComponentField(
                world,
                cls,
                "KidnapperKnockoutDrugPrice",
                WatheExtendedServerConfig.knockoutDrugPrice);
            setWorldComponentField(
                world,
                cls,
                "TechnicianCaptureDevicePrice",
                WatheExtendedServerConfig.captureDevicePrice);
            setWorldComponentField(
                world, cls, "TechnicianWrenchPrice", WatheExtendedServerConfig.wrenchPrice);
            setWorldComponentField(
                world,
                cls,
                "TechnicianPowerRestorationPrice",
                WatheExtendedServerConfig.powerRestorationPrice);
            setWorldComponentField(
                world,
                cls,
                "HackerRefreshWeaponCooldownPrice",
                WatheExtendedServerConfig.refreshWeaponCooldownPrice);
            setWorldComponentField(
                world,
                cls,
                "HackerRefreshAbilityCooldownPrice",
                WatheExtendedServerConfig.refreshAbilityCooldownPrice);
            setWorldComponentField(
                world,
                cls,
                "HackerRefreshPotionEffectPrice",
                WatheExtendedServerConfig.refreshPotionEffectPrice);
          });

      ConfigSchema.global(
          ConfigSettings.HUNTING_KNIFE_PRICE,
          () -> WatheExtendedServerConfig.huntingKnifePrice,
          value -> {
            WatheExtendedServerConfig.set("huntingKnifePrice", value);
            applyAll();
          });
      ConfigSchema.global(
          ConfigSettings.POISON_INJECTOR_PRICE,
          () -> WatheExtendedServerConfig.poisonInjectorPrice,
          value -> {
            WatheExtendedServerConfig.set("poisonInjectorPrice", value);
            applyAll();
          });
      ConfigSchema.global(
          ConfigSettings.BLOWGUN_PRICE,
          () -> WatheExtendedServerConfig.blowgunPrice,
          value -> {
            WatheExtendedServerConfig.set("blowgunPrice", value);
            applyAll();
          });
      ConfigSchema.global(
          ConfigSettings.KNOCKOUT_DRUG_PRICE,
          () -> WatheExtendedServerConfig.knockoutDrugPrice,
          value -> {
            WatheExtendedServerConfig.set("knockoutDrugPrice", value);
            applyAll();
          });
      ConfigSchema.global(
          ConfigSettings.PAN_PRICE,
          () -> WatheExtendedServerConfig.panPrice,
          value -> {
            WatheExtendedServerConfig.set("panPrice", value);
            applyAll();
          });
      ConfigSchema.global(
          ConfigSettings.PILL_PRICE,
          () -> WatheExtendedServerConfig.pillPrice,
          value -> {
            WatheExtendedServerConfig.set("pillPrice", value);
            applyAll();
          });
      ConfigSchema.global(
          ConfigSettings.CAPTURE_DEVICE_PRICE,
          () -> WatheExtendedServerConfig.captureDevicePrice,
          value -> {
            WatheExtendedServerConfig.set("captureDevicePrice", value);
            applyAll();
          });
      ConfigSchema.global(
          ConfigSettings.WRENCH_PRICE,
          () -> WatheExtendedServerConfig.wrenchPrice,
          value -> {
            WatheExtendedServerConfig.set("wrenchPrice", value);
            applyAll();
          });
      ConfigSchema.global(
          ConfigSettings.POWER_RESTORATION_PRICE,
          () -> WatheExtendedServerConfig.powerRestorationPrice,
          value -> {
            WatheExtendedServerConfig.set("powerRestorationPrice", value);
            applyAll();
          });
      ConfigSchema.global(
          ConfigSettings.REFRESH_WEAPON_COOLDOWN_PRICE,
          () -> WatheExtendedServerConfig.refreshWeaponCooldownPrice,
          value -> {
            WatheExtendedServerConfig.set("refreshWeaponCooldownPrice", value);
            applyAll();
          });
      ConfigSchema.global(
          ConfigSettings.REFRESH_ABILITY_COOLDOWN_PRICE,
          () -> WatheExtendedServerConfig.refreshAbilityCooldownPrice,
          value -> {
            WatheExtendedServerConfig.set("refreshAbilityCooldownPrice", value);
            applyAll();
          });
      ConfigSchema.global(
          ConfigSettings.REFRESH_POTION_EFFECT_PRICE,
          () -> WatheExtendedServerConfig.refreshPotionEffectPrice,
          value -> {
            WatheExtendedServerConfig.set("refreshPotionEffectPrice", value);
            applyAll();
          });
    }

    if (ConfigHelper.isLoaded()) {
      register(
          () -> {
            setConfigPrice(
                "org.agmas.noellesroles.config.NoellesRolesConfig",
                "defenseVialPrice",
                WatheExtendedServerConfig.defenseVialPrice);
            setConfigPrice(
                "org.agmas.noellesroles.config.NoellesRolesConfig",
                "roleMinePrice",
                WatheExtendedServerConfig.roleMinePrice);
            setShopListPrice(
                org.agmas.noellesroles.Noellesroles.FRAMING_ROLES_SHOP,
                org.agmas.noellesroles.ModItems.DELUSION_VIAL,
                WatheExtendedServerConfig.delusionVialPrice);
          });

      ConfigSchema.global(
          ConfigSettings.NOELLESROLES_DEFENSE_VIAL_PRICE,
          () -> WatheExtendedServerConfig.defenseVialPrice,
          cat.rezelyn.watheextended.api.config.noellesroles.ConfigHelper::setDefenseVialPrice);
      ConfigSchema.global(
          ConfigSettings.NOELLESROLES_ROLE_MINE_PRICE,
          () -> WatheExtendedServerConfig.roleMinePrice,
          cat.rezelyn.watheextended.api.config.noellesroles.ConfigHelper::setRoleMinePrice);
      ConfigSchema.global(
          ConfigSettings.NOELLESROLES_DELUSION_VIAL_PRICE,
          () -> WatheExtendedServerConfig.delusionVialPrice,
          cat.rezelyn.watheextended.api.config.noellesroles.ConfigHelper::setDelusionVialPrice);
    }

    if (cat.rezelyn.watheextended.api.config.starexpress.ConfigHelper.isLoaded()) {
      register(
          () ->
              setShopListPrice(
                  org.aussiebox.starexpress.StarryExpressConstants.MUZZLER_SHOP,
                  org.aussiebox.starexpress.item.StarryExpressItems.TAPE,
                  WatheExtendedServerConfig.tapePrice));

      ConfigSchema.global(
          ConfigSettings.STAREXPRESS_TAPE_PRICE,
          () -> WatheExtendedServerConfig.tapePrice,
          value -> {
            WatheExtendedServerConfig.set("tapePrice", value);
            applyAll();
          });
    }
  }

  public static void register(Runnable applier) {
    appliers.add(applier);
  }

  public static void registerWorldApplier(Consumer<World> applier) {
    worldAppliers.add(applier);
  }

  public static void applyAll() {
    for (Runnable applier : appliers) {
      try {
        applier.run();
      } catch (Throwable ignored) {
      }
    }
  }

  public static void applyWorldAll(World world) {
    applyAll();
    for (Consumer<World> applier : worldAppliers) {
      try {
        applier.accept(world);
      } catch (Throwable ignored) {
      }
    }
  }

  public static void setWatheShopPrice(Item item, int price) {
    for (ShopEntry entry : GameConstants.SHOP_ENTRIES) {
      if (entry.stack().getItem() == item) {
        ((ShopEntryAccessor) entry).watheextended$setPrice(price);
        return;
      }
    }
  }

  public static void setShopListPrice(List<? extends ShopEntry> shop, Item item, int price) {
    for (ShopEntry entry : shop) {
      if (entry.stack().getItem() == item) {
        ((ShopEntryAccessor) entry).watheextended$setPrice(price);
        return;
      }
    }
  }

  public static void setConfigPrice(String configClass, String field, int price) {
    try {
      Class<?> cls = Class.forName(configClass);
      Object handler = cls.getField("HANDLER").get(null);
      Object cfg = handler.getClass().getMethod("instance").invoke(handler);
      cfg.getClass().getField(field).set(cfg, price);
    } catch (Throwable ignored) {
    }
  }

  public static void setWorldComponentField(
      World world, String componentClass, String field, int value) {
    try {
      Class<?> cls = Class.forName(componentClass);
      Object key = cls.getField("KEY").get(null);
      Object comp = key.getClass().getMethod("get", Object.class).invoke(key, world);
      comp.getClass().getField(field).set(comp, value);
    } catch (Throwable ignored) {
    }
  }
}
