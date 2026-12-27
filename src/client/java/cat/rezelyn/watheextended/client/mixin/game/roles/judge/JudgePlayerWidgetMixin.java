package cat.rezelyn.watheextended.client.mixin.game.roles.judge;

import cat.rezelyn.watheextended.client.widget.PlayerPickerTarget;
import net.minecraft.client.MinecraftClient;
import org.BsXinQin.kinswathe.client.roles.judge.JudgePlayerWidget;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import java.util.UUID;

@Mixin(JudgePlayerWidget.class)
public abstract class JudgePlayerWidgetMixin implements PlayerPickerTarget {

    @Shadow(remap = false)
    @Final public UUID targetUUID;

    @Override
    public boolean watheextended$isAvailableTarget() {
        var network = MinecraftClient.getInstance().getNetworkHandler();
        var entry = network == null ? null : network.getPlayerListEntry(targetUUID);
        return entry != null && entry.getGameMode().isSurvivalLike();
    }
}
