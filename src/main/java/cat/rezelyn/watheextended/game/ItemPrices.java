package cat.rezelyn.watheextended.game;

import cat.rezelyn.watheextended.WatheExtendedServerConfig;
import cat.rezelyn.watheextended.mixin.game.shop.ShopEntryAccessor;
import cat.rezelyn.watheextended.network.config.ConfigSchema;
import cat.rezelyn.watheextended.network.ServerNetworking.isLoaded;
import dev.doctor4t.wathe.game.GameConstants;
import dev.doctor4t.wathe.index.WatheItems;
import dev.doctor4t.wathe.util.ShopEntry;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.item.Item;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public final class ItemPrices {

    private static final List<Runnable> appliers = new ArrayList<>();
    private static final List<Consumer<World>> worldAppliers = new ArrayList<>();

    private ItemPrices() {
    }

    public static void registerAll() {

        ServerLifecycleEvents.SERVER_STARTED.register(server -> server.getWorlds().forEach(ItemPrices::applyWorldAll));

        register(() -> {
            setShopPrice(WatheItems.KNIFE, WatheExtendedServerConfig.KNIFE_PRICE.serverValue());
            setShopPrice(WatheItems.REVOLVER, WatheExtendedServerConfig.REVOLVER_PRICE.serverValue());
            setShopPrice(WatheItems.GRENADE, WatheExtendedServerConfig.GRENADE_PRICE.serverValue());
            setShopPrice(WatheItems.PSYCHO_MODE, WatheExtendedServerConfig.PSYCHO_MODE_PRICE.serverValue());
            setShopPrice(WatheItems.POISON_VIAL, WatheExtendedServerConfig.POISON_VIAL_PRICE.serverValue());
            setShopPrice(WatheItems.SCORPION, WatheExtendedServerConfig.SCORPION_PRICE.serverValue());
            setShopPrice(WatheItems.FIRECRACKER, WatheExtendedServerConfig.FIRECRACKER_PRICE.serverValue());
            setShopPrice(WatheItems.LOCKPICK, WatheExtendedServerConfig.LOCKPICK_PRICE.serverValue());
            setShopPrice(WatheItems.CROWBAR, WatheExtendedServerConfig.CROWBAR_PRICE.serverValue());
            setShopPrice(WatheItems.BODY_BAG, WatheExtendedServerConfig.BODY_BAG_PRICE.serverValue());
            setShopPrice(WatheItems.BLACKOUT, WatheExtendedServerConfig.BLACKOUT_PRICE.serverValue());
            setShopPrice(WatheItems.NOTE, WatheExtendedServerConfig.NOTE_PRICE.serverValue());
        });

        ConfigSchema.global(WatheExtendedServerConfig.KNIFE_PRICE, ItemPrices::applyAll);
        ConfigSchema.global(WatheExtendedServerConfig.REVOLVER_PRICE, ItemPrices::applyAll);
        ConfigSchema.global(WatheExtendedServerConfig.GRENADE_PRICE, ItemPrices::applyAll);
        ConfigSchema.global(WatheExtendedServerConfig.PSYCHO_MODE_PRICE, ItemPrices::applyAll);
        ConfigSchema.global(WatheExtendedServerConfig.POISON_VIAL_PRICE, ItemPrices::applyAll);
        ConfigSchema.global(WatheExtendedServerConfig.SCORPION_PRICE, ItemPrices::applyAll);
        ConfigSchema.global(WatheExtendedServerConfig.FIRECRACKER_PRICE, ItemPrices::applyAll);
        ConfigSchema.global(WatheExtendedServerConfig.LOCKPICK_PRICE, ItemPrices::applyAll);
        ConfigSchema.global(WatheExtendedServerConfig.CROWBAR_PRICE, ItemPrices::applyAll);
        ConfigSchema.global(WatheExtendedServerConfig.BODY_BAG_PRICE, ItemPrices::applyAll);
        ConfigSchema.global(WatheExtendedServerConfig.BLACKOUT_PRICE, ItemPrices::applyAll);
        ConfigSchema.global(WatheExtendedServerConfig.NOTE_PRICE, ItemPrices::applyAll);

        if (isLoaded.KinsWathe) {
            register(() -> {
                setConfigPrice("org.BsXinQin.kinswathe.KinsWatheConfig", "CleanerGetCoins",
                        WatheExtendedServerConfig.CLEANER_ACID_BARREL_COIN_BONUS_ENABLED.serverValue()
                                ? WatheExtendedServerConfig.CLEANER_ACID_BARREL_COINS.serverValue()
                                : 0);
                setConfigPrice("org.BsXinQin.kinswathe.KinsWatheConfig", "CookPanPrice",
                        WatheExtendedServerConfig.PAN_PRICE.serverValue());
                setConfigPrice("org.BsXinQin.kinswathe.KinsWatheConfig", "PhysicianPillPrice",
                        WatheExtendedServerConfig.PILL_PRICE.serverValue());
                setConfigPrice("org.BsXinQin.kinswathe.KinsWatheConfig", "LicensedVillainRevolverPrice",
                        WatheExtendedServerConfig.REVOLVER_PRICE.serverValue());
                setConfigPrice("org.BsXinQin.kinswathe.KinsWatheConfig", "DrugmakerPoisonInjectorPrice",
                        WatheExtendedServerConfig.POISON_INJECTOR_PRICE.serverValue());
                setConfigPrice("org.BsXinQin.kinswathe.KinsWatheConfig", "DrugmakerBlowgunPrice",
                        WatheExtendedServerConfig.BLOWGUN_PRICE.serverValue());
                setConfigPrice("org.BsXinQin.kinswathe.KinsWatheConfig", "KidnapperKnockoutDrugPrice",
                        WatheExtendedServerConfig.KNOCKOUT_DRUG_PRICE.serverValue());
                setConfigPrice("org.BsXinQin.kinswathe.KinsWatheConfig", "TechnicianCaptureDevicePrice",
                        WatheExtendedServerConfig.CAPTURE_DEVICE_PRICE.serverValue());
                setConfigPrice("org.BsXinQin.kinswathe.KinsWatheConfig", "TechnicianWrenchPrice",
                        WatheExtendedServerConfig.WRENCH_PRICE.serverValue());
                setConfigPrice("org.BsXinQin.kinswathe.KinsWatheConfig", "TechnicianPowerRestorationPrice",
                        WatheExtendedServerConfig.POWER_RESTORATION_PRICE.serverValue());
                setConfigPrice("org.BsXinQin.kinswathe.KinsWatheConfig", "HackerRefreshWeaponCooldownPrice",
                        WatheExtendedServerConfig.REFRESH_WEAPON_COOLDOWN_PRICE.serverValue());
                setConfigPrice("org.BsXinQin.kinswathe.KinsWatheConfig", "HackerRefreshAbilityCooldownPrice",
                        WatheExtendedServerConfig.REFRESH_ABILITY_COOLDOWN_PRICE.serverValue());
                setConfigPrice("org.BsXinQin.kinswathe.KinsWatheConfig", "HackerRefreshPotionEffectPrice",
                        WatheExtendedServerConfig.REFRESH_POTION_EFFECT_PRICE.serverValue());
            });

            registerWorldApplier(world -> {
                String Class = "org.BsXinQin.kinswathe.component.ConfigWorldComponent";

                setWorldComponentField(world, Class, "CookPanPrice", WatheExtendedServerConfig.PAN_PRICE.serverValue());
                setWorldComponentField(world, Class, "PhysicianPillPrice", WatheExtendedServerConfig.PILL_PRICE.serverValue());
                setWorldComponentField(world, Class, "LicensedVillainRevolverPrice", WatheExtendedServerConfig.REVOLVER_PRICE.serverValue());
                setWorldComponentField(world, Class, "DrugmakerPoisonInjectorPrice", WatheExtendedServerConfig.POISON_INJECTOR_PRICE.serverValue());
                setWorldComponentField(world, Class, "DrugmakerBlowgunPrice", WatheExtendedServerConfig.BLOWGUN_PRICE.serverValue());
                setWorldComponentField(world, Class, "KidnapperKnockoutDrugPrice", WatheExtendedServerConfig.KNOCKOUT_DRUG_PRICE.serverValue());
                setWorldComponentField(world, Class, "TechnicianCaptureDevicePrice", WatheExtendedServerConfig.CAPTURE_DEVICE_PRICE.serverValue());
                setWorldComponentField(world, Class, "TechnicianWrenchPrice", WatheExtendedServerConfig.WRENCH_PRICE.serverValue());
                setWorldComponentField(world, Class, "TechnicianPowerRestorationPrice", WatheExtendedServerConfig.POWER_RESTORATION_PRICE.serverValue());
                setWorldComponentField(world, Class, "HackerRefreshWeaponCooldownPrice", WatheExtendedServerConfig.REFRESH_WEAPON_COOLDOWN_PRICE.serverValue());
                setWorldComponentField(world, Class, "HackerRefreshAbilityCooldownPrice", WatheExtendedServerConfig.REFRESH_ABILITY_COOLDOWN_PRICE.serverValue());
                setWorldComponentField(world, Class, "HackerRefreshPotionEffectPrice", WatheExtendedServerConfig.REFRESH_POTION_EFFECT_PRICE.serverValue());
            });

            ConfigSchema.global(WatheExtendedServerConfig.HUNTING_KNIFE_PRICE, ItemPrices::applyAll);
            ConfigSchema.global(WatheExtendedServerConfig.POISON_INJECTOR_PRICE, ItemPrices::applyAll);
            ConfigSchema.global(WatheExtendedServerConfig.BLOWGUN_PRICE, ItemPrices::applyAll);
            ConfigSchema.global(WatheExtendedServerConfig.KNOCKOUT_DRUG_PRICE, ItemPrices::applyAll);
            ConfigSchema.global(WatheExtendedServerConfig.PAN_PRICE, ItemPrices::applyAll);
            ConfigSchema.global(WatheExtendedServerConfig.PILL_PRICE, ItemPrices::applyAll);
            ConfigSchema.global(WatheExtendedServerConfig.CAPTURE_DEVICE_PRICE, ItemPrices::applyAll);
            ConfigSchema.global(WatheExtendedServerConfig.WRENCH_PRICE, ItemPrices::applyAll);
            ConfigSchema.global(WatheExtendedServerConfig.POWER_RESTORATION_PRICE, ItemPrices::applyAll);
            ConfigSchema.global(WatheExtendedServerConfig.REFRESH_WEAPON_COOLDOWN_PRICE, ItemPrices::applyAll);
            ConfigSchema.global(WatheExtendedServerConfig.REFRESH_ABILITY_COOLDOWN_PRICE, ItemPrices::applyAll);
            ConfigSchema.global(WatheExtendedServerConfig.REFRESH_POTION_EFFECT_PRICE, ItemPrices::applyAll);
        }

        if (isLoaded.NoellesRoles) {
            register(() -> {
                String Class = "org.agmas.noellesroles.config.NoellesRolesConfig";

                setConfigPrice(Class, "defenseVialPrice", WatheExtendedServerConfig.NOELLESROLES_DEFENSE_VIAL_PRICE.serverValue());
                setConfigPrice(Class, "roleMinePrice", WatheExtendedServerConfig.NOELLESROLES_ROLE_MINE_PRICE.serverValue());

                setShopListPrice(
                        org.agmas.noellesroles.Noellesroles.FRAMING_ROLES_SHOP,
                        org.agmas.noellesroles.ModItems.DELUSION_VIAL,
                        WatheExtendedServerConfig.NOELLESROLES_DELUSION_VIAL_PRICE.serverValue());
            });

            ConfigSchema.global(WatheExtendedServerConfig.NOELLESROLES_DEFENSE_VIAL_PRICE, ItemPrices::applyAll);
            ConfigSchema.global(WatheExtendedServerConfig.NOELLESROLES_ROLE_MINE_PRICE, ItemPrices::applyAll);
            ConfigSchema.global(WatheExtendedServerConfig.NOELLESROLES_DELUSION_VIAL_PRICE, ItemPrices::applyAll);
        }

        if (isLoaded.StarExpress) {
            register(() -> {
                setShopListPrice(
                        org.aussiebox.starexpress.StarryExpressConstants.MUZZLER_SHOP,
                        org.aussiebox.starexpress.item.StarryExpressItems.TAPE,
                        WatheExtendedServerConfig.STAREXPRESS_TAPE_PRICE.serverValue());
            });

            ConfigSchema.global(WatheExtendedServerConfig.STAREXPRESS_TAPE_PRICE, ItemPrices::applyAll);
        }
    }

    public static void register(Runnable applier) {
        appliers.add(applier);
    }

    public static void registerWorldApplier(Consumer<World> applier) {
        worldAppliers.add(applier);
    }

    public static void applyAll() {
        if (ConfigSchema.isShopRefreshDeferred()) return;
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

    public static void setShopPrice(Item item, int price) {
        for (ShopEntry entry : GameConstants.SHOP_ENTRIES) {
            if (entry.stack().getItem() == item) {
                ((ShopEntryAccessor) entry).watheextended$setPrice(price);
                return;
            }
        }
    }

    public static void setConfigPrice(String configClass, String field, int price) {
        try {
            Class<?> c = Class.forName(configClass);
            Object handler = c.getField("HANDLER").get(null);
            Object config = handler.getClass().getMethod("instance").invoke(handler);
            config.getClass().getField(field).set(config, price);
        } catch (Throwable ignored) {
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

    public static void setWorldComponentField(World world, String componentClass, String field, int value) {
        try {
            Class<?> c = Class.forName(componentClass);
            Object key = c.getField("KEY").get(null);
            Object component = key.getClass().getMethod("get", Object.class).invoke(key, world);
            component.getClass().getField(field).set(component, value);
        } catch (Throwable ignored) {
        }
    }
}
