package cat.rezelyn.watheextended.mixin.game.roles.bodymaker;

import cat.rezelyn.watheextended.api.SoundPlayer;
import com.llamalad7.mixinextras.sugar.Local;
import dev.doctor4t.wathe.entity.PlayerBodyEntity;
import dev.doctor4t.wathe.game.GameConstants;
import dev.doctor4t.wathe.index.WatheSounds;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import org.BsXinQin.kinswathe.packet.roles.BodymakerC2SPacket;
import org.BsXinQin.kinswathe.roles.bodymaker.BodymakerAbility;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(BodymakerAbility.class)
public abstract class BodymakerKillSoundMixin {

    @Redirect(method = "register", at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/entity/player/PlayerEntity;playSoundToPlayer(Lnet/minecraft/sound/SoundEvent;Lnet/minecraft/sound/SoundCategory;FF)V"),
            require = 1
    )

    private static void watheextended$playFakeKillSound(PlayerEntity player,
                                                         SoundEvent sound,
                                                         SoundCategory category,
                                                         float volume,
                                                         float pitch,
                                                         @Local(argsOnly = true) BodymakerC2SPacket packet,
                                                         @Local PlayerBodyEntity body) {
        Identifier deathReason = Identifier.of(packet.deathReason());
        boolean knife = deathReason.equals(GameConstants.DeathReasons.KNIFE);
        boolean bat = deathReason.equals(GameConstants.DeathReasons.BAT);

        if ((knife || bat) && player.getWorld() instanceof ServerWorld world) {
            Vec3d pos = new Vec3d(body.getX(), player.getEyeY(), body.getZ());
            SoundPlayer.inWorld(world, pos, knife ? WatheSounds.ITEM_KNIFE_STAB : WatheSounds.ITEM_BAT_HIT, SoundCategory.PLAYERS, knife ? 1f : 3f, 1f);
        } else if (player instanceof ServerPlayerEntity bodymaker) {
            SoundPlayer.toPlayer(bodymaker, sound, category, volume, pitch);
        }
    }
}
