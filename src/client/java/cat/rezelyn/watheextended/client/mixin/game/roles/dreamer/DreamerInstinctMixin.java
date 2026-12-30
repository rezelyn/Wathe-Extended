package cat.rezelyn.watheextended.client.mixin.game.roles.dreamer;

import dev.doctor4t.wathe.cca.GameWorldComponent;
import dev.doctor4t.wathe.client.WatheClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import org.BsXinQin.kinswathe.KinsWatheRoles;
import org.BsXinQin.kinswathe.roles.dreamer.DreamerComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = WatheClient.class, priority = 900)
public class DreamerInstinctMixin {

    private static boolean watheextended$isDreamer(PlayerEntity player) {
        return player != null && GameWorldComponent.KEY.get(player.getWorld()).isRole(player, KinsWatheRoles.DREAMER);
    }

    @Inject(method = "isInstinctEnabled()Z", at = @At("HEAD"), order = 900, cancellable = true, require = 1)
    private static void watheextended$disableDreamerInstinct(CallbackInfoReturnable<Boolean> cir) {
        PlayerEntity player = MinecraftClient.getInstance().player;
        if (watheextended$isDreamer(player) && !player.isSpectator()) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "getInstinctHighlight", at = @At("HEAD"), cancellable = true, require = 1)
    private static void watheextended$dreamerImprint(Entity entity, CallbackInfoReturnable<Integer> cir) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (!watheextended$isDreamer(client.player)) {
            return;
        }

        if (!(entity instanceof PlayerEntity target) || !WatheClient.isPlayerAliveAndInSurvival()) {
            cir.setReturnValue(-1);
            return;
        }

        DreamerComponent imprint = DreamerComponent.KEY.get(target);
        boolean imprinted = imprint != null
                && client.player.getUuid().equals(imprint.dreamerUUID)
                && imprint.dreamArmor > 0;

        cir.setReturnValue(imprinted ? KinsWatheRoles.DREAMER.color() : -1);
    }
}
