package cat.rezelyn.watheextended.mixin.game.roles.bodymaker;

import cat.rezelyn.watheextended.WatheExtendedServerConfig;
import cat.rezelyn.watheextended.compat.AddonModCompat.BodymakerCorpseRole;
import com.llamalad7.mixinextras.sugar.Local;
import dev.doctor4t.wathe.entity.PlayerBodyEntity;
import net.minecraft.entity.player.PlayerEntity;
import org.BsXinQin.kinswathe.packet.roles.BodymakerC2SPacket;
import org.BsXinQin.kinswathe.roles.bodymaker.BodymakerAbility;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = BodymakerAbility.class, remap = false)
public abstract class BodymakerCorpseRoleMixin {

    @Inject(method = "register", at = @At(
            value = "INVOKE",
            target = "Ldev/doctor4t/wathe/entity/PlayerBodyEntity;setPlayerUuid(Ljava/util/UUID;)V")
    )

    private static void watheextended$recordSelectedRole(BodymakerC2SPacket packet,
                                                         PlayerEntity player,
                                                         CallbackInfo ci,
                                                         @Local PlayerBodyEntity body) {
        if (WatheExtendedServerConfig.bodymakerFakeRoleEnabled()) {
            BodymakerCorpseRole.record(body, packet.role());
        }
    }
}
