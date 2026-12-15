package cat.rezelyn.watheextended.mixin.game.round.start;

import cat.rezelyn.watheextended.component.RoundStart;
import dev.doctor4t.wathe.api.GameMode;
import dev.doctor4t.wathe.api.MapEffect;
import dev.doctor4t.wathe.cca.AutoStartComponent;
import net.minecraft.server.world.ServerWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(AutoStartComponent.class)
public class AutoStartComponentMixin {

    @Redirect(method = "tick", at = @At(
            value = "INVOKE",
            target = "Ldev/doctor4t/wathe/game/GameFunctions;startGame(Lnet/minecraft/server/world/ServerWorld;Ldev/doctor4t/wathe/api/GameMode;Ldev/doctor4t/wathe/api/MapEffect;I)V")
    )

    private void watheExtended$useConfiguredStart(ServerWorld world, GameMode ignoredMode, MapEffect ignoredEffect, int time) {
        RoundStart.start(world, ignoredMode, ignoredEffect, time);
    }
}
