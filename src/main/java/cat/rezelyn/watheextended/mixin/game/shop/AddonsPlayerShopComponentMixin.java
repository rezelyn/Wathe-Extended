package cat.rezelyn.watheextended.mixin.game.shop;

import cat.rezelyn.watheextended.WatheExtendedServerConfig;
import dev.doctor4t.wathe.index.WatheItems;
import dev.doctor4t.wathe.util.ShopEntry;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Pseudo
@Mixin(targets = "org.BsXinQin.kinswathe.KinsWatheShops", remap = false)
public class AddonsPlayerShopComponentMixin {

    @Inject(
            method = "getItemPrice(Ljava/lang/String;I)I",
            at = @At("HEAD"),
            cancellable = true,
            require = 0
    )

    private static void watheextended$overrideItemPrice(String key, int defaultValue, CallbackInfoReturnable<Integer> cir) {
        Integer override = switch (key) {
            case "KNIFE" -> WatheExtendedServerConfig.HUNTING_KNIFE_PRICE.serverValue();
            case "REVOLVER" -> WatheExtendedServerConfig.REVOLVER_PRICE.serverValue();
            case "GRENADE" -> WatheExtendedServerConfig.GRENADE_PRICE.serverValue();
            case "PSYCHO_MODE" -> WatheExtendedServerConfig.PSYCHO_MODE_PRICE.serverValue();
            case "POISON_VIAL" -> WatheExtendedServerConfig.POISON_VIAL_PRICE.serverValue();
            case "SCORPION" -> WatheExtendedServerConfig.SCORPION_PRICE.serverValue();
            case "FIRECRACKER" -> WatheExtendedServerConfig.FIRECRACKER_PRICE.serverValue();
            case "LOCKPICK" -> WatheExtendedServerConfig.LOCKPICK_PRICE.serverValue();
            case "CROWBAR" -> WatheExtendedServerConfig.CROWBAR_PRICE.serverValue();
            case "BODY_BAG" -> WatheExtendedServerConfig.BODY_BAG_PRICE.serverValue();
            case "BLACKOUT" -> WatheExtendedServerConfig.BLACKOUT_PRICE.serverValue();

            default -> null;
        };
        if (override != null) cir.setReturnValue(override);
    }

    @Inject(method = "getHunterShop(Lnet/minecraft/world/World;)Ljava/util/List;",
            at = @At("RETURN"),
            require = 0
    )

    private static void watheextended$removeKnifeFromHunterShop(World world, CallbackInfoReturnable<List<ShopEntry>> cir) {
        List<ShopEntry> entries = cir.getReturnValue();
        if (entries != null) entries.removeIf(entry -> entry.stack().isOf(WatheItems.KNIFE));
    }
}
