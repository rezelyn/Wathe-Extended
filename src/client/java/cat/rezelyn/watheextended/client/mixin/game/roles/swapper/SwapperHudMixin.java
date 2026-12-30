package cat.rezelyn.watheextended.client.mixin.game.roles.swapper;

import cat.rezelyn.watheextended.client.render.hud.ability.AbilityTip;
import dev.doctor4t.wathe.cca.GameWorldComponent;
import dev.doctor4t.wathe.client.gui.RoleNameRenderer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.RenderTickCounter;
import org.agmas.noellesroles.AbilityPlayerComponent;
import org.agmas.noellesroles.Noellesroles;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RoleNameRenderer.class)
public class SwapperHudMixin {

    @Inject(method = "renderHud", at = @At("TAIL"))
    private static void watheextended$renderSwapTip(TextRenderer renderer,
                                                    ClientPlayerEntity player,
                                                    DrawContext context,
                                                    RenderTickCounter tickCounter,
                                                    CallbackInfo ci) {

        MinecraftClient client = MinecraftClient.getInstance();
        if (player != client.player || AbilityTip.isHidden(client)) {
            return;
        }

        GameWorldComponent game = GameWorldComponent.KEY.get(player.getWorld());
        if (game.getGameStatus() != GameWorldComponent.GameStatus.ACTIVE || !game.isRole(player, Noellesroles.SWAPPER)) {
            return;
        }

        String key = client.options.inventoryKey.getBoundKeyLocalizedText().getString();
        int cooldown = AbilityPlayerComponent.KEY.get(player).cooldown;
        if (cooldown > 0) {
            AbilityTip.drawNotReady(context, renderer, AbilityTip.cooldown(String.valueOf(Math.ceilDiv(cooldown, 20))), key, 0xFFFFFF);
        } else {
            AbilityTip.draw(context, renderer, AbilityTip.ready(key, true), 0xFFFFFF);
        }
    }
}
