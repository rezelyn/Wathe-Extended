package cat.rezelyn.watheextended.client.mixin.game.roles.voodoo;

import cat.rezelyn.watheextended.api.AssignedModifier;
import cat.rezelyn.watheextended.client.render.hud.ability.AbilityTip;
import dev.doctor4t.wathe.cca.GameWorldComponent;
import dev.doctor4t.wathe.client.gui.RoleNameRenderer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.PlayerSkinDrawer;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.text.Text;
import org.agmas.noellesroles.AbilityPlayerComponent;
import org.agmas.noellesroles.Noellesroles;
import org.agmas.noellesroles.voodoo.VoodooPlayerComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.UUID;

@Mixin(RoleNameRenderer.class)
public class VoodooHudMixin {

    @Inject(method = "renderHud", at = @At("TAIL"))
    private static void watheextended$renderVoodooTips(TextRenderer renderer,
                                                       ClientPlayerEntity player,
                                                       DrawContext context,
                                                       RenderTickCounter tickCounter,
                                                       CallbackInfo ci) {

        MinecraftClient client = MinecraftClient.getInstance();
        if (player != client.player || AbilityTip.isHidden(client)) {
            return;
        }

        GameWorldComponent game = GameWorldComponent.KEY.get(player.getWorld());
        if (game.getGameStatus() != GameWorldComponent.GameStatus.ACTIVE || !game.isRole(player, Noellesroles.VOODOO)) {
            return;
        }

        String key = client.options.inventoryKey.getBoundKeyLocalizedText().getString();
        int cooldown = AbilityPlayerComponent.KEY.get(player).cooldown;
        if (cooldown > 0) {
            AbilityTip.drawNotReady(context, renderer, AbilityTip.cooldown(String.valueOf(Math.ceilDiv(cooldown, 20))), key, 0xFFFFFF);
        } else {
            AbilityTip.draw(context, renderer, AbilityTip.ready(key, true), 0xFFFFFF);
        }

        UUID target = VoodooPlayerComponent.KEY.get(player).target;
        if (target == null || target.equals(player.getUuid())) {
            return;
        }

        PlayerListEntry doll = player.networkHandler.getPlayerListEntry(target);
        if (doll == null) {
            return;
        }

        int y = context.getScaledWindowHeight() - 12;
        if (AssignedModifier.hasModifier(player, "stupid_express:lovers")) {
            y -= 15;
        }

        PlayerSkinDrawer.draw(context, doll.getSkinTextures().texture(), 2, y - 2, 12);
        Text label = Text.translatable("gui.watheextended.hud.voodoo.doll", doll.getProfile().getName());
        context.drawTextWithShadow(renderer, label, 18, y, Noellesroles.VOODOO.color());
    }
}
