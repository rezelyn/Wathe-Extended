package cat.rezelyn.watheextended.mixin.game.modifiers.lovers;

import cat.rezelyn.watheextended.WatheExtendedServerConfig;
import cat.rezelyn.watheextended.game.modifiers.lovers.ForbiddenLovers;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import dev.doctor4t.wathe.cca.GameWorldComponent;
import net.minecraft.server.network.ServerPlayerEntity;
import org.agmas.harpymodloader.component.WorldModifierComponent;
import org.agmas.harpymodloader.modded_murder.ModdedMurderGameMode;
import org.agmas.harpymodloader.modifiers.Modifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pro.fazeclan.river.stupid_express.constants.SEModifiers;

import java.util.List;

@Mixin(value = ModdedMurderGameMode.class, remap = false)
public class ForbiddenLoversAssignmentMixin {

    @Inject(method = "lambda$assignModifiers$1", at = @At(value = "INVOKE",
            target = "Lorg/agmas/harpymodloader/component/WorldModifierComponent;addModifier(Ljava/util/UUID;Lorg/agmas/harpymodloader/modifiers/Modifier;)V"),
            cancellable = true,
            require = 2
    )

    private static void watheExtended$assignForbiddenPair(int count,
                                                          List<ServerPlayerEntity> players,
                                                          GameWorldComponent game,
                                                          int modifierCount,
                                                          WorldModifierComponent modifiers,
                                                          Modifier modifier,
                                                          CallbackInfo ci,
                                                          @Local ServerPlayerEntity first,
                                                          @Share("checked") LocalBooleanRef checked) {
        if (modifier != SEModifiers.LOVERS || checked.get()) return;
        checked.set(true);

        if (!WatheExtendedServerConfig.FORBIDDEN_LOVERS.value(first.getWorld())
                || first.getRandom().nextFloat() >= WatheExtendedServerConfig.FORBIDDEN_LOVERS_CHANCE.serverValue()) return;

        ForbiddenLovers.assignPair(first, players, game, modifiers, modifier);
        ci.cancel();
    }
}
