package cat.rezelyn.watheextended.client.mixin.game.roles.swapper;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Environment(EnvType.CLIENT)
@Mixin(targets = "org.agmas.noellesroles.client.ui.SwapperPlayerWidget", remap = false)
public abstract class SwapperPlayerWidgetMixin {

	@Redirect(method = "lambda$new$0", at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/entity/player/PlayerEntity;hasVehicle()Z",
			remap = true),
			remap = false
    )

	private static boolean watheextended$allowRidingPlayers(PlayerEntity player) {
		return false;
	}
}
