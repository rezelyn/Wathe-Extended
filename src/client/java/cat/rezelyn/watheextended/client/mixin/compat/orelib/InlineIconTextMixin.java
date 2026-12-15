package cat.rezelyn.watheextended.client.mixin.compat.orelib;

import cat.rezelyn.orelib.client.screen.OreConfigScreen;
import cat.rezelyn.watheextended.client.render.icon.IconRenderer;
import cat.rezelyn.watheextended.client.screen.GuidebookScreen;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.OrderedText;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(DrawContext.class)
public abstract class InlineIconTextMixin {

    @Inject(method = "drawText(Lnet/minecraft/client/font/TextRenderer;Lnet/minecraft/text/OrderedText;IIIZ)I", at = @At("HEAD"))
    private void watheextended$drawInlineIcons(TextRenderer renderer,
                                               OrderedText line,
                                               int x,
                                               int y,
                                               int color,
                                               boolean shadow,
                                               CallbackInfoReturnable<Integer> cir) {
        var screen = MinecraftClient.getInstance().currentScreen;
        if (screen instanceof OreConfigScreen || screen instanceof GuidebookScreen) {
            IconRenderer.drawInline((DrawContext) (Object) this, renderer, line, x, y);
        }
    }
}
