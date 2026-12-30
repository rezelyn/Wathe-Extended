package cat.rezelyn.watheextended.client.mixin.spectator;

import cat.rezelyn.watheextended.client.api.InstinctClient;
import dev.doctor4t.wathe.api.Role;
import dev.doctor4t.wathe.api.WatheRoles;
import dev.doctor4t.wathe.client.WatheClient;
import dev.doctor4t.wathe.entity.FirecrackerEntity;
import dev.doctor4t.wathe.entity.NoteEntity;
import dev.doctor4t.wathe.entity.PlayerBodyEntity;
import dev.doctor4t.wathe.game.GameFunctions;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(WatheClient.class)
public class SpectatorHighlightMixin {

    @Unique private static final int NONE = -1;
    @Unique private static final int BODY_COLOR = 0x8B0000;
    @Unique private static final int ITEM_COLOR = 0xDB9D00;

    @Inject(method = "getInstinctHighlight", at = @At("HEAD"), order = 100, cancellable = true, require = 1)
    private static void watheextended$spectatorHighlight(Entity target, CallbackInfoReturnable<Integer> cir) {
        PlayerEntity viewer = MinecraftClient.getInstance().player;
        if (viewer == null || !viewer.isSpectator()) return;

        cir.setReturnValue(InstinctClient.isActive() ? watheextended$getSpectatorColor(target) : NONE);
    }

    @Unique
    private static int watheextended$getSpectatorColor(Entity entity) {
        if (entity instanceof PlayerBodyEntity) return BODY_COLOR;
        if (entity instanceof ItemEntity || entity instanceof NoteEntity || entity instanceof FirecrackerEntity) return ITEM_COLOR;
        if (!(entity instanceof PlayerEntity target) || !GameFunctions.isPlayerAliveAndSurvival(target)) return NONE;

        Role role = WatheClient.gameComponent == null ? null : WatheClient.gameComponent.getRole(target);

        return (role == null ? WatheRoles.CIVILIAN : role).color() & 0xFFFFFF;
    }
}
