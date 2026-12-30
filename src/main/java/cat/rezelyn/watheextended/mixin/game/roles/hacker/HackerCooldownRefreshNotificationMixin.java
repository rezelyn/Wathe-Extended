package cat.rezelyn.watheextended.mixin.game.roles.hacker;

import dev.doctor4t.wathe.game.GameFunctions;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(targets = "org.BsXinQin.kinswathe.roles.hacker.HackerComponent", remap = false)
public abstract class HackerCooldownRefreshNotificationMixin {

    @Redirect(method = "refreshWeaponCooldown", at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/class_3222;method_7353(Lnet/minecraft/class_2561;Z)V"),
            require = 0,
            remap = false
    )

    private static void watheextended$notifyWeaponCooldownRefreshOnlyToSurvivors(ServerPlayerEntity recipient, Text message, boolean overlay) {
        if (GameFunctions.isPlayerAliveAndSurvival(recipient)) {
            recipient.sendMessage(message, overlay);
        }
    }

    @Redirect(method = "refreshAbilityCooldown", at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/class_3222;method_7353(Lnet/minecraft/class_2561;Z)V"),
            require = 0,
            remap = false
    )

    private static void watheextended$notifyAbilityCooldownRefreshOnlyToSurvivors(ServerPlayerEntity recipient, Text message, boolean overlay) {
        if (GameFunctions.isPlayerAliveAndSurvival(recipient)) {
            recipient.sendMessage(message, overlay);
        }
    }

    @Redirect(method = "refreshPotionEffect", at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/class_3222;method_7353(Lnet/minecraft/class_2561;Z)V"),
            require = 0,
            remap = false
    )

    private static void watheextended$notifyPotionEffectRefreshOnlyToSurvivors(ServerPlayerEntity recipient, Text message, boolean overlay) {
        if (GameFunctions.isPlayerAliveAndSurvival(recipient)) {
            recipient.sendMessage(message, overlay);
        }
    }
}
