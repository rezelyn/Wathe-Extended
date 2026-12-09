package cat.rezelyn.watheextended.client.screen;

import cat.rezelyn.watheextended.api.GameStatus;
import cat.rezelyn.watheextended.client.render.icon.IconRenderer;
import cat.rezelyn.watheextended.client.screen.guidebook.GuidebookEntry;
import cat.rezelyn.watheextended.client.screen.guidebook.GuidebookEntryBuilder;
import cat.rezelyn.watheextended.client.screen.guidebook.GuidebookEntrySource;
import cat.rezelyn.watheextended.client.screen.guidebook.GuidebookPageContent;
import cat.rezelyn.watheextended.network.payload.GuidebookSoundPayload;
import dev.doctor4t.wathe.api.Role;
import dev.doctor4t.wathe.cca.GameWorldComponent;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

// @todo: "optimize" (nuke the hell of) this monstrosity
public class GuidebookScreen extends Screen {

    // layout
    static final int BOOK_WIDTH = 371;
    static final int BOOK_HEIGHT = 240;
    static final int LINE_HEIGHT = 12;
    static final int CONTENT_PAD = 6;

    // textures
    private static final Identifier NAV_PREV = Identifier.of("watheextended", "textures/gui/guidebook/sprites/previous.png");
    private static final Identifier NAV_PREV_DISABLED = Identifier.of("watheextended", "textures/gui/guidebook/sprites/previous_disabled.png");
    private static final Identifier NAV_PREV_HOVERED = Identifier.of("watheextended", "textures/gui/guidebook/sprites/previous_hovered.png");
    private static final Identifier NAV_NEXT = Identifier.of("watheextended", "textures/gui/guidebook/sprites/next.png");
    private static final Identifier NAV_NEXT_DISABLED = Identifier.of("watheextended", "textures/gui/guidebook/sprites/next_disabled.png");
    private static final Identifier NAV_NEXT_HOVERED = Identifier.of("watheextended", "textures/gui/guidebook/sprites/next_hovered.png");
    private static final Identifier TAB_SELECTED = Identifier.of("watheextended", "textures/gui/guidebook/tab_selected.png");
    private static final Identifier TAB_UNSELECTED = Identifier.of("watheextended", "textures/gui/guidebook/tab_unselected.png");
    private static final Identifier FILTER_ICON_ON = Identifier.of("watheextended", "textures/gui/guidebook/sprites/enabled.png");
    private static final Identifier FILTER_ICON_OFF = Identifier.of("watheextended", "textures/gui/guidebook/sprites/disabled.png");
    private static final Identifier CLOSE_BTN = Identifier.of("watheextended", "textures/gui/guidebook/close.png");
    private static final Identifier CLOSE_BTN_HOVERED = Identifier.of("watheextended", "textures/gui/guidebook/close_selected.png");
    private static final Identifier BOTTOM_LAYER = Identifier.of("watheextended", "textures/gui/guidebook/book1.png");
    private static final Identifier TOP_LAYER = Identifier.of("watheextended", "textures/gui/guidebook/book2.png");

    // book res (native)
    private static final int BOOK_TEX_W = 640;
    private static final int BOOK_TEX_H = 414;

    // margins
    private static final int LEFT_MARGIN_X = 18;
    private static final int LEFT_MARGIN_TOP = 14;
    private static final int LEFT_MARGIN_BOTTOM = 26;
    private static final int RIGHT_MARGIN_X = 18;
    private static final int RIGHT_MARGIN_TOP = 14;
    private static final int RIGHT_MARGIN_BOTTOM = 16;

    // tabs
    private static final int TAB_SPRITE_W = 48;
    private static final int TAB_SPRITE_H = 19;
    private static final int TAB_OFFSET_X = -TAB_SPRITE_W + 9;
    private static final int TAB_OFFSET_Y = 14;
    private static final int TAB_GAP = 2;
    private static final int TAB_UNSELECTED_X = 6;
    private static final int TAB_ICON_ANCHOR_X = 11;
    private static final int TAB_ICON_ANCHOR_Y = 4;

    // filter tab (same bookmark sprite as the tabs, parked at the bottom of the left edge)
    private static final int FILTER_OFFSET_X = TAB_OFFSET_X;
    private static final int FILTER_OFFSET_Y = BOOK_HEIGHT - TAB_OFFSET_Y - TAB_SPRITE_H;
    private static final int FILTER_ICON_W = 12;
    private static final int FILTER_ICON_ON_H = 11;
    private static final int FILTER_ICON_OFF_H = 12;

    // nav-bar
    private static final int PAGE_COUNT = GuidebookPageContent.PAGE_LABELS.length;
    private static final int NAV_SPRITE_W = 23;
    private static final int NAV_SPRITE_H = 13;
    private static final int NAV_BTN_W = 60;
    private static final int NAV_BTN_H = 14;
    private static final int NAV_BTN_MARGIN = 4;
    private static final int NAV_CLOSE_BTN_SIZE = 12;

    // rendering
    private static final float TITLE_SCALE = 1.6f;
    private static final int TITLE_EXTRA_H = 4; // gap after title block
    private static final int COLOR_SELECTED_BG = 0x33000000;

    // marquee (text scroll) for names that overflow their row
    private static final int MARQUEE_SPEED_PX_S = 40; // pixels per second
    private static final long MARQUEE_PAUSE_MS = 1200L; // pause at each end

    private static final int COLOR_HOVER_BG = 0x1A000000;
    private static final int COLOR_RIGHT_TEXT = 0xFF3B2A1A;
    private static final int COLOR_HINT = 0xFF9B8B6B;

    private final Map<Tab, List<GuidebookEntry>> entryCache = new EnumMap<>(Tab.class);
    private final long openTime = System.currentTimeMillis();

    // regions
    private float bookScale = 1f;
    private int bookX, bookY;
    private int leftPageX, leftPageY, leftPageW, leftPageH;
    private int rightPageX, rightPageY, rightPageW, rightPageH;

    // scroll
    private int leftScrollTarget = 0;
    private float leftScrollSmooth = 0f;
    private int leftContentHeight = 0;
    private int rightScrollTarget = 0;
    private float rightScrollSmooth = 0f;
    private int rightContentHeight = 0;
    private boolean isDraggingLeft = false;
    private boolean isDraggingRight = false;
    private int dragAnchorY = 0;
    private int dragAnchorScrollLeft = 0;
    private int dragAnchorScrollRight = 0;

    // mouse position
    private int lastMouseX = 0;
    private int lastMouseY = 0;

    // state
    private Tab activeTab = Tab.ROLES;
    private boolean firstOpen = true;
    private boolean hideDisabled = true;
    private List<GuidebookEntry> visibleEntries = List.of();
    private String selectedId;
    private Text selectedTitle = null;
    private int selectedColor = 0xFF3B2A1A;
    private String selectedDescKey = null;
    private boolean selectedKillerSided = false;
    private int currentPage = 0;
    private List<Text> rightPageLines = null;
    private boolean rightPageNoContent = false;

    public GuidebookScreen() {
        super(Text.translatable("gui.watheextended.guidebook.title"));
    }

    private static boolean isInsidePage(int mouseX, int mouseY, int pageX, int pageY, int pageWidth, int pageHeight) {
        return mouseX >= pageX && mouseX <= pageX + pageWidth && mouseY >= pageY && mouseY <= pageY + pageHeight;
    }

    private static boolean isYVisible(int y, int regionY, int regionH) {
        return y >= regionY && y <= regionY + regionH;
    }

    private static boolean isBlockVisible(int y, int blockH, int regionY, int regionH) {
        return y + blockH >= regionY && y <= regionY + regionH;
    }

    private static int opaque(int color) {
        return 0xFF000000 | (color & 0x00FFFFFF);
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    private static int marqueeOffset(int textWidth, int availableWidth, long elapsed) {
        if (textWidth <= availableWidth) {
            return 0;
        }

        int overflow = textWidth - availableWidth;
        long speed = overflow * 1000L / MARQUEE_SPEED_PX_S;
        long pause = MARQUEE_PAUSE_MS * 2 + speed * 2;
        long time = elapsed % pause;

        if (time < MARQUEE_PAUSE_MS) {
            return 0;
        }

        if (time < MARQUEE_PAUSE_MS + speed) {
            return (int) ((time - MARQUEE_PAUSE_MS) * overflow / speed);
        }

        if (time < MARQUEE_PAUSE_MS * 2 + speed) {
            return overflow;
        }

        return (int) (overflow - (time - MARQUEE_PAUSE_MS * 2 - speed) * overflow / speed);
    }

    public static void invalidateIfOpen() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.currentScreen instanceof GuidebookScreen screen) {
            screen.entryCache.clear();
            screen.refreshEntries();
        }
    }

    // drops disabled entries, then any header or spacer left with nothing under it
    private static List<GuidebookEntry> withoutDisabled(List<GuidebookEntry> entries) {
        List<GuidebookEntry> kept = new ArrayList<>();
        for (GuidebookEntry entry : entries) {
            if (entry.id() != null && !entry.active()) {
                continue;
            }
            kept.add(entry);
        }

        List<GuidebookEntry> result = new ArrayList<>();
        for (int i = 0; i < kept.size(); i++) {
            GuidebookEntry entry = kept.get(i);
            if (entry.isHeader()) {
                if (!hasEntriesUnder(kept, i)) {
                    continue;
                }
            } else if (entry.id() == null && (result.isEmpty() || result.getLast().id() == null)) {
                continue;
            }
            result.add(entry);
        }

        while (!result.isEmpty() && result.getLast().id() == null) {
            result.removeLast();
        }

        return result;
    }

    private static boolean hasEntriesUnder(List<GuidebookEntry> entries, int headerIndex) {
        for (int i = headerIndex + 1; i < entries.size(); i++) {
            GuidebookEntry entry = entries.get(i);
            if (entry.isHeader()) {
                return false;
            }

            if (entry.id() != null) {
                return true;
            }
        }
        return false;
    }

    @Override
    protected void init() {
        super.init();
        computeLayout();
        refreshEntries();

        if (firstOpen) {
            firstOpen = false;
            autoSelectPlayerRole();
            playSound(GuidebookSoundPayload.OPEN);
        }
    }

    @Override
    public void removed() {
        playSound(GuidebookSoundPayload.CLOSE);
        super.removed();
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    private void computeLayout() {
        int fullWidth = BOOK_WIDTH - TAB_OFFSET_X;
        bookScale = Math.min(1f, Math.min(Math.max(1, width) / (float) fullWidth,
                Math.max(1, height) / (float) BOOK_HEIGHT));
        bookX = Math.max(-TAB_OFFSET_X, (int) ((width / bookScale - BOOK_WIDTH) / 2));
        bookY = (int) ((height / bookScale - BOOK_HEIGHT) / 2);

        int halfBook = BOOK_WIDTH / 2;
        int spineHalf = 9 / 2;

        leftPageX = bookX + LEFT_MARGIN_X;
        leftPageY = bookY + LEFT_MARGIN_TOP;
        leftPageW = halfBook - LEFT_MARGIN_X - spineHalf - 4;
        leftPageH = BOOK_HEIGHT - LEFT_MARGIN_TOP - LEFT_MARGIN_BOTTOM;

        rightPageX = bookX + halfBook + spineHalf + 4;
        rightPageY = bookY + RIGHT_MARGIN_TOP;
        rightPageW = halfBook - RIGHT_MARGIN_X - spineHalf - 4;
        rightPageH = BOOK_HEIGHT - RIGHT_MARGIN_TOP - RIGHT_MARGIN_BOTTOM;
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        lastMouseX = (int) (mouseX / bookScale);
        lastMouseY = (int) (mouseY / bookScale);
        updateScrollSmooth(delta);
        context.fill(0, 0, width, height, 0xB0000000);
        context.getMatrices().push();
        context.getMatrices().scale(bookScale, bookScale, 1f);
        context.drawTexture(BOTTOM_LAYER, bookX, bookY, BOOK_WIDTH, BOOK_HEIGHT, 0, 0, BOOK_TEX_W, BOOK_TEX_H, BOOK_TEX_W, BOOK_TEX_H);
        renderTabButtons(context);
        renderFilterTab(context);
        context.drawTexture(TOP_LAYER, bookX, bookY, BOOK_WIDTH, BOOK_HEIGHT, 0, 0, BOOK_TEX_W, BOOK_TEX_H, BOOK_TEX_W, BOOK_TEX_H);
        renderLeftPage(context, lastMouseX, lastMouseY);
        renderRightPage(context);
        renderCloseButton(context, lastMouseX, lastMouseY);
        context.getMatrices().pop();
        super.render(context, mouseX, mouseY, delta);
        renderTabTooltips(context, mouseX, mouseY);
    }

    private void enableBookScissor(DrawContext context, int left, int top, int right, int bottom) {
        context.enableScissor((int) Math.floor(left * bookScale), (int) Math.floor(top * bookScale),
                (int) Math.ceil(right * bookScale), (int) Math.ceil(bottom * bookScale));
    }

    private void updateScrollSmooth(float delta) {
        float speed = 1f - (float) Math.pow(0.16, delta);
        leftScrollSmooth += (leftScrollTarget - leftScrollSmooth) * speed;
        rightScrollSmooth += (rightScrollTarget - rightScrollSmooth) * speed;
    }

    // left page
    private void renderLeftPage(DrawContext context, int mouseX, int mouseY) {
        int usableW = leftPageW - CONTENT_PAD * 2;
        enableBookScissor(context, leftPageX, leftPageY, leftPageX + leftPageW, leftPageY + leftPageH);

        int y = leftPageY + CONTENT_PAD - (int) leftScrollSmooth;

        for (GuidebookEntry entry : currentEntries()) {
            if (entry.text().getString().isEmpty()) {
                y += LINE_HEIGHT / 2;
                continue;
            }

            if (entry.isHeader()) {
                if (isYVisible(y, leftPageY, leftPageH)) {
                    context.drawText(textRenderer, entry.text(), leftPageX + CONTENT_PAD, y, opaque(entry.color()), true);
                }
                y += LINE_HEIGHT + 3;
                continue;
            }

            int fontH = textRenderer.fontHeight;
            int rowH = fontH + 4;

            if (isBlockVisible(y, rowH, leftPageY, leftPageH)) {
                boolean isSelected = entry.id() != null && entry.id().equals(selectedId);
                boolean isHovered = entry.id() != null && isMouseOverEntry(mouseX, mouseY, y, rowH);

                if (isSelected) {
                    context.fill(leftPageX, y, leftPageX + leftPageW, y + rowH, COLOR_SELECTED_BG);
                } else if (isHovered) {
                    context.fill(leftPageX, y, leftPageX + leftPageW, y + rowH, COLOR_HOVER_BG);
                }

                OrderedText line = entry.text().asOrderedText();
                int color = opaque(entry.color());
                int lineY = y + (rowH - fontH) / 2;

                if (entry.displayTitle() != null && activeTab != Tab.GAME_GUIDE) {
                    OrderedText prefixText = Text.empty().append(IconRenderer.Bool(entry.active())).append(" ").asOrderedText();
                    int prefixW = textRenderer.getWidth(prefixText);
                    context.drawText(textRenderer, prefixText, leftPageX + CONTENT_PAD, lineY, color, false);

                    OrderedText nameText = Text.literal(entry.displayTitle().getString()).styled(style -> style.withColor(entry.color())).asOrderedText();
                    int nameW = textRenderer.getWidth(nameText);
                    int scrollX = marqueeOffset(nameW, usableW - prefixW, System.currentTimeMillis() - openTime);
                    int nameStartX = leftPageX + CONTENT_PAD + prefixW;
                    enableBookScissor(context, nameStartX, leftPageY, leftPageX + leftPageW, leftPageY + leftPageH);
                    context.drawText(textRenderer, nameText, nameStartX - scrollX, lineY, color, false);
                    context.disableScissor();
                } else {
                    int textW = textRenderer.getWidth(line);
                    int scrollX = marqueeOffset(textW, usableW, System.currentTimeMillis() - openTime);
                    context.drawText(textRenderer, line, leftPageX + CONTENT_PAD - scrollX, lineY, color, false);
                }
            }
            y += rowH;
        }

        context.disableScissor();
    }

    private boolean isMouseOverEntry(int mouseX, int mouseY, int entryY, int blockH) {
        return mouseX >= leftPageX && mouseX <= leftPageX + leftPageW && mouseY >= entryY && mouseY < entryY + blockH;
    }

    // right page
    private boolean isPaged() {
        return activeTab == Tab.ROLES;
    }

    private int navBarHeight() {
        return isPaged() ? NAV_BTN_H + NAV_BTN_MARGIN * 2 : 0;
    }

    private void renderRightPage(DrawContext context) {
        if (selectedId == null) {
            renderNoSelectionHint(context);
            return;
        }

        int scrollAreaH = rightPageH - navBarHeight();
        renderRightContent(context, scrollAreaH);
        if (isPaged()) {
            renderPageNavBar(context, scrollAreaH);
        }
    }

    private void renderNoSelectionHint(DrawContext context) {
        Text hint = Text.translatable("gui.watheextended.guidebook.right_page.hint.select");
        int x = rightPageX + (rightPageW - textRenderer.getWidth(hint)) / 2;
        int y = rightPageY + rightPageH / 2 - LINE_HEIGHT / 2;
        context.drawText(textRenderer, hint.copy().styled(style -> style.withItalic(true)), x, y, COLOR_HINT, false);
    }

    private void renderRightContent(DrawContext context, int scrollAreaH) {
        int usableW = rightPageW - CONTENT_PAD * 2;
        enableBookScissor(context, rightPageX, rightPageY, rightPageX + rightPageW, rightPageY + scrollAreaH);

        int y = rightPageY + CONTENT_PAD - (int) rightScrollSmooth;
        y = renderRightTitle(context, y, usableW, scrollAreaH);
        y = renderPageSubtitle(context, y, usableW, scrollAreaH);
        renderRightLines(context, y, usableW, scrollAreaH);

        context.disableScissor();
    }

    private int renderRightTitle(DrawContext context, int y, int usableW, int scrollAreaH) {
        int titleColor = opaque(selectedColor);
        int scaledTitleW = (int) (usableW / TITLE_SCALE);
        int scaledLineH = (int) Math.ceil(LINE_HEIGHT * TITLE_SCALE);

        List<OrderedText> lines = textRenderer.wrapLines(selectedTitle.copy().styled(style -> style.withBold(true)), scaledTitleW);
        int lineCount = Math.min(lines.size(), 2);
        for (int i = 0; i < lineCount; i++) {
            OrderedText line = lines.get(i);
            if (isYVisible(y, rightPageY, scrollAreaH)) {
                int lineW = (int) (textRenderer.getWidth(line) * TITLE_SCALE);
                int centeredX = rightPageX + CONTENT_PAD + (usableW - lineW) / 2;
                context.getMatrices().push();
                context.getMatrices().translate(centeredX, y, 0);
                context.getMatrices().scale(TITLE_SCALE, TITLE_SCALE, 1f);
                context.drawText(textRenderer, line, 0, 0, titleColor, true);
                context.getMatrices().pop();
            }
            y += scaledLineH;
        }
        return y + TITLE_EXTRA_H;
    }

    private int renderPageSubtitle(DrawContext context, int y, int usableW, int scrollAreaH) {
        String subtitleKey = isPaged() ? GuidebookPageContent.PAGE_LABELS[currentPage] : "gui.watheextended.guidebook.right_page.roles.subtitle.desc";

        Text label = Text.translatable("gui.watheextended.guidebook.right_page.roles.subtitle.separator", Text.translatable(subtitleKey));
        int x = rightPageX + CONTENT_PAD + (usableW - textRenderer.getWidth(label)) / 2;
        if (isYVisible(y, rightPageY, scrollAreaH)) {
            context.drawText(textRenderer, label.copy().styled(style -> style.withItalic(true)), x, y, COLOR_HINT, false);
        }
        return y + LINE_HEIGHT + 2;
    }

    private void renderRightLines(DrawContext context, int y, int usableW, int scrollAreaH) {
        if (rightPageLines == null) {
            return;
        }

        if (rightPageNoContent) {
            Text text = rightPageLines.getFirst();
            int x = rightPageX + (rightPageW - textRenderer.getWidth(text)) / 2;
            int centeredY = rightPageY + scrollAreaH / 2 - LINE_HEIGHT / 2;
            context.drawText(textRenderer, text.copy().styled(style -> style.withItalic(true)), x, centeredY, COLOR_HINT, false);
            return;
        }

        for (Text line : rightPageLines) {
            String content = line.getString();
            if (content.isEmpty()) {
                y += LINE_HEIGHT / 2;
                continue;
            }
            for (OrderedText wrapped : textRenderer.wrapLines(line, usableW)) {
                if (isYVisible(y, rightPageY, scrollAreaH)) {
                    context.drawText(textRenderer, wrapped, rightPageX + CONTENT_PAD, y, COLOR_RIGHT_TEXT, false);
                }
                y += LINE_HEIGHT;
            }
        }
    }

    private void renderPageNavBar(DrawContext context, int scrollAreaH) {
        int buttonY = navBtnY(scrollAreaH);

        boolean prevActive = currentPage > 0;
        boolean nextActive = currentPage < PAGE_COUNT - 1;
        boolean prevHovered = prevActive && isInsideNavBtn(lastMouseX, lastMouseY, navPrevX(), buttonY);
        boolean nextHovered = nextActive && isInsideNavBtn(lastMouseX, lastMouseY, navNextX(), buttonY);

        Identifier prevTex = prevActive ? (prevHovered ? NAV_PREV_HOVERED : NAV_PREV) : NAV_PREV_DISABLED;
        Identifier nextTex = nextActive ? (nextHovered ? NAV_NEXT_HOVERED : NAV_NEXT) : NAV_NEXT_DISABLED;

        int prevDrawX = navPrevX() + (NAV_BTN_W - NAV_SPRITE_W) / 2;
        int nextDrawX = navNextX() + (NAV_BTN_W - NAV_SPRITE_W) / 2;
        int drawY = buttonY + (NAV_BTN_H - NAV_SPRITE_H) / 2;

        IconRenderer.drawTexture(context, prevTex, prevDrawX, drawY, NAV_SPRITE_W, NAV_SPRITE_H);
        IconRenderer.drawTexture(context, nextTex, nextDrawX, drawY, NAV_SPRITE_W, NAV_SPRITE_H);

        String indicator = (currentPage + 1) + " / " + PAGE_COUNT;
        int cx = rightPageX + (rightPageW - textRenderer.getWidth(indicator)) / 2;
        context.drawText(textRenderer, indicator, cx, buttonY + (NAV_BTN_H - 8) / 2, COLOR_HINT, false);
    }

    private boolean isInsideNavBtn(int mouseX, int mouseY, int buttonX, int buttonY) {
        return mouseX >= buttonX && mouseX <= buttonX + NAV_BTN_W && mouseY >= buttonY && mouseY <= buttonY + NAV_BTN_H;
    }

    @Override
    public boolean mouseClicked(double screenX, double screenY, int button) {
        double mouseX = screenX / bookScale;
        double mouseY = screenY / bookScale;
        if (button == 0 && closeBtn(mouseX, mouseY)) {
            close();
            return true;
        }

        if (button == 0 && isInsideFilterTab(mouseX, mouseY)) {
            toggleFilter();
            return true;
        }

        if (button == 0) {
            Tab[] tabs = Tab.values();
            for (int i = 0; i < tabs.length; i++) {
                if (isInsideTab(mouseX, mouseY, i)) {
                    selectTab(tabs[i]);
                    return true;
                }
            }
        }

        if (!isInsideBook(mouseX, mouseY)) {
            return super.mouseClicked(screenX, screenY, button);
        }

        if (button == 1) {
            startDragIfNeeded((int) mouseX, (int) mouseY);
            return true;
        }

        if (button == 0) {
            if (selectedId != null && isPaged() && handleNavBarClick(mouseX, mouseY)) {
                return true;
            }
            GuidebookEntry clicked = entryAt((int) mouseX, (int) mouseY);
            if (clicked != null && clicked.id() != null) {
                selectEntry(clicked);
                return true;
            }
        }

        return super.mouseClicked(screenX, screenY, button);
    }

    private boolean handleNavBarClick(double mouseX, double mouseY) {
        int scrollAreaH = rightPageH - navBarHeight();
        int buttonY = navBtnY(scrollAreaH);

        if (mouseY < buttonY || mouseY > buttonY + NAV_BTN_H) {
            return false;
        }

        if (mouseX >= navPrevX() && mouseX <= navPrevX() + NAV_BTN_W && currentPage > 0) {
            changePage(currentPage - 1);
            return true;
        }

        if (mouseX >= navNextX() && mouseX <= navNextX() + NAV_BTN_W && currentPage < PAGE_COUNT - 1) {
            changePage(currentPage + 1);
            return true;
        }

        return false;
    }

    private void startDragIfNeeded(int mouseX, int mouseY) {
        boolean onLeft = isInsidePage(mouseX, mouseY, leftPageX, leftPageY, leftPageW, leftPageH);
        boolean onRight = isInsidePage(mouseX, mouseY, rightPageX, rightPageY, rightPageW, rightPageH);
        if (!onLeft && !onRight) {
            return;
        }

        isDraggingLeft = onLeft;
        isDraggingRight = onRight;
        dragAnchorY = mouseY;
        dragAnchorScrollLeft = leftScrollTarget;
        dragAnchorScrollRight = rightScrollTarget;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (button == 1 && (isDraggingLeft || isDraggingRight)) {
            int delta = dragAnchorY - (int) (mouseY / bookScale); // drag up > scroll down

            if (isDraggingLeft) {
                int max = Math.max(0, leftContentHeight - leftPageH);
                leftScrollTarget = clamp(dragAnchorScrollLeft + delta, 0, max);
            }

            if (isDraggingRight) {
                int scrollAreaH = rightPageH - navBarHeight();
                int max = Math.max(0, rightContentHeight - scrollAreaH);
                rightScrollTarget = clamp(dragAnchorScrollRight + delta, 0, max);
            }
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 1) {
            isDraggingLeft = false;
            isDraggingRight = false;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double screenX, double screenY, double horizontalAmount, double verticalAmount) {
        double mouseX = screenX / bookScale;
        double mouseY = screenY / bookScale;
        if (!isInsideBook(mouseX, mouseY)) {
            return super.mouseScrolled(screenX, screenY, horizontalAmount, verticalAmount);
        }

        int scrollDelta = (int) (-verticalAmount * 10);
        if (isInsidePage((int) mouseX, (int) mouseY, rightPageX, rightPageY, rightPageW, rightPageH)) {
            scrollRight(scrollDelta);
        } else {
            scrollLeft(scrollDelta);
        }

        return true;
    }

    // @todo: remove, useless
    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (this.client.options.inventoryKey.matchesKey(keyCode, scanCode)) {
            close();
            return true;
        }
        return switch (keyCode) {
            case 256 -> {
                close();
                yield true;
            } // Escape
            case 264 -> {
                scrollLeft(10);
                yield true;
            } // Arrow Down
            case 265 -> {
                scrollLeft(-10);
                yield true;
            } // Arrow Up
            case 266 -> {
                scrollLeft(-leftPageH);
                yield true;
            } // Page Up
            case 267 -> {
                scrollLeft(leftPageH);
                yield true;
            } // Page Down
            default -> super.keyPressed(keyCode, scanCode, modifiers);
        };
    }

    private void selectTab(Tab tab) {
        playSound(GuidebookSoundPayload.PAGE);

        activeTab = tab;

        resetScrollBoth();
        clearSelection();
        refreshEntries();
    }

    private void selectEntry(GuidebookEntry entry) {
        playSound(GuidebookSoundPayload.PAGE);
        currentPage = 0;
        resetScrollRight();
        loadEntry(entry);
    }

    private void loadEntry(GuidebookEntry entry) {
        selectedId = entry.id();
        selectedTitle = Text.literal(entry.displayTitle().getString());
        selectedColor = entry.color();
        selectedDescKey = entry.descriptionKey();
        selectedKillerSided = entry.killerSided();

        loadPageContent();
    }

    private void changePage(int page) {
        currentPage = page;

        resetScrollRight();
        loadPageContent();

        playSound(GuidebookSoundPayload.PAGE);
    }

    private void clearSelection() {
        selectedId = null;
        selectedTitle = null;
        selectedDescKey = null;
        selectedKillerSided = false;
        currentPage = 0;
        rightPageLines = null;
        rightPageNoContent = false;
        rightContentHeight = 0;
        resetScrollRight();
    }

    private void loadPageContent() {
        GuidebookPageContent.PageResult result = GuidebookPageContent.resolve(
                selectedDescKey,
                selectedId,
                currentPage,
                selectedKillerSided
        );

        rightPageLines = result.lines();
        rightPageNoContent = result.noContent();

        recalcRightHeight();
    }

    private void refreshEntries() {
        List<GuidebookEntry> entries = loadEntries(activeTab);
        visibleEntries = hideDisabled ? withoutDisabled(entries) : entries;
        recalcLeftHeight();
        if (selectedId == null) return;

        for (GuidebookEntry entry : visibleEntries) {
            if (selectedId.equals(entry.id())) {
                loadEntry(entry);
                return;
            }
        }
        clearSelection();
    }

    // builds a tab's entries on first use, then serves them from the cache
    private List<GuidebookEntry> loadEntries(Tab tab) {
        return entryCache.computeIfAbsent(tab, key -> key.source.build());
    }

    private List<GuidebookEntry> currentEntries() {
        return visibleEntries;
    }

    private void recalcLeftHeight() {
        int height = CONTENT_PAD * 2;
        int fontH = textRenderer != null ? textRenderer.fontHeight : 9;
        int rowH = fontH + 4;

        for (GuidebookEntry entry : currentEntries()) {
            if (entry.isHeader()) {
                height += LINE_HEIGHT + 3;
            } else if (entry.text().getString().isEmpty()) {
                height += LINE_HEIGHT / 2;
            } else {
                height += rowH;
            }
        }

        leftContentHeight = height;
        int maxScroll = Math.max(0, leftContentHeight - leftPageH);
        leftScrollTarget = clamp(leftScrollTarget, 0, maxScroll);
        leftScrollSmooth = Math.clamp(leftScrollSmooth, 0f, maxScroll);
    }

    private void recalcRightHeight() {
        if (rightPageLines == null) {
            rightContentHeight = 0;
            return;
        }

        int usableW = rightPageW - CONTENT_PAD * 2;
        int scaledTitleW = (int) (usableW / TITLE_SCALE);
        int titleLineCount = selectedTitle != null && textRenderer != null ? Math.min(textRenderer.wrapLines(selectedTitle.copy().styled(style -> style.withBold(true)), scaledTitleW).size(), 2) : 1;

        int height = titleLineCount * (int) Math.ceil(LINE_HEIGHT * TITLE_SCALE) + TITLE_EXTRA_H;
        height += LINE_HEIGHT + 2; // page subtitle label

        for (Text line : rightPageLines) {
            List<OrderedText> wrapped = textRenderer != null ? textRenderer.wrapLines(line, usableW) : List.of(line.asOrderedText());
            height += Math.max(1, wrapped.size()) * LINE_HEIGHT;
        }

        rightContentHeight = height + CONTENT_PAD * 2;
        int maxScroll = Math.max(0, rightContentHeight - (rightPageH - navBarHeight()));
        rightScrollTarget = clamp(rightScrollTarget, 0, maxScroll);
        rightScrollSmooth = Math.clamp(rightScrollSmooth, 0f, maxScroll);
    }

    // try to auto-select the player's role on open
    // @todo: do the same when opening the modifier tab, only if the client has one
    private void autoSelectPlayerRole() {
        try {
            MinecraftClient client = MinecraftClient.getInstance();
            ClientPlayerEntity player = client.player;
            if (player == null) {
                return;
            }

            if (!GameStatus.State(player.getWorld())) {
                return;
            }

            GameWorldComponent game = GameWorldComponent.KEY.get(player.getWorld());
            if (game == null) {
                return;
            }

            Role role = game.getRole(player);
            if (role == null || role.identifier() == null) {
                return;
            }

            String roleId = role.identifier().toString();
            if (activeTab != Tab.ROLES) {
                activeTab = Tab.ROLES;
                refreshEntries();
            }
            for (GuidebookEntry entry : currentEntries()) {
                if (roleId.equals(entry.id())) {
                    selectEntry(entry);
                    return;
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private GuidebookEntry entryAt(int mouseX, int mouseY) {
        if (!isInsidePage(mouseX, mouseY, leftPageX, leftPageY, leftPageW, leftPageH)) {
            return null;
        }

        int y = leftPageY + CONTENT_PAD - (int) leftScrollSmooth;

        for (GuidebookEntry entry : currentEntries()) {
            if (entry.text().getString().isEmpty()) {
                y += LINE_HEIGHT / 2;
                continue;
            }

            if (entry.isHeader()) {
                y += LINE_HEIGHT + 3;
                continue;
            }

            int rowH = textRenderer.fontHeight + 4;
            if (mouseY >= y && mouseY < y + rowH) {
                return entry;
            }

            y += rowH;
        }
        return null;
    }

    private int tabX(int index) {
        Tab tab = Tab.values()[index];
        int extra = (activeTab == tab) ? 0 : TAB_UNSELECTED_X;

        return bookX + TAB_OFFSET_X + extra;
    }

    private int tabY(int index) {
        return bookY + TAB_OFFSET_Y + index * (TAB_SPRITE_H + TAB_GAP);
    }

    private boolean isInsideTab(double mouseX, double mouseY, int index) {
        Tab tab = Tab.values()[index];
        boolean selected = activeTab == tab;

        int tabX = tabX(index);
        int hitX = selected ? tabX : tabX + TAB_UNSELECTED_X;
        int hitW = selected ? TAB_SPRITE_W : TAB_SPRITE_W - TAB_UNSELECTED_X;
        int tabY = tabY(index);

        return mouseX >= hitX && mouseX <= hitX + hitW && mouseY >= tabY && mouseY <= tabY + TAB_SPRITE_H;
    }

    private void renderTabButtons(DrawContext context) {
        Tab[] tabs = Tab.values();
        for (int i = 0; i < tabs.length; i++) {
            Tab tab = tabs[i];
            boolean selected = activeTab == tab;
            Identifier texture = selected ? TAB_SELECTED : TAB_UNSELECTED;
            Identifier iconTexture = selected ? tab.icon : tab.iconUnselected;

            int tabX = tabX(i);
            int tabY = tabY(i);
            context.drawTexture(texture, tabX, tabY, 0, 0, TAB_SPRITE_W, TAB_SPRITE_H, TAB_SPRITE_W, TAB_SPRITE_H);
            IconRenderer.drawTexture(context, iconTexture, tabX + TAB_ICON_ANCHOR_X, tabY + TAB_ICON_ANCHOR_Y, tab.iconW, tab.iconH);
        }
    }

    private void renderTabTooltips(DrawContext context, int mouseX, int mouseY) {
        Tab[] tabs = Tab.values();
        for (int i = 0; i < tabs.length; i++) {
            if (isInsideTab(lastMouseX, lastMouseY, i)) {
                context.drawTooltip(textRenderer, tabs[i].label, mouseX, mouseY);
            }
        }
        if (isInsideFilterTab(lastMouseX, lastMouseY)) {
            context.drawTooltip(textRenderer, Text.translatable("gui.watheextended.guidebook.tab.filter"), mouseX, mouseY);
        }
    }

    private int filterTabX() {
        return bookX + FILTER_OFFSET_X + (hideDisabled ? 0 : TAB_UNSELECTED_X);
    }

    private int filterTabY() {
        return bookY + FILTER_OFFSET_Y;
    }

    private boolean isInsideFilterTab(double mouseX, double mouseY) {
        int hitX = filterTabX() + (hideDisabled ? 0 : TAB_UNSELECTED_X);
        int hitW = hideDisabled ? TAB_SPRITE_W : TAB_SPRITE_W - TAB_UNSELECTED_X;
        int tabY = filterTabY();

        return mouseX >= hitX && mouseX <= hitX + hitW && mouseY >= tabY && mouseY <= tabY + TAB_SPRITE_H;
    }

    private void renderFilterTab(DrawContext context) {
        Identifier texture = hideDisabled ? TAB_SELECTED : TAB_UNSELECTED;
        Identifier icon = hideDisabled ? FILTER_ICON_ON : FILTER_ICON_OFF;
        int iconH = hideDisabled ? FILTER_ICON_ON_H : FILTER_ICON_OFF_H;
        int tabX = filterTabX();
        int tabY = filterTabY();

        context.drawTexture(texture, tabX, tabY, 0, 0, TAB_SPRITE_W, TAB_SPRITE_H, TAB_SPRITE_W, TAB_SPRITE_H);
        IconRenderer.drawTexture(context, icon, tabX + TAB_ICON_ANCHOR_X, tabY + (TAB_SPRITE_H - iconH) / 2, FILTER_ICON_W, iconH);
    }

    private void toggleFilter() {
        playSound(GuidebookSoundPayload.PAGE);

        hideDisabled = !hideDisabled;

        resetScrollBoth();
        refreshEntries();
    }

    private boolean isInsideBook(double mouseX, double mouseY) {
        return mouseX >= bookX && mouseX <= bookX + BOOK_WIDTH && mouseY >= bookY && mouseY <= bookY + BOOK_HEIGHT;
    }

    private void scrollLeft(int amount) {
        int max = Math.max(0, leftContentHeight - leftPageH);
        leftScrollTarget = clamp(leftScrollTarget + amount, 0, max);
    }

    private void scrollRight(int amount) {
        int scrollAreaH = rightPageH - navBarHeight();
        int max = Math.max(0, rightContentHeight - scrollAreaH);
        rightScrollTarget = clamp(rightScrollTarget + amount, 0, max);
    }

    private void resetScrollBoth() {
        leftScrollTarget = 0;
        leftScrollSmooth = 0f;
        rightScrollTarget = 0;
        rightScrollSmooth = 0f;
    }

    private void resetScrollRight() {
        rightScrollTarget = 0;
        rightScrollSmooth = 0f;
    }

    private int closeBtnX() {
        return rightPageX + rightPageW - NAV_CLOSE_BTN_SIZE;
    }

    private int closeBtnY() {
        return rightPageY;
    }

    private boolean closeBtn(double mouseX, double mouseY) {
        return mouseX >= closeBtnX() && mouseX <= closeBtnX() + NAV_CLOSE_BTN_SIZE && mouseY >= closeBtnY() && mouseY <= closeBtnY() + NAV_CLOSE_BTN_SIZE;
    }

    private void renderCloseButton(DrawContext context, int mouseX, int mouseY) {
        Identifier texture = closeBtn(mouseX, mouseY) ? CLOSE_BTN_HOVERED : CLOSE_BTN;
        IconRenderer.drawTexture(context, texture, closeBtnX(), closeBtnY(), NAV_CLOSE_BTN_SIZE, NAV_CLOSE_BTN_SIZE);
    }

    private int navPrevX() {
        return rightPageX + CONTENT_PAD;
    }

    private int navNextX() {
        return rightPageX + rightPageW - CONTENT_PAD - NAV_BTN_W;
    }

    private int navBtnY(int scrollAreaH) {
        return rightPageY + scrollAreaH + NAV_BTN_MARGIN;
    }

    private void playSound(GuidebookSoundPayload cue) {
        if (client != null
                && client.getNetworkHandler() != null
                && ClientPlayNetworking.canSend(GuidebookSoundPayload.ID)) {
            ClientPlayNetworking.send(cue);
        }
    }

    private enum Tab {
        ROLES(Text.translatable("gui.watheextended.guidebook.tab.roles"),
                Identifier.of("watheextended", "textures/gui/guidebook/role.png"),
                Identifier.of("watheextended", "textures/gui/guidebook/role_unselected.png"),
                12, 10, GuidebookEntryBuilder.Roles()),

        MODIFIERS(Text.translatable("gui.watheextended.guidebook.tab.modifiers"),
                Identifier.of("watheextended", "textures/gui/guidebook/modifier.png"),
                Identifier.of("watheextended", "textures/gui/guidebook/modifier_unselected.png"),
                12, 10, GuidebookEntryBuilder.Modifiers()),

        GAME_GUIDE(Text.translatable("gui.watheextended.guidebook.tab.game_guide"),
                Identifier.of("watheextended", "textures/gui/guidebook/game_guide.png"),
                Identifier.of("watheextended", "textures/gui/guidebook/game_guide_unselected.png"),
                12, 10, GuidebookEntryBuilder.Guide());

        final Text label;
        final Identifier icon;
        final Identifier iconUnselected;
        final int iconW;
        final int iconH;
        final GuidebookEntrySource source;

        Tab(Text label, Identifier icon, Identifier iconUnselected, int iconW, int iconH, GuidebookEntrySource source) {
            this.label = label;
            this.icon = icon;
            this.iconUnselected = iconUnselected;
            this.iconW = iconW;
            this.iconH = iconH;
            this.source = source;
        }
    }
}
