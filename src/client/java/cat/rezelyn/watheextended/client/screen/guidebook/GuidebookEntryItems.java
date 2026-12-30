package cat.rezelyn.watheextended.client.screen.guidebook;

import cat.rezelyn.watheextended.WatheExtendedServerConfig;
import cat.rezelyn.watheextended.client.render.icon.IconRenderer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.*;
import java.util.function.IntSupplier;
import java.util.stream.Collectors;

public final class GuidebookEntryItems {
    /**
     * Items that are explicitly included in the entries
     */
    private static final Map<String, List<Entry>> INCLUDE = new LinkedHashMap<>();
    /**
     * Items that are excluded from the entries
     */
    private static final Map<String, Set<String>> EXCLUDE = new HashMap<>();

    /**
     * Default items that are available to all killer-sided roles
     */
    private static final List<Entry> DEFAULTS = List.of(
            Shop("wathe:knife", WatheExtendedServerConfig.KNIFE_PRICE::clientValue),
            Shop("wathe:revolver", WatheExtendedServerConfig.REVOLVER_PRICE::clientValue),
            Shop("wathe:grenade", WatheExtendedServerConfig.GRENADE_PRICE::clientValue),
            Shop("wathe:psycho_mode", WatheExtendedServerConfig.PSYCHO_MODE_PRICE::clientValue),
            Shop("wathe:poison_vial", WatheExtendedServerConfig.POISON_VIAL_PRICE::clientValue),
            Shop("wathe:scorpion", WatheExtendedServerConfig.SCORPION_PRICE::clientValue),
            Shop("wathe:firecracker", WatheExtendedServerConfig.FIRECRACKER_PRICE::clientValue),
            Shop("wathe:lockpick", WatheExtendedServerConfig.LOCKPICK_PRICE::clientValue),
            Shop("wathe:crowbar", WatheExtendedServerConfig.CROWBAR_PRICE::clientValue),
            Shop("wathe:body_bag", WatheExtendedServerConfig.BODY_BAG_PRICE::clientValue),
            Shop("wathe:blackout", WatheExtendedServerConfig.BLACKOUT_PRICE::clientValue),
            Shop("wathe:note", WatheExtendedServerConfig.NOTE_PRICE::clientValue));

    static {
        // Wathe
        /// VIGILANTE
        INCLUDE.put("wathe:vigilante", List.of(
                Starter("wathe:revolver"))
        );

        // Noelle's Roles
        /// JESTER
        INCLUDE.put("noellesroles:jester", List.of(
                Starter("noellesroles:fake_knife"),
                Starter("noellesroles:fake_revolver"),
                Shop("wathe:lockpick", WatheExtendedServerConfig.LOCKPICK_PRICE::clientValue),
                Shop("noellesroles:delusion_vial", WatheExtendedServerConfig.NOELLESROLES_DELUSION_VIAL_PRICE::clientValue),
                Shop("wathe:firecracker", 5),
                Shop("wathe:note", 5))
        );

        /// AWESOME BINGLUS
        INCLUDE.put("noellesroles:awesome_binglus", List.of(
                Starter("wathe:note"))
        );

        /// BETTER VIGILANTE
        INCLUDE.put("noellesroles:better_vigilante", List.of(
                Starter("wathe:grenade"))
        );

        /// CONDUCTOR
        INCLUDE.put("noellesroles:conductor", List.of(
                Starter("noellesroles:master_key"))
        );

        /// BARTENDER
        INCLUDE.put("noellesroles:bartender", List.of(
                Shop("noellesroles:defense_vial", WatheExtendedServerConfig.NOELLESROLES_DEFENSE_VIAL_PRICE::clientValue)));

        /// NOISEMAKER
        INCLUDE.put("noellesroles:noisemaker", List.of(
                Shop("wathe:firecracker", 75))
        );

        /// TRAPPER
        INCLUDE.put("noellesroles:trapper", List.of(
                Shop("noellesroles:role_mine", WatheExtendedServerConfig.NOELLESROLES_ROLE_MINE_PRICE::clientValue))
        );

        /// MIMIC
        INCLUDE.put("noellesroles:mimic", List.of(
                Starter("noellesroles:fake_knife"),
                Shop("wathe:lockpick", WatheExtendedServerConfig.LOCKPICK_PRICE::clientValue),
                Shop("noellesroles:delusion_vial", WatheExtendedServerConfig.NOELLESROLES_DELUSION_VIAL_PRICE::clientValue),
                Shop("wathe:firecracker", 5),
                Shop("wathe:note", 5))
        );

        /// RECON
        INCLUDE.put("noellesroles:recon", List.of(
                Starter("noellesroles:role_mine"))
        );

        /// EXECUTIONER
        INCLUDE.put("noellesroles:executioner", List.of(
                Shop("wathe:lockpick", WatheExtendedServerConfig.LOCKPICK_PRICE::clientValue),
                Shop("noellesroles:delusion_vial", WatheExtendedServerConfig.NOELLESROLES_DELUSION_VIAL_PRICE::clientValue),
                Shop("wathe:firecracker", 5),
                Shop("wathe:note", 5))
        );

        // Kin's Wathe
        /// HACKER
        INCLUDE.put("kinswathe:hacker", List.of(
                Starter("kinswathe:phone"),
                Shop("kinswathe:icon_weapon_cooldown_refresh", WatheExtendedServerConfig.REFRESH_WEAPON_COOLDOWN_PRICE::clientValue),
                Shop("kinswathe:icon_ability_cooldown_refresh", WatheExtendedServerConfig.REFRESH_ABILITY_COOLDOWN_PRICE::clientValue),
                Shop("kinswathe:icon_potion_effect_refresh", WatheExtendedServerConfig.REFRESH_POTION_EFFECT_PRICE::clientValue))
        );

        /// CLEANER
        INCLUDE.put("kinswathe:cleaner", List.of(
                Starter("kinswathe:sulfuric_acid_barrel"))
        );

        /// COOK
        INCLUDE.put("kinswathe:cook", List.of(
                Shop("kinswathe:pan", WatheExtendedServerConfig.PAN_PRICE::clientValue),
                Shop("minecraft:cooked_beef", 75),
                Shop("minecraft:cooked_chicken", 75),
                Shop("minecraft:cooked_porkchop", 75))
        );

        /// DREAMER
        INCLUDE.put("kinswathe:dreamer", List.of(
                Starter("kinswathe:dream_imprint"))
        );

        /// DRUGMAKER
        INCLUDE.put("kinswathe:drugmaker", List.of(
                Shop("kinswathe:poison_injector", WatheExtendedServerConfig.POISON_INJECTOR_PRICE::clientValue),
                Shop("kinswathe:blowgun", WatheExtendedServerConfig.BLOWGUN_PRICE::clientValue))
        );
        EXCLUDE.put("kinswathe:drugmaker", Set.of(
                "psycho_mode")
        );

        /// HUNTER
        INCLUDE.put("kinswathe:hunter", List.of(
                Shop("kinswathe:hunting_knife", WatheExtendedServerConfig.HUNTING_KNIFE_PRICE::clientValue))
        );
        EXCLUDE.put("kinswathe:hunter", Set.of(
                "knife")
        );

        /// KIDNAPPER
        INCLUDE.put("kinswathe:kidnapper", List.of(
                Shop("kinswathe:knockout_drug", WatheExtendedServerConfig.KNOCKOUT_DRUG_PRICE::clientValue))
        );

        /// LICENSED VILLAIN
        INCLUDE.put("kinswathe:licensed_villain", List.of(
                Starter("wathe:lockpick"),
                Shop("wathe:revolver", WatheExtendedServerConfig.REVOLVER_PRICE::clientValue))
        );

        /// PHYSICIAN
        INCLUDE.put("kinswathe:physician", List.of(
                Starter("kinswathe:medical_kit"),
                Shop("kinswathe:pill", WatheExtendedServerConfig.PILL_PRICE::clientValue))
        );

        /// TECHNICIAN
        INCLUDE.put("kinswathe:technician", List.of(
                Shop("kinswathe:wrench", WatheExtendedServerConfig.WRENCH_PRICE::clientValue),
                Shop("kinswathe:capture_device", WatheExtendedServerConfig.CAPTURE_DEVICE_PRICE::clientValue),
                Shop("kinswathe:icon_power_restoration", WatheExtendedServerConfig.POWER_RESTORATION_PRICE::clientValue))
        );

        // Stupid Express
        /// ARSONIST
        INCLUDE.put("stupid_express:arsonist", List.of(
                Starter("stupid_express:jerry_can"),
                Starter("stupid_express:lighter"))
        );

        /// INITIATE
        INCLUDE.put("stupid_express:initiate", List.of(
                Shop("wathe:knife", 200))
        );

        // Starry Express
        /// MUZZLER
        INCLUDE.put("starexpress:muzzler", List.of(
                Shop("starexpress:tape", WatheExtendedServerConfig.STAREXPRESS_TAPE_PRICE::clientValue))
        );
    }

    private GuidebookEntryItems() {
    }

    public static List<RoleItem> getItemsForRole(String roleId, boolean isKillerSided) {
        List<RoleItem> items = new ArrayList<>();
        for (Entry entry : INCLUDE.getOrDefault(roleId, List.of())) {
            items.add(entry.resolve());
        }

        if (isKillerSided) {
            Set<String> skipped = new HashSet<>(EXCLUDE.getOrDefault(roleId, Set.of()));
            items.forEach(item -> skipped.add(item.icon()));

            for (Entry entry : DEFAULTS) {
                RoleItem item = entry.resolve();
                if (skipped.add(item.icon())) items.add(item);
            }
        }
        return List.copyOf(items);
    }

    public static boolean Entries(String roleId) {
        return INCLUDE.containsKey(roleId);
    }

    /**
     * Available shop item with the configured price
     */
    private static Entry Shop(String itemId, IntSupplier price) {
        return new Entry(itemId, price);
    }

    /**
     * Available shop item with a fixed price
     */
    private static Entry Shop(String itemId, int price) {
        return new Entry(itemId, () -> price);
    }

    /**
     * Starter item that is given to the player at the start of the game
     */
    private static Entry Starter(String itemId) {
        return Shop(itemId, 0);
    }

    private static String prettyName(String raw) {
        String pretty = Arrays.stream(raw.split("[_\\-]"))
                .filter(part -> !part.isEmpty())
                .map(part -> Character.toUpperCase(part.charAt(0)) + part.substring(1))
                .collect(Collectors.joining(" "));
        return pretty.isEmpty() ? raw : pretty;
    }

    private record Entry(String itemId, IntSupplier price) {
        RoleItem resolve() {
            Identifier id = Identifier.of(itemId);
            ItemStack stack = Registries.ITEM.getOrEmpty(id)
                    .map(Item::getDefaultStack)
                    .orElse(ItemStack.EMPTY);
            return new RoleItem(id.getPath(), id.toTranslationKey("item"), price.getAsInt(), stack);
        }
    }

    public record RoleItem(String icon, String name, int price, ItemStack stack) {

        public Text toText() {
            MutableText line = Text.literal("");

            if (!stack.isEmpty()) {
                line.append(IconRenderer.compactItem(stack));
                line.append(plain(" "));
            }

            line.append(plain("§l" + displayName() + "§r"));

            if (price > 0) {
                line.append(plain(" §6" + price));
                line.append(IconRenderer.Glyph("coin"));
            }

            return line;
        }

        public String descString() {
            String key = "gui.watheextended.guidebook.item." + icon + ".desc";
            String value = Text.translatable(key).getString();
            return value.equals(key) || value.isBlank() ? null : value;
        }

        private String displayName() {
            String text = Text.translatable(name).getString();
            if (!text.equals(name)) return text;
            return prettyName(name.substring(name.lastIndexOf('.') + 1));
        }

        private static MutableText plain(String text) {
            return Text.literal(text).styled(style -> style.withFont(null));
        }
    }
}
