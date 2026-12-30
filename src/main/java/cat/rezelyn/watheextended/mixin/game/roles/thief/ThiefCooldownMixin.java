package cat.rezelyn.watheextended.mixin.game.roles.thief;

import cat.rezelyn.watheextended.WatheExtendedServerConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import pro.fazeclan.river.stupid_express.role.thief.packet.ThiefTakeItemC2SPacket;

@Mixin(value = ThiefTakeItemC2SPacket.class, remap = false)
public class ThiefCooldownMixin {

    @ModifyArg(method = "handleThiefTakeItem", at = @At(
            value = "INVOKE",
            target = "Lpro/fazeclan/river/stupid_express/cca/AbilityCooldownComponent;setCooldown(I)V"),
            index = 0
    )

    private static int watheextended$stealCooldownTicks(int originalTicks) {
        int seconds = Math.clamp(WatheExtendedServerConfig.THIEF_ABILITY_COOLDOWN.serverValue(), 0, Integer.MAX_VALUE / 20);
        return (int) (originalTicks * (seconds * 20L) / ThiefTakeItemC2SPacket.THIEF_COOLDOWN);
    }
}
