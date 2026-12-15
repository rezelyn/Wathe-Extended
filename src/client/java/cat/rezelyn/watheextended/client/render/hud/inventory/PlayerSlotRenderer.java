package cat.rezelyn.watheextended.client.render.hud.inventory;

import cat.rezelyn.watheextended.api.AssignedRole;
import cat.rezelyn.watheextended.client.mixin.hud.DrawContextAccessor;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;

/**
 * Draws tinted textures for player-picker slots and navigation.
 */
public final class PlayerSlotRenderer {

    private static final Identifier SLOT = Identifier.of("watheextended", "textures/gui/sprites/shop_slot_greyscale.png");

    private PlayerSlotRenderer() {
    }

    public static void drawRoleSlot(DrawContext context, int x, int y, int width, int height) {
        var player = MinecraftClient.getInstance().player;
        var role = AssignedRole.getRole(player);
        drawTintedSlot(context, x, y, width, height, role == null ? 0xFFFFFF : role.color());
    }

    public static void drawTintedSlot(DrawContext context, int x, int y, int width, int height, int color) {
        drawTintedTexture(context, SLOT, x, y, width, height, color);
    }

    public static void drawTintedTexture(DrawContext context, Identifier texture, int x, int y, int width, int height, int color) {
        float r = ((color >> 16) & 0xFF) / 255.0F;
        float g = ((color >> 8) & 0xFF) / 255.0F;
        float b = (color & 0xFF) / 255.0F;

        ((DrawContextAccessor) (Object) context).watheextended$drawTintedQuad(
                texture,
                x, x + width,
                y, y + height,
                0, 0.0F, 1.0F, 0.0F, 1.0F,
                r, g, b, 1.0F);
    }
}
