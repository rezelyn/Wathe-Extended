package cat.rezelyn.watheextended.mixin.game.shop;

import cat.rezelyn.watheextended.api.SoundPlayer;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.doctor4t.wathe.cca.PlayerPsychoComponent;
import dev.doctor4t.wathe.cca.PlayerShopComponent;
import dev.doctor4t.wathe.index.WatheSounds;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(PlayerShopComponent.class)
public class PsychoModeShopMixin {

    @Shadow @Final private PlayerEntity player;

    @WrapMethod(method = "tryBuy(I)V")
    private void watheextended$blockPurchaseInPsychoMode(int index, Operation<Void> original) {
        if (PlayerPsychoComponent.KEY.get(this.player).getPsychoTicks() <= 0) {
            original.call(index);
            return;
        }

        this.player.sendMessage(Text.literal("Purchase Failed").formatted(Formatting.DARK_RED), true);
        if (this.player instanceof ServerPlayerEntity serverPlayer) {
            SoundPlayer.toPlayer(serverPlayer, WatheSounds.UI_SHOP_BUY_FAIL, SoundCategory.PLAYERS, 1f, 0.9f + serverPlayer.getRandom().nextFloat() * 0.2f);
        }
    }
}
