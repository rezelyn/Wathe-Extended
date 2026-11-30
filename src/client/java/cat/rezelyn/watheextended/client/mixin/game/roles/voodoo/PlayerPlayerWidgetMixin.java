package cat.rezelyn.watheextended.client.mixin.game.roles.voodoo;

import cat.rezelyn.watheextended.client.render.hud.inventory.PlayerSlotRenderer;
import cat.rezelyn.watheextended.client.widget.PlayerPickerTarget;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;
import net.minecraft.world.GameMode;
import org.agmas.noellesroles.client.ui.VoodooPlayerWidget;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.UUID;

@Mixin(VoodooPlayerWidget.class)
public abstract class PlayerPlayerWidgetMixin implements PlayerPickerTarget {
	@Shadow(remap = false)
	@Final
	public UUID targetUUID;

	@Override
	public boolean watheextended$isAvailableTarget() {
		var network = MinecraftClient.getInstance().getNetworkHandler();
		var entry = network == null ? null : network.getPlayerListEntry(targetUUID);
		return entry != null && entry.getGameMode() != GameMode.SPECTATOR;
	}

	@Redirect(method = "renderWidget", at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/gui/DrawContext;drawGuiTexture(Lnet/minecraft/util/Identifier;IIII)V"))
	private void watheextended$drawVoodooSlot(DrawContext context, Identifier texture, int x, int y, int width, int height) {
		PlayerSlotRenderer.drawRoleSlot(context, x, y, width, height);
	}
}
