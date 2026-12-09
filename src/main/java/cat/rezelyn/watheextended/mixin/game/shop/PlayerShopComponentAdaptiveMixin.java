package cat.rezelyn.watheextended.mixin.game.shop;

import cat.rezelyn.watheextended.api.AssignedModifier;
import cat.rezelyn.watheextended.game.modifiers.WatheExtendedModifiers;
import cat.rezelyn.watheextended.game.modifiers.adaptive.AdaptiveModifier;
import dev.doctor4t.wathe.cca.GameWorldComponent;
import dev.doctor4t.wathe.cca.PlayerShopComponent;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(PlayerShopComponent.class)
public class PlayerShopComponentAdaptiveMixin {

    @Shadow
    @Final
    private PlayerEntity player;

    @ModifyVariable(method = "addToBalance(I)V", at = @At("HEAD"), argsOnly = true, name = "amount")
    private int watheextended$applyAdaptive(int amount) {
        try {
            if (amount <= 0) return amount;
            if (!(this.player instanceof ServerPlayerEntity player)) return amount;

            ServerWorld world = player.getServerWorld();
            GameWorldComponent game = GameWorldComponent.KEY.get(world);

            if (!game.isRunning()) return amount;
            if (!game.canUseKillerFeatures(player)) return amount;

            if (!AssignedModifier.hasModifier(player, WatheExtendedModifiers.ADAPTIVE)) return amount;
            if (AdaptiveModifier.CURRENT_KILL.get() == null) return amount;

            return AdaptiveModifier.applyAdaptive(player, amount);
        } catch (Throwable t) {
            return amount;
        }
    }
}
