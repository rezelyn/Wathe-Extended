package cat.rezelyn.watheextended.mixin.game.player;

import cat.rezelyn.watheextended.api.RealTimeCooldown;
import net.minecraft.entity.player.ItemCooldownManager;
import net.minecraft.item.Item;
import net.minecraft.server.network.ServerItemCooldownManager;
import net.minecraft.util.Util;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.HashMap;
import java.util.Map;

@Mixin(ServerItemCooldownManager.class)
public abstract class RealTimeCooldownMixin extends ItemCooldownManager implements RealTimeCooldown {

    @Unique private final Map<Item, Long> watheextended$endTimes = new HashMap<>();

    @Inject(method = "onCooldownUpdate(Lnet/minecraft/item/Item;I)V", at = @At("HEAD"))
    private void watheextended$rememberEndTime(Item item, int duration, CallbackInfo ci) {
        this.watheextended$endTimes.put(item, Util.getMeasuringTimeMs() + duration * 50L);
    }

    @Inject(method = "onCooldownUpdate(Lnet/minecraft/item/Item;)V", at = @At("HEAD"))
    private void watheextended$forgetEndTime(Item item, CallbackInfo ci) {
        this.watheextended$endTimes.remove(item);
    }

    @Override
    public boolean watheextended$isCoolingDown(Item item, long leeway) {
        if (!this.isCoolingDown(item)) return false;

        Long endTime = this.watheextended$endTimes.get(item);
        return endTime == null || Util.getMeasuringTimeMs() < endTime - leeway;
    }
}
