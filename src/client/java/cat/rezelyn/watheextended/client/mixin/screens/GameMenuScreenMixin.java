package cat.rezelyn.watheextended.client.mixin.screens;

import cat.rezelyn.watheextended.client.screen.ConfigScreen;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.tooltip.Tooltip;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextIconButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableTextContent;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;

@Mixin(GameMenuScreen.class)
public abstract class GameMenuScreenMixin extends Screen {

    private static final Identifier watheIcon = Identifier.of("watheextended", "wathe");

    protected GameMenuScreenMixin(Text title) {
        super(title);
    }

    private static String watheExtended$getTranslationKey(Text text) {
        if (text.getContent() instanceof TranslatableTextContent translatable) {
            return translatable.getKey();
        }

        return null;
    }

    @Inject(method = "initWidgets", at = @At("TAIL"))
    private void watheExtended$buttonsLayout(CallbackInfo ci) {
        List<ButtonWidget> buttons = new ArrayList<>();
        for (Element element : this.children()) {
            if (element instanceof ButtonWidget button) {
                buttons.add(button);
            }
        }

        ButtonWidget options = null;
        for (ButtonWidget button : buttons) {
            String key = watheExtended$getTranslationKey(button.getMessage());
            if ("menu.options".equals(key)) {
                options = button;
                break;
            }
        }

        if (options != null) {
            Text title = Text.translatable("gui.watheextended.config.title");
            ButtonWidget watheButton = TextIconButtonWidget.builder(title, this::watheExtended$onPress, true).dimension(20, 20).texture(watheIcon, 16, 16).build();
            watheButton.setTooltip(Tooltip.of(title));
            this.addDrawableChild(watheButton);

            int x = options.getX() - (20 + 4);
            int y = options.getY();

            watheButton.setPosition(x, y);
        }
    }

    private void watheExtended$onPress(ButtonWidget button) {
        MinecraftClient.getInstance().setScreen(ConfigScreen.create(this));
    }
}
