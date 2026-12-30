package cat.rezelyn.watheextended.client.mixin.compat.stupidexpress;

import cat.rezelyn.watheextended.client.render.hud.AddonItemTooltips;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.item.Item;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import pro.fazeclan.river.stupid_express.client.StupidExpressClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

@Mixin(StupidExpressClient.class)
public abstract class ItemTooltipsMixin {

    @WrapOperation(method = "lambda$onInitializeClient$0", at = @At(
            value = "INVOKE",
            target = "Ldev/doctor4t/ratatouille/util/TextUtils;getTooltipForItem(Lnet/minecraft/item/Item;Lnet/minecraft/text/Style;)Ljava/util/List;"),
            require = 2
    )

    private static List<Text> watheextended$itemDescription(Item item, Style style, Operation<List<Text>> original) {
        List<Text> replacement = AddonItemTooltips.description(item, style);
        return replacement != null ? replacement : original.call(item, style);
    }
}
