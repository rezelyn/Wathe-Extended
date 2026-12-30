package cat.rezelyn.watheextended.client.mixin.item.tooltips;

import net.minecraft.entity.player.ItemCooldownManager;
import net.minecraft.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Map;

@Mixin(ItemCooldownManager.class)
public interface ItemCooldownManagerAccessor {

    @Accessor("tick")
    int watheextended$getTick();

    @Accessor("entries")
    Map<Item, ItemCooldownEntryAccessor> watheextended$getCooldownEntries();
}
