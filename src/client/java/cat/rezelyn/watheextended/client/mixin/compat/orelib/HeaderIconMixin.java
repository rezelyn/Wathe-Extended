package cat.rezelyn.watheextended.client.mixin.compat.orelib;

import cat.rezelyn.orelib.client.widget.GroupHeader;
import cat.rezelyn.orelib.client.widget.OreButton;
import cat.rezelyn.watheextended.client.render.icon.IconRenderer;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(GroupHeader.class)
public abstract class HeaderIconMixin extends OreButton {

    @Unique
    private Text watheextended$source;
    @Unique
    private Text watheextended$fitted;
    @Unique
    private int watheextended$height;

    protected HeaderIconMixin(int x, int y, int width, int height, Text title, PressAction action) {
        super(x, y, width, height, title, action);
    }

    @Override
    public Text getMessage() {
        Text title = super.getMessage();
        int height = getHeight();

        if (title != watheextended$source || height != watheextended$height) {
            watheextended$source = title;
            watheextended$height = height;
            watheextended$fitted = IconRenderer.fitHeader(title, height - 4);
        }

        return watheextended$fitted;
    }
}
