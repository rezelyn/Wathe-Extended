package cat.rezelyn.watheextended.mixin.fix;

import cat.rezelyn.watheextended.WatheExtendedServerConfig;
import cat.rezelyn.watheextended.game.RoleWelcomeAnnouncement;
import dev.doctor4t.wathe.api.Role;
import dev.doctor4t.wathe.api.WatheRoles;
import dev.doctor4t.wathe.cca.GameWorldComponent;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * <b>Fix:</b> Prevents Neutral-to-Killer role conversions from assigning a Killer role that is
 * disabled in the config
 *
 * <p>If the assigned role is disabled, the player is given a random enabled Killer role instead
 */
@Mixin(GameWorldComponent.class)
public abstract class DisabledKillerRoleConversionMixin {

    @Unique
    private static boolean watheextended$fixing = false;

    @Shadow
    public abstract void addRole(PlayerEntity player, Role role);

    @Shadow
    public abstract List<?> getAllKillerTeamPlayers();

    @Inject(method = "addRole(Lnet/minecraft/entity/player/PlayerEntity;Ldev/doctor4t/wathe/api/Role;)V", at = @At("RETURN"))
    private void watheextended$fixDisabledKillerConversion(PlayerEntity player, Role role, CallbackInfo ci) {
        if (watheextended$fixing) return;
        if (!role.canUseKiller()) return;

        Identifier id = role.identifier();
        if (id == null) return;

        List<String> disabled;
        try {
            disabled = WatheExtendedServerConfig.disabledRolesOnServer();
        } catch (Throwable ignored) {
            return;
        }

        if (!disabled.contains(id.toString()) && !disabled.contains(id.getPath())) return;
        if (!(player instanceof ServerPlayerEntity serverPlayer)) return;

        List<Role> enabled = new ArrayList<>(WatheRoles.ROLES);
        enabled.removeIf(remove -> {
                    Identifier roleId = remove.identifier();
                    return !remove.canUseKiller()
                            || roleId == null
                            || disabled.contains(roleId.toString())
                            || disabled.contains(roleId.getPath());
                });

        Collections.shuffle(enabled);
        Role replacement = enabled.isEmpty() ? WatheRoles.KILLER : enabled.getFirst();

        watheextended$fixing = true;
        try {
            addRole(player, replacement);
        } finally {
            watheextended$fixing = false;
        }

        RoleWelcomeAnnouncement.sendForAssignedRole(serverPlayer, (GameWorldComponent) (Object) this);
    }
}
