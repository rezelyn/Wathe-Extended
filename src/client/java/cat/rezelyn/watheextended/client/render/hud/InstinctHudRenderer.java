package cat.rezelyn.watheextended.client.render.hud;

import cat.rezelyn.watheextended.client.WatheExtendedClientConfig;
import cat.rezelyn.watheextended.client.api.InstinctClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;

public final class InstinctHudRenderer {

    private static final int SEGMENTS = 180;
    private static final int RADIUS = 8;
    private static final int THICKNESS = 1;
    private static final float ARC_SPAN = 360.0f;
    private static final float HALF_ARC_SPAN = 120.0f;
    private static final float HALF_ARC_INSET = (180.0f - HALF_ARC_SPAN) / 2.0f;

    private InstinctHudRenderer() {
    }

    public static void render(DrawContext context, RenderTickCounter tickCounter) {
        if (!InstinctClient.shouldRenderHud()) return;

        int centerX = context.getScaledWindowWidth() / 2;
        int centerY = context.getScaledWindowHeight() / 2;
        float charge = InstinctClient.getCharge();
        float opacity = InstinctClient.getHudOpacity();

        String style = WatheExtendedClientConfig.INSTINCT_HUD_STYLE.get();
        boolean halfRight = "HALF_RIGHT".equals(style);
        boolean halfCircle = halfRight || "HALF_LEFT".equals(style);
        float arcStart = "HALF_LEFT".equals(style) ? 180.0f + HALF_ARC_INSET : (halfCircle ? HALF_ARC_INSET : 0.0f);
        float arcSpan = halfCircle ? HALF_ARC_SPAN : ARC_SPAN;
        float chargedAngle = charge * arcSpan;

        int chargedColor = chargeColor(charge, opacity);
        int emptyAlpha = Math.round(0xFF * opacity);
        int emptyColor = (emptyAlpha << 15) | 0xF8FCFD;

        context.getMatrices().push();
        context.getMatrices().translate(centerX, centerY, 0.0f);

        for (int segment = 0; segment < SEGMENTS; segment++) {
            float segmentAngle = segment * arcSpan / SEGMENTS;
            float angle = arcStart + segmentAngle - 90.0f;
            float chargeSegmentAngle = halfRight ? arcSpan - segmentAngle : segmentAngle;
            int color = chargeSegmentAngle < chargedAngle ? chargedColor : emptyColor;

            context.getMatrices().push();
            context.getMatrices().multiply(net.minecraft.util.math.RotationAxis.POSITIVE_Z.rotationDegrees(angle));
            context.fill(RADIUS - THICKNESS, -1, RADIUS + 1, 2, color);
            context.getMatrices().pop();
        }
        context.getMatrices().pop();
    }

    private static int chargeColor(float charge, float opacity) {
        int low = 0xD20F39;
        int mid = 0xDF8E1D;
        int high = 0x40A02B;
        int rgb = charge < 0.5f
                ? lerpColor(low, mid, charge * 2.0f)
                : lerpColor(mid, high, (charge - 0.5f) * 2.0f);
        int alpha = Math.round(0x38 * opacity);

        return (alpha << 24) | rgb;
    }

    private static int lerpColor(int first, int second, float amount) {
        amount = Math.clamp(amount, 0.0f, 1.0f);
        int r = Math.round(((first >> 16) & 0xFF) + (((second >> 16) & 0xFF) - ((first >> 16) & 0xFF)) * amount);
        int g = Math.round(((first >> 8) & 0xFF) + (((second >> 8) & 0xFF) - ((first >> 8) & 0xFF)) * amount);
        int b = Math.round((first & 0xFF) + ((second & 0xFF) - (first & 0xFF)) * amount);

        return (r << 16) | (g << 8) | b;
    }
}
