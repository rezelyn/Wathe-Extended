package cat.rezelyn.watheextended.mixin.game;

import cat.rezelyn.watheextended.api.ChatFormatting;
import net.minecraft.server.network.ServerPlayNetworkHandler;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayNetworkHandler.class)
public abstract class ServerChatMixin {

    @Shadow
    public ServerPlayerEntity player;

    @Inject(method = {"executeCommand", "handleCommandExecution"}, at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/server/command/CommandManager;execute(Lcom/mojang/brigadier/ParseResults;Ljava/lang/String;)V"),
            cancellable = true
    )

    private void watheextended$blockCommandsDuringGame(CallbackInfo ci) {
        if (ChatFormatting.isBlocked(player)) ci.cancel();
    }
}
