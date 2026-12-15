package cat.rezelyn.watheextended.client.mixin.compat.svc;

import cat.rezelyn.watheextended.client.render.hud.VoiceGroupLabelsRenderer;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.gui.DrawContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(targets = "de.maxhenkel.voicechat.voice.client.GroupChatManager")
public abstract class GroupChatManagerMixin {

    @Inject(method = "renderIcons(Lnet/minecraft/client/gui/DrawContext;)V", at = @At("TAIL"))
    private static void watheextended$renderGroupLabels(DrawContext context,
                                                        CallbackInfo ci,
                                                        @Local(name = "groupMembers") List<?> groupMembers,
                                                        @Local(name = "posX") int posX,
                                                        @Local(name = "posY") int posY,
                                                        @Local(name = "scale") float scale,
                                                        @Local(name = "vertical") boolean vertical) {
        VoiceGroupLabelsRenderer.render(context, groupMembers, posX, posY, scale, vertical);
    }
}
