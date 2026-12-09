package cat.rezelyn.watheextended.client.render.icon;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.texture.MissingSprite;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.text.HoverEvent;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.HashMap;
import java.util.Map;

public final class IconRenderer {
    private static final Identifier FONT = Identifier.of("watheextended", "inline_icons");

    private static final int DEFAULT = 16;
    private static final char ICON_8 = '\uE001', ICON_12 = '\uE002', ICON_16 = '\uE003';
    private static final char ITEM_8 = '\uE004', ITEM_12 = '\uE005', ITEM_16 = '\uE006';

    private static final Map<String, IconRenderer> ITEMS = new HashMap<>();
    private static final Identifier ENABLED = Identifier.of("watheextended", "textures/gui/guidebook/sprites/enabled.png");
    private static final Identifier DISABLED = Identifier.of("watheextended", "textures/gui/guidebook/sprites/disabled.png");

    private final ItemStack stack;
    private final Identifier spriteId;
    private final int size;

    private IconRenderer(ItemStack stack, Identifier spriteId, int size) {
        this.stack = stack;
        this.spriteId = spriteId;
        this.size = size;
    }

    public static IconRenderer Item(Identifier id) {
        return Item(Registries.ITEM.getOrEmpty(id).map(Item::getDefaultStack).orElse(ItemStack.EMPTY));
    }

    public static IconRenderer Item(ItemStack stack) {
        return new IconRenderer(stack.copy(), null, DEFAULT);
    }

    public static IconRenderer sprite(Identifier id) {
        return sprite(id, DEFAULT);
    }

    public static IconRenderer sprite(Identifier id, int size) {
        return new IconRenderer(ItemStack.EMPTY, id, size);
    }

    public int size() {
        return size;
    }

    public boolean isAvailable() {
        if (spriteId == null) {
            return !stack.isEmpty();
        }

        var sprite = MinecraftClient.getInstance().getGuiAtlasManager().getSprite(spriteId);
        return !sprite.getContents().getId().equals(MissingSprite.getMissingSpriteId());
    }

    public void draw(DrawContext context, int x, int y) {
        if (!isAvailable()) {
            return;
        }

        if (spriteId == null) {
            drawItem(context, stack, x, y, DEFAULT);
        } else {
            context.drawGuiTexture(spriteId, x, y, size, size);
        }
    }

    public static void drawTexture(DrawContext context, Identifier texture, int x, int y, int width, int height) {
        context.drawTexture(texture, x, y, 0, 0, width, height, width, height);
    }

    public static void drawItem(DrawContext context, ItemStack stack, int x, int y, int size) {
        if (size == DEFAULT) {
            context.drawItem(stack, x, y);
            return;
        }

        if (size <= 0 || stack.isEmpty()) return;

        var matrices = context.getMatrices();
        matrices.push();

        try {
            matrices.translate(x, y, 0);
            float scale = (float) size / DEFAULT;
            matrices.scale(scale, scale, 1);
            context.drawItem(stack, 0, 0);
        } finally {
            matrices.pop();
        }
    }

    public static Text resolve(String name, String defaultItemNamespace) {
        if ("enabled".equals(name) || "disabled".equals(name)) return Bool("enabled".equals(name));

        Identifier id = Identifier.tryParse(name.contains(":") ? name : defaultItemNamespace + ":" + name);
        if (id == null) return Glyph(name);

        return Registries.ITEM.getOrEmpty(id).map(item -> compactItem(item.getDefaultStack())).orElseGet(() -> Glyph(name));
    }

    public static Text Glyph(String name) {
        return IconGlyphs.get(name);
    }

    public static Text Item(String id, Text label) {
        IconRenderer icon = ITEMS.computeIfAbsent(id, key -> IconRenderer.Item(Identifier.of(key)));
        if (!icon.isAvailable()) {
            return label;
        }

        return Text.empty().append(marker(ITEM_16, id)).append(" ").append(label);
    }

    public static Text compactItem(ItemStack stack) {
        if (stack.isEmpty()) return Text.empty();
        var hover = new HoverEvent(HoverEvent.Action.SHOW_ITEM, new HoverEvent.ItemStackContent(stack));
        return Text.literal(String.valueOf(ITEM_12)).setStyle(Style.EMPTY.withFont(FONT).withHoverEvent(hover).withBold(false));
    }

    public static Text Bool(boolean enabled) {
        var client = MinecraftClient.getInstance();
        if (client.getResourceManager().getResource(enabled ? ENABLED : DISABLED).isEmpty()) {
            return Text.translatable(enabled ? "options.on" : "options.off");
        }

        return marker(statusMarker(client.textRenderer.fontHeight), enabled ? "on" : "off");
    }

    private static char statusMarker(int height) {
        if (height >= 16) return ICON_16;
        if (height >= 12) return ICON_12;
        return ICON_8;
    }

    /**
     * Size the leading status icon before OreLib trims the title.
     */
    public static Text fitHeader(Text title, int availableHeight) {
        var spans = title.getSiblings();
        if (spans.isEmpty()) return title;

        Style style = spans.getFirst().getStyle();
        if (!FONT.equals(style.getFont())) return title;

        String state = style.getInsertion();
        if (!"on".equals(state) && !"off".equals(state)) return title;

        char code = statusMarker(availableHeight);
        var fitted = title.copy();
        fitted.getSiblings().set(0, marker(code, state));
        return fitted;
    }

    private static Text marker(char codePoint, String id) {
        return Text.literal(String.valueOf(codePoint)).setStyle(Style.EMPTY.withFont(FONT).withInsertion(id).withBold(false));
    }

    public static void drawInline(DrawContext context, TextRenderer renderer, OrderedText line, int x, int y) {
        if (line.accept((index, style, code) -> !FONT.equals(style.getFont()))) {
            return;
        }

        float[] offset = {0};

        line.accept((index, style, code) -> {
            if (FONT.equals(style.getFont())) {
                int left = x + Math.round(offset[0]);

                if (code == ITEM_16) {
                    IconRenderer icon = ITEMS.get(style.getInsertion());
                    if (icon != null) icon.draw(context, left, y + (8 - icon.size()) / 2);

                } else if (code == ITEM_12 && style.getHoverEvent() != null) {
                    var item = style.getHoverEvent().getValue(HoverEvent.Action.SHOW_ITEM);
                    if (item != null) drawItem(context, item.asStack(), left, y - 2, 12);

                } else {
                    int size = switch (code) {
                        case ICON_8 -> 8;
                        case ICON_12 -> 12;
                        case ICON_16 -> 16;
                        default -> 0;
                    };
                    if (size > 0) drawStatus(context, "on".equals(style.getInsertion()), left, y, size);
                }
            }

            offset[0] += renderer.getTextHandler().getWidth(OrderedText.styled(code, style));

            return true;
        });
    }

    private static void drawStatus(DrawContext context, boolean enabled, int x, int y, int width) {
        int sourceWidth = 12;
        int sourceHeight = enabled ? 11 : 12;
        int height = Math.round((float) width * sourceHeight / sourceWidth);
        context.drawTexture(enabled ? ENABLED : DISABLED, x, y + (8 - height) / 2, width, height, 0f, 0f, sourceWidth, sourceHeight, sourceWidth, sourceHeight);
    }
}
