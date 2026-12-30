package cat.rezelyn.watheextended.game.utils;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.UseAction;
import org.jetbrains.annotations.Nullable;

public enum ServingType {

    FOOD("food"), DRINK("drink");
    private static final String KEY = "watheextended:serving_type";

    private final String id;
    private final NbtCompound marker = new NbtCompound();

    ServingType(String id) {
        this.id = id;
        marker.putString(KEY, id);
    }

    public static ServingType forPlate(boolean drink) {
        return drink ? DRINK : FOOD;
    }

    public void mark(ItemStack stack) {
        NbtComponent.set(DataComponentTypes.CUSTOM_DATA, stack, data -> data.putString(KEY, id));
    }

    @Nullable
    private static ServingType of(ItemStack stack) {
        if (stack.isEmpty()) {
            return null;
        }

        NbtComponent data = stack.get(DataComponentTypes.CUSTOM_DATA);
        if (data != null) {
            if (data.matches(DRINK.marker)) {
                return DRINK;
            }
            if (data.matches(FOOD.marker)) {
                return FOOD;
            }
        }

        if (stack.getUseAction() == UseAction.DRINK) { // Wathe cocktails also have the "FOOD" component
            return DRINK;
        }

        return stack.contains(DataComponentTypes.FOOD) ? FOOD : null;
    }

    public boolean isCarriedBy(PlayerEntity player) {
        if (of(player.currentScreenHandler.getCursorStack()) == this) {
            return true;
        }

        for (int slot = 0; slot < player.getInventory().size(); slot++) {
            if (of(player.getInventory().getStack(slot)) == this) {
                return true;
            }
        }

        return false;
    }

    public static boolean wouldExceedLimit(PlayerEntity player, ItemStack incoming) {
        ServingType type = of(incoming);
        return type != null && type.isCarriedBy(player);
    }

}
