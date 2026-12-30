package cat.rezelyn.watheextended.mixin.game.roles.physician;

import cat.rezelyn.watheextended.api.SoundPlayer;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.BsXinQin.kinswathe.roles.physician.PhysicianComponent;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(PhysicianComponent.class)
public abstract class PillShieldSoundMixin {

    @Shadow(remap = false)
    @Final
    private PlayerEntity player;

    @Redirect(method = "armorSound", at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/World;playSound(Lnet/minecraft/entity/player/PlayerEntity;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/sound/SoundEvent;Lnet/minecraft/sound/SoundCategory;FF)V"),
            require = 1
    )

    private void watheextended$playShieldBreak(World world,
                                               @Nullable PlayerEntity except,
                                               BlockPos pos,
                                               SoundEvent sound,
                                               SoundCategory category,
                                               float volume,
                                               float pitch) {
        SoundPlayer.atEntity(player, sound, SoundCategory.MASTER, SoundPlayer.SHIELD_VOLUME, pitch);
    }
}
