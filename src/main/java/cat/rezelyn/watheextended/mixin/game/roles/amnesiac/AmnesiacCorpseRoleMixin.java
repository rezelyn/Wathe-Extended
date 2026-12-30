package cat.rezelyn.watheextended.mixin.game.roles.amnesiac;

import cat.rezelyn.watheextended.compat.AddonModCompat.BodymakerCorpseRole;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import dev.doctor4t.wathe.cca.GameWorldComponent;
import dev.doctor4t.wathe.api.Role;
import dev.doctor4t.wathe.entity.PlayerBodyEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.ActionResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pro.fazeclan.river.stupid_express.constants.SERoles;
import pro.fazeclan.river.stupid_express.role.amnesiac.RoleSelectionHandler;

@Mixin(value = RoleSelectionHandler.class, remap = false)
public abstract class AmnesiacCorpseRoleMixin {

    @Inject(method = "lambda$init$0", at = @At("TAIL"), remap = false)
    private static void watheextended$grantSelectedRole(CallbackInfoReturnable<?> cir,
                                                        @Local(argsOnly = true) PlayerEntity interacting,
                                                        @Local(argsOnly = true) Entity entity) {
        if (cir.getReturnValue() != ActionResult.CONSUME) return;
        if (!(interacting instanceof ServerPlayerEntity) || !(entity instanceof PlayerBodyEntity body)) return;

        GameWorldComponent game = GameWorldComponent.KEY.get(interacting.getWorld());
        Role bodyRole = BodymakerCorpseRole.resolve(body, game.getRole(body.getPlayerUuid()));
        Role currentRole = game.getRole(interacting);
        if (bodyRole != null && bodyRole != SERoles.AMNESIAC
                && currentRole == SERoles.AMNESIAC) {
            game.addRole(interacting, bodyRole);
        }
        game.sync();
    }

    @ModifyExpressionValue(method = "lambda$init$0", at = @At(
            value = "INVOKE",
            target = "Ldev/doctor4t/wathe/cca/GameWorldComponent;getRole(Ljava/util/UUID;)Ldev/doctor4t/wathe/api/Role;")
    )

    private static Role watheextended$resolveCorpseRole(Role original, @Local PlayerBodyEntity body) {
        return BodymakerCorpseRole.resolve(body, original);
    }
}
