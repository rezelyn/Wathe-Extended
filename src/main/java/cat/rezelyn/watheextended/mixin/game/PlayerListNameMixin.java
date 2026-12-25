package cat.rezelyn.watheextended.mixin.game;

import cat.rezelyn.watheextended.api.UsernamePrefixes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerPlayerEntity.class)
public abstract class PlayerListNameMixin {

    @Inject(method = "getPlayerListName", at = @At("RETURN"), cancellable = true)
    private void watheextended$prefixName(CallbackInfoReturnable<Text> cir) {
        ServerPlayerEntity player = (ServerPlayerEntity) (Object) this;
        if (!UsernamePrefixes.hasPrefix(player)) return;

        Text name = cir.getReturnValue();
        cir.setReturnValue(UsernamePrefixes.apply(player, name == null ? player.getName() : name));
    }
}
