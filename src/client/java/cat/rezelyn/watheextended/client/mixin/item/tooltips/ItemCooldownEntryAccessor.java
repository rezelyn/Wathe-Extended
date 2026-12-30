package cat.rezelyn.watheextended.client.mixin.item.tooltips;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(targets = "net.minecraft.entity.player.ItemCooldownManager$Entry")
public interface ItemCooldownEntryAccessor {

    @Accessor("startTick")
    int watheextended$getStartTick();

    @Accessor("endTick")
    int watheextended$getEndTick();
}
