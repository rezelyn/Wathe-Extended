package cat.rezelyn.watheextended.client.mixin.game.modifiers.guesser;

import cat.rezelyn.watheextended.client.render.hud.inventory.PlayerSlotRenderer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;
import org.agmas.noellesroles.Noellesroles;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Environment(EnvType.CLIENT)
@Mixin(targets = "org.agmas.noellesroles.client.ui.guesser.GuesserPlayerWidget", remap = false)
public abstract class GuesserSlotTextureMixin {
    
    @Redirect(method = "renderWidget", at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/DrawContext;drawGuiTexture(Lnet/minecraft/util/Identifier;IIII)V")
    )

    private void watheextended$overrideGuesserSlotTexture(DrawContext context, Identifier texture, int x, int y, int width, int height) {
        PlayerSlotRenderer.drawTintedSlot(context, x, y, width, height, Noellesroles.GUESSER.color());
    }
}
