package cat.rezelyn.watheextended.mixin.game;

import cat.rezelyn.watheextended.api.UsernamePrefixes;
import com.mojang.authlib.GameProfile;
import net.minecraft.server.PlayerManager;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerManager.class)
public abstract class OperatorPrefixMixin {

    @Inject(method = {"addToOperators", "removeFromOperators"}, at = @At("TAIL"))
    private void watheextended$refreshPrefix(GameProfile profile, CallbackInfo ci) {
        ServerPlayerEntity player = ((PlayerManager) (Object) this).getPlayer(profile.getId());
        if (player != null) UsernamePrefixes.refresh(player);
    }
}
