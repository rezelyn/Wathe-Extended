package cat.rezelyn.watheextended.index;

import cat.rezelyn.watheextended.WatheExtended;
import cat.rezelyn.watheextended.item.*;
import dev.doctor4t.wathe.item.CocktailItem;
import net.minecraft.component.type.FoodComponents;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Rarity;
import cat.rezelyn.watheextended.network.ServerNetworking.isLoaded;

import static cat.rezelyn.watheextended.WatheExtended.LOGGER;

public class WatheExtendedItems {

    public static final Item.Settings COCKTAIL = new Item.Settings().maxCount(1).food(FoodComponents.HONEY_BOTTLE);
    public static final Item.Settings CREATIVE = (new Item.Settings().maxCount(1).rarity(Rarity.EPIC));

    // Creative Items
    public static final Item GUIDEBOOK = register("guidebook", new GuidebookItem(CREATIVE));
    public static final Item TELEPORT_TO_READY_AREA = register("teleport_to_ready_area", new TeleportToReadyAreaItem(CREATIVE));
    public static final Item TELEPORT_TO_SCENERY = register("teleport_to_scenery", new TeleportToSceneryItem(CREATIVE));
    public static final Item ADD_PLAYERS = register("add_players", new AddPlayersItem(CREATIVE));
    public static final Item REMOVE_PLAYERS = register("remove_players", new RemovePlayersItem(CREATIVE));
    public static final Item COPY_POSITION = register("copy_position", new CopyPositionItem(CREATIVE));

    // Cocktails
    public static final Item ACE_COCKTAIL = register("ace_cocktail", new CocktailItem(COCKTAIL));
    public static final Item INTERSEX_COCKTAIL = register("intersex_cocktail", new CocktailItem(COCKTAIL));

    private static <T extends Item> T register(String id, T item) {
        return Registry.register(Registries.ITEM, WatheExtended.id(id), item);
    }

    public static void initialize() {
        LOGGER.info("Items registered!");
    }
}
