package cat.rezelyn.watheextended.client.render.hud;

import cat.rezelyn.watheextended.client.utils.PronounsCache;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.text.Text;

import java.lang.reflect.Method;
import java.util.List;
import java.util.UUID;

public final class VoiceGroupLabelsRenderer {

    private static final float DEFAULT_GROUP_HUD_ICON_SCALE = 2.0f;
    private static final float ICON_SIZE = 16.0f;
    private static final float ICON_LABEL_OFFSET = 8.0f;
    private static final float ICON_STEP = 11.0f;
    private static final float LABEL_GAP = 3.0f;
    private static final float USERNAME_SCALE = 0.9f;
    private static final float PRONOUN_SCALE = 0.8f;
    private static final float LABEL_Y_OFFSET = -2.5f;

    private VoiceGroupLabelsRenderer() {
    }

    public static void render(DrawContext context,
                              List<?> groupMembers,
                              int originX,
                              int originY,
                              float iconScale,
                              boolean vertical) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.textRenderer == null || client.getNetworkHandler() == null || iconScale <= 0.0f) return;

        for (int index = 0; index < groupMembers.size(); index++) {
            UUID uuid = getUuid(groupMembers.get(index));
            if (uuid == null) continue;

            PlayerListEntry entry = client.getNetworkHandler().getPlayerListEntry(uuid);
            if (entry == null) continue;

            String username = entry.getProfile().getName();
            if (username == null || username.isBlank()) continue;

            Text displayName = entry.getDisplayName();
            if (displayName == null) displayName = Text.literal(username);

            String pronouns = PronounsCache.get(uuid);
            if (pronouns != null) pronouns = pronouns.strip();
            boolean hasPronouns = pronouns != null && !pronouns.isEmpty();

            float iconX = originX + (vertical ? 0.0f : index * ICON_STEP * iconScale);
            float iconY = originY + (vertical ? index * ICON_STEP * iconScale : 0.0f);
            float labelX = iconX + (ICON_LABEL_OFFSET + LABEL_GAP) * iconScale;
            float textBlockHeight = hasPronouns ? 9.0f + 1.0f + 9.0f * PRONOUN_SCALE : 9.0f;
            float labelScale = USERNAME_SCALE * iconScale / DEFAULT_GROUP_HUD_ICON_SCALE;
            float labelY = iconY + (ICON_SIZE * iconScale - textBlockHeight * labelScale) / 2.0f + LABEL_Y_OFFSET * iconScale;

            context.getMatrices().push();
            context.getMatrices().translate(labelX, labelY, 0.0f);
            context.getMatrices().scale(labelScale, labelScale, 1.0f);
            context.drawText(client.textRenderer, displayName, 0, 0, 0xFFFFFFFF, true);

            if (hasPronouns) {
                context.getMatrices().push();
                context.getMatrices().translate(0.0f, 10.0f, 0.0f);
                context.getMatrices().scale(PRONOUN_SCALE, PRONOUN_SCALE, 1.0f);
                context.drawText(client.textRenderer, Text.literal(pronouns), 0, 0, 0xFFAAAAAA, true);
                context.getMatrices().pop();
            }

            context.getMatrices().pop();
        }
    }

    private static UUID getUuid(Object playerState) {
        if (playerState == null) return null;

        try {
            Method method = playerState.getClass().getMethod("getUuid");
            Object value = method.invoke(playerState);
            return value instanceof UUID uuid ? uuid : null;
        } catch (ReflectiveOperationException ignored) {
            return null;
        }
    }
}
