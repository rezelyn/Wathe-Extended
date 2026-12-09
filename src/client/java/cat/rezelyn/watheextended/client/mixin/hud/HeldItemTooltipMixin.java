package cat.rezelyn.watheextended.client.mixin.hud;

import cat.rezelyn.watheextended.client.WatheExtendedClientConfig;
import cat.rezelyn.watheextended.network.ServerNetworking.isLoaded;
import cat.rezelyn.watheextended.api.GameStatus;
import dev.doctor4t.wathe.index.WatheItems;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Mixin(InGameHud.class)
public class HeldItemTooltipMixin {

    private static final Set<Item> DENYLIST = Set.of(WatheItems.LETTER);

    @Shadow
    @Final
    private MinecraftClient client;
    @Shadow
    private int heldItemTooltipFade;
    @Shadow
    private ItemStack currentStack;

    @ModifyConstant(method = "tick()V", constant = @Constant(doubleValue = 40.0D), require = 1)
    private double watheExtended$heldItemDisplayTicks(double vanillaTicks) {
        return 300.0D;
    }

    @Inject(method = "renderHeldItemTooltip", at = @At("HEAD"), cancellable = true)
    private void watheExtended$renderItemNameAndLore(DrawContext context, CallbackInfo ci) {
        if (this.heldItemTooltipFade <= 0
                || this.client.player == null
                || this.currentStack == null
                || this.currentStack.isEmpty()) {
            return;
        }

        if (DENYLIST.contains(this.currentStack.getItem())) {
            return;
        }

        List<Text> tooltip = this.currentStack.getTooltip(Item.TooltipContext.DEFAULT, this.client.player, TooltipType.BASIC);
        if (tooltip.isEmpty()) return;

        ci.cancel();

        int first = 1;
        Text cooldown = null;
        for (int line = first; line < tooltip.size(); line++) {
            Text text = tooltip.get(line);
            if (text.getStyle().getColor() != null && text.getStyle().getColor().getRgb() == 0xC90000) {
                cooldown = text;
                break;
            }
        }

        List<Text> lines = new ArrayList<>();
        lines.add(tooltip.getFirst());

        if (cooldown != null) {
            lines.add(Text.literal(cooldown.getString()).setStyle(cooldown.getStyle().withItalic(false)));
        } else {
            for (int line = first; line < tooltip.size() && lines.size() < 3; line++) {
                Text text = tooltip.get(line);
                if (text.getString().isEmpty()) continue;
                lines.add(Text.literal(text.getString()).setStyle(text.getStyle().withItalic(false)));
            }
        }

        TextRenderer textRenderer = this.client.textRenderer;
        int height = textRenderer.fontHeight + 2;
        int alpha = Math.min(this.heldItemTooltipFade, 10) * 255 / 10;

        int scaledWidth = context.getScaledWindowWidth();
        int scaledHeight = context.getScaledWindowHeight();

        boolean staminaBarActive = isLoaded.KinsWathe
                        && WatheExtendedClientConfig.STAMINA_BAR.get()
                        && GameStatus.isActive(this.client.world)
                        && this.client.interactionManager != null
                        && (this.client.interactionManager.getCurrentGameMode()
                        == net.minecraft.world.GameMode.SURVIVAL
                        || this.client.interactionManager.getCurrentGameMode()
                        == net.minecraft.world.GameMode.ADVENTURE);

        int blockBottom = scaledHeight - 22 - 4 - (staminaBarActive ? 14 : 0);
        int blockTop = blockBottom - (lines.size() * height) + 2;

        for (int line = 0; line < lines.size(); line++) {
            Text text = lines.get(line);
            int textWidth = textRenderer.getWidth(text);
            int leftX = (scaledWidth - textWidth) / 2;
            int leftY = blockTop + (line * height);

            int rgb = (line == 0)
                    ? 0xFFFFFF
                    : (text.getStyle().getColor() != null
                    ? text.getStyle().getColor().getRgb()
                    : 0xFFFFFF);
            int color = (alpha << 24) | (rgb & 0xFFFFFF);

            context.drawTextWithShadow(textRenderer, text, leftX, leftY, color);
        }
    }
}
