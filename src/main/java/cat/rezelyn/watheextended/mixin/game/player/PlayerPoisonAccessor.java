package cat.rezelyn.watheextended.mixin.game.player;

import dev.doctor4t.wathe.cca.PlayerPoisonComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value = PlayerPoisonComponent.class, remap = false)
public interface PlayerPoisonAccessor {

    @Accessor("initialPoisonTicks")
    int watheextended$getInitialPoisonTicks();

    @Accessor("poisonPulseCooldown")
    int watheextended$getPoisonPulseCooldown();
}
