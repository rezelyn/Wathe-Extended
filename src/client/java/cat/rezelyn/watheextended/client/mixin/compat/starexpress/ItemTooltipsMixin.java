package cat.rezelyn.watheextended.client.mixin.compat.starexpress;

import cat.rezelyn.watheextended.client.render.hud.AddonItemTooltips;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableTextContent;
import org.aussiebox.starexpress.item.custom.TapeItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

@Mixin(TapeItem.class)
public abstract class ItemTooltipsMixin {

    @WrapOperation(method = "appendTooltip", at = @At(
            value = "INVOKE",
            target = "Ljava/util/List;add(Ljava/lang/Object;)Z",
            remap = false)
    )

    private boolean watheextended$replaceTapeDescription(List<Text> lines,
                                                         Object value,
                                                         Operation<Boolean> original,
                                                         @Local(argsOnly = true) ItemStack stack,
                                                         @Share("tapeDescriptionReplaced") LocalBooleanRef replaced) {
        if (value instanceof Text text && text.getContent() instanceof TranslatableTextContent content) {
            switch (content.getKey()) {

                case "item.starexpress.tape.tooltip.1" -> {
                    var description = AddonItemTooltips.description(stack.getItem(), text.getStyle());
                    if (description != null) {
                        replaced.set(true);
                        return lines.addAll(description);
                    }
                }

                case "item.starexpress.tape.tooltip.2", "item.starexpress.tape.tooltip.3" -> {
                    if (replaced.get()) return false;
                }
            }
        }
        return original.call(lines, value);
    }
}
