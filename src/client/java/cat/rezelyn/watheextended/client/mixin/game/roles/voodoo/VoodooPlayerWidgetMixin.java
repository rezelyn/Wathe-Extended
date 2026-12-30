package cat.rezelyn.watheextended.client.mixin.game.roles.voodoo;

import cat.rezelyn.watheextended.client.widget.PlayerPickerTarget;
import net.minecraft.client.MinecraftClient;
import net.minecraft.world.GameMode;
import org.agmas.noellesroles.client.ui.VoodooPlayerWidget;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import java.util.UUID;

@Mixin(VoodooPlayerWidget.class)
public abstract class VoodooPlayerWidgetMixin implements PlayerPickerTarget {

    @Shadow(remap = false)
    @Final
    public UUID targetUUID;

    @Override
    public boolean watheextended$isAvailableTarget() {
        var network = MinecraftClient.getInstance().getNetworkHandler();
        var entry = network == null ? null : network.getPlayerListEntry(targetUUID);
        return entry != null && entry.getGameMode() != GameMode.SPECTATOR;
    }
}
