package cat.rezelyn.watheextended.mixin.game.modifiers.dreamer;

import com.llamalad7.mixinextras.sugar.Local;
import dev.doctor4t.wathe.cca.GameWorldComponent;
import net.minecraft.server.network.ServerPlayerEntity;
import org.BsXinQin.kinswathe.KinsWatheRoles;
import org.agmas.harpymodloader.component.WorldModifierComponent;
import org.agmas.harpymodloader.modded_murder.ModdedMurderGameMode;
import org.agmas.harpymodloader.modifiers.Modifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(value = ModdedMurderGameMode.class, remap = false)
public class DreamerStealthyModifierMixin {

    private static final String STEALTHY_MODIFIER_ID = "noellesroles:stealth";

    @Inject(method = "lambda$assignModifiers$1", at = @At(value = "INVOKE",
            target = "Lorg/agmas/harpymodloader/component/WorldModifierComponent;addModifier(Ljava/util/UUID;Lorg/agmas/harpymodloader/modifiers/Modifier;)V"),
            cancellable = true
    )

    private static void watheextended$excludeStealthyFromDreamer(int count,
                                                                  List<ServerPlayerEntity> players,
                                                                  GameWorldComponent game,
                                                                  int modifierCount,
                                                                  WorldModifierComponent modifiers,
                                                                  Modifier modifier,
                                                                  CallbackInfo ci,
                                                                  @Local ServerPlayerEntity first) {
        if (STEALTHY_MODIFIER_ID.equals(modifier.identifier().toString()) && game.isRole(first, KinsWatheRoles.DREAMER)) {
            ci.cancel();
        }
    }
}
