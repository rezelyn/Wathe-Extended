package cat.rezelyn.watheextended.mixin.game;

import cat.rezelyn.watheextended.WatheExtendedServerConfig;
import cat.rezelyn.watheextended.game.ShooterPunishment;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import dev.doctor4t.wathe.cca.GameWorldComponent;
import dev.doctor4t.wathe.cca.PlayerMoodComponent;
import dev.doctor4t.wathe.network.GunShootPayload;
import dev.doctor4t.wathe.util.Scheduler;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.Slice;

@Mixin(value = GunShootPayload.Receiver.class)
public abstract class ShooterPunishmentMixin {

    private static final Identifier ALLOWLIST = Identifier.of("kinswathe", "licensed_villain");

    private static boolean canBypass(ServerPlayerEntity player) {
        var role = GameWorldComponent.KEY.get(player.getWorld()).getRole(player);
        return role != null && ALLOWLIST.equals(role.identifier());
    }

    @ModifyExpressionValue(method = "receive", slice = @Slice(from = @At(
            value = "FIELD",
            target = "Ldev/doctor4t/wathe/index/WatheItems;REVOLVER:Lnet/minecraft/item/Item;")),
            at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/item/ItemStack;isOf(Lnet/minecraft/item/Item;)Z",
            ordinal = 0)
    )

    private boolean watheextended$penalizeRevolverHit(boolean isRevolver, @Local PlayerEntity target,
                                                      @Local(argsOnly = true) ServerPlayNetworking.Context context,
                                                      @Share("spareTarget") LocalBooleanRef spareTarget) {
        if (!isRevolver || ShooterPunishment.shouldBlock(target)) return false;

        ServerPlayerEntity shooter = context.player();
        GameWorldComponent game = GameWorldComponent.KEY.get(shooter.getWorld());
        String mode = WatheExtendedServerConfig.SHOOT_INNOCENT_PUNISHMENT_MODE.serverValue();
        if (!(target instanceof ServerPlayerEntity) || !game.isInnocent(shooter) || !game.isInnocent(target)) return true;

        switch (mode) {
            case "KILL_SHOOTER", "KILL_BOTH", "PREVENT_PICKUP" -> {
                spareTarget.set("KILL_SHOOTER".equals(mode));
                ShooterPunishment.punish(shooter, "PREVENT_PICKUP".equals(mode));
                return false;
            }
            default -> { return true; }
        }
    }

    @WrapWithCondition(method = "receive", at = @At(
            value = "INVOKE",
            target = "Ldev/doctor4t/wathe/game/GameFunctions;killPlayer(Lnet/minecraft/entity/player/PlayerEntity;ZLnet/minecraft/entity/player/PlayerEntity;Lnet/minecraft/util/Identifier;)V",
            ordinal = 1)
    )

    private boolean watheextended$applyTargetHit(PlayerEntity target, boolean spawnBody, PlayerEntity killer,
                                                 Identifier reason, @Share("spareTarget") LocalBooleanRef spareTarget) {
        return !spareTarget.get();
    }

    @Redirect(method = "receive", at = @At(
            value = "INVOKE",
            target = "Ldev/doctor4t/wathe/util/Scheduler;schedule(Ljava/lang/Runnable;I)Ldev/doctor4t/wathe/util/Scheduler$ScheduledTask;")
    )

    private Scheduler.ScheduledTask watheextended$bypassShooterPunishment(Runnable task,
                                                                          int delay,
                                                                          GunShootPayload payload,
                                                                          ServerPlayNetworking.Context context) {
        ServerPlayerEntity shooter = context.player();
        if (canBypass(shooter)) {
            return Scheduler.schedule(() -> PlayerMoodComponent.KEY.get(shooter).setMood(0), delay);
        }

        return Scheduler.schedule(task, delay);
    }
}
