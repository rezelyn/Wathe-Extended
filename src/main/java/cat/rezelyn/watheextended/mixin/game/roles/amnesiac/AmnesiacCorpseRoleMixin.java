package cat.rezelyn.watheextended.mixin.game.roles.amnesiac;

import cat.rezelyn.watheextended.compat.AddonModCompat.BodymakerCorpseRole;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import dev.doctor4t.wathe.api.Role;
import dev.doctor4t.wathe.entity.PlayerBodyEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import pro.fazeclan.river.stupid_express.role.amnesiac.RoleSelectionHandler;

@Mixin(value = RoleSelectionHandler.class, remap = false)
public abstract class AmnesiacCorpseRoleMixin {

    @ModifyExpressionValue(method = "lambda$init$0", at = @At(
            value = "INVOKE",
            target = "Ldev/doctor4t/wathe/cca/GameWorldComponent;getRole(Ljava/util/UUID;)Ldev/doctor4t/wathe/api/Role;")
    )

    private static Role watheextended$resolveCorpseRole(Role original, @Local PlayerBodyEntity body) {
        return BodymakerCorpseRole.resolve(body, original);
    }
}
