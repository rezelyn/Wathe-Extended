package cat.rezelyn.watheextended.game;

import cat.rezelyn.watheextended.WatheExtendedServerConfig;
import cat.rezelyn.watheextended.api.config.AddonSources;
import cat.rezelyn.watheextended.network.config.ConfigSchema;
import cat.rezelyn.watheextended.network.ServerNetworking.isLoaded;
import dev.doctor4t.wathe.game.GameConstants;
import dev.doctor4t.wathe.index.WatheItems;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.List;

public final class ItemCooldowns {

    private static final List<Runnable> appliers = new ArrayList<>();

    private ItemCooldowns() {
    }

    public static void registerAll() {

        ServerLifecycleEvents.SERVER_STARTED.register(server -> applyAll());

        register(() -> {
            setCooldown(WatheItems.KNIFE, WatheExtendedServerConfig.KNIFE_COOLDOWN.serverValue());
            setCooldown(WatheItems.REVOLVER, WatheExtendedServerConfig.REVOLVER_COOLDOWN.serverValue());
            setCooldown(WatheItems.PSYCHO_MODE, WatheExtendedServerConfig.PSYCHO_MODE_COOLDOWN.serverValue());
            setCooldown(WatheItems.LOCKPICK, WatheExtendedServerConfig.LOCKPICK_COOLDOWN.serverValue());
            setCooldown(WatheItems.CROWBAR, WatheExtendedServerConfig.CROWBAR_COOLDOWN.serverValue());
            setCooldown(WatheItems.BODY_BAG, WatheExtendedServerConfig.BODY_BAG_COOLDOWN.serverValue());
            setCooldown(WatheItems.BLACKOUT, WatheExtendedServerConfig.BLACKOUT_COOLDOWN.serverValue());
        });

        ConfigSchema.global(WatheExtendedServerConfig.GRENADE_COOLDOWN);
        ConfigSchema.global(WatheExtendedServerConfig.KNIFE_COOLDOWN, ItemCooldowns::applyAll);
        ConfigSchema.global(WatheExtendedServerConfig.REVOLVER_COOLDOWN, ItemCooldowns::applyAll);
        ConfigSchema.global(WatheExtendedServerConfig.PSYCHO_MODE_COOLDOWN, ItemCooldowns::applyAll);
        ConfigSchema.global(WatheExtendedServerConfig.LOCKPICK_COOLDOWN, ItemCooldowns::applyAll);
        ConfigSchema.global(WatheExtendedServerConfig.CROWBAR_COOLDOWN, ItemCooldowns::applyAll);
        ConfigSchema.global(WatheExtendedServerConfig.BODY_BAG_COOLDOWN, ItemCooldowns::applyAll);
        ConfigSchema.global(WatheExtendedServerConfig.BLACKOUT_COOLDOWN, ItemCooldowns::applyAll);

        if (isLoaded.KinsWathe) {
            register(() -> {
                setCooldown("kinswathe", "sulfuric_acid_barrel", WatheExtendedServerConfig.SULFURIC_ACID_BARREL_COOLDOWN.serverValue());
                setCooldown("kinswathe", "hunting_knife", WatheExtendedServerConfig.HUNTING_KNIFE_COOLDOWN.serverValue());
                setCooldown("kinswathe", "medical_kit", WatheExtendedServerConfig.MEDICAL_KIT_COOLDOWN.serverValue());
                setCooldown("kinswathe", "pan", WatheExtendedServerConfig.PAN_COOLDOWN.serverValue());
                setCooldown("kinswathe", "poison_injector", WatheExtendedServerConfig.POISON_INJECTOR_COOLDOWN.serverValue());
                setCooldown("kinswathe", "pill", WatheExtendedServerConfig.PILL_COOLDOWN.serverValue());
                setCooldown("kinswathe", "blowgun", WatheExtendedServerConfig.BLOWGUN_COOLDOWN.serverValue());
                setCooldown("kinswathe", "knockout_drug", WatheExtendedServerConfig.KNOCKOUT_DRUG_COOLDOWN.serverValue());
                setCooldown("kinswathe", "capture_device", WatheExtendedServerConfig.CAPTURE_DEVICE_COOLDOWN.serverValue());
                setCooldown("kinswathe", "wrench", WatheExtendedServerConfig.WRENCH_COOLDOWN.serverValue());
                setCooldown("kinswathe", "icon_power_restoration", WatheExtendedServerConfig.POWER_RESTORATION_COOLDOWN.serverValue());
                setCooldown("kinswathe", "icon_weapon_cooldown_refresh", WatheExtendedServerConfig.REFRESH_WEAPON_COOLDOWN_COOLDOWN.serverValue());
                setCooldown("kinswathe", "icon_ability_cooldown_refresh", WatheExtendedServerConfig.REFRESH_ABILITY_COOLDOWN_COOLDOWN.serverValue());
                setCooldown("kinswathe", "icon_potion_effect_refresh", WatheExtendedServerConfig.REFRESH_POTION_EFFECT_COOLDOWN.serverValue());
            });

            ConfigSchema.global(WatheExtendedServerConfig.SULFURIC_ACID_BARREL_COOLDOWN, ItemCooldowns::applyAll);
            ConfigSchema.global(WatheExtendedServerConfig.HUNTING_KNIFE_COOLDOWN, ItemCooldowns::applyAll);
            ConfigSchema.global(WatheExtendedServerConfig.MEDICAL_KIT_COOLDOWN, ItemCooldowns::applyAll);
            ConfigSchema.global(WatheExtendedServerConfig.MEDICAL_KIT_VISIBLE_PLAYER_COUNT);
            ConfigSchema.global(WatheExtendedServerConfig.PAN_COOLDOWN, ItemCooldowns::applyAll);
            ConfigSchema.global(WatheExtendedServerConfig.POISON_INJECTOR_COOLDOWN, ItemCooldowns::applyAll);
            ConfigSchema.global(WatheExtendedServerConfig.PILL_COOLDOWN, ItemCooldowns::applyAll);
            ConfigSchema.global(WatheExtendedServerConfig.BLOWGUN_COOLDOWN, ItemCooldowns::applyAll);
            ConfigSchema.global(WatheExtendedServerConfig.KNOCKOUT_DRUG_COOLDOWN, ItemCooldowns::applyAll);
            ConfigSchema.global(WatheExtendedServerConfig.CAPTURE_DEVICE_COOLDOWN, ItemCooldowns::applyAll);
            ConfigSchema.global(WatheExtendedServerConfig.WRENCH_COOLDOWN, ItemCooldowns::applyAll);
            ConfigSchema.global(WatheExtendedServerConfig.POWER_RESTORATION_COOLDOWN, ItemCooldowns::applyAll);
            ConfigSchema.global(WatheExtendedServerConfig.REFRESH_WEAPON_COOLDOWN_COOLDOWN, ItemCooldowns::applyAll);
            ConfigSchema.global(WatheExtendedServerConfig.REFRESH_ABILITY_COOLDOWN_COOLDOWN, ItemCooldowns::applyAll);
            ConfigSchema.global(WatheExtendedServerConfig.REFRESH_POTION_EFFECT_COOLDOWN, ItemCooldowns::applyAll);
        }

        if (isLoaded.StarExpress) {
            register(WatheExtendedServerConfig::applyTapeCooldown);

            var tape = WatheExtendedServerConfig.STAREXPRESS_TAPE_COOLDOWN;
            ConfigSchema.registerAddon(tape.runtime(),
                    world -> AddonSources.TAPE.available(world, Integer.class),
                    world -> tape.serverValue(), (world, value) -> {
                        tape.save(value);
                        applyAll();
                    });
        }

        if (isLoaded.StupidExpress) {
            ConfigSchema.global(WatheExtendedServerConfig.STUPIDEXPRESS_JERRY_CAN_COOLDOWN);
            ConfigSchema.global(WatheExtendedServerConfig.STUPIDEXPRESS_LIGHTER_COOLDOWN);
        }
    }

    public static void register(Runnable applier) {
        appliers.add(applier);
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

    public static void setCooldown(Item item, int seconds) {
        GameConstants.ITEM_COOLDOWNS.put(item, seconds * 20);
    }

    public static void setCooldown(String namespace, String path, int seconds) {
        Item item = Registries.ITEM.get(Identifier.of(namespace, path));
        if (item != Items.AIR) GameConstants.ITEM_COOLDOWNS.put(item, seconds * 20);
    }
}
