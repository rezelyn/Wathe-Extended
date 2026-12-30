package cat.rezelyn.watheextended.mixin.game.roles.physician;

import cat.rezelyn.watheextended.WatheExtendedServerConfig;
import cat.rezelyn.watheextended.api.SoundPlayer;
import dev.doctor4t.wathe.cca.GameWorldComponent;
import dev.doctor4t.wathe.cca.PlayerPoisonComponent;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;
import org.BsXinQin.kinswathe.KinsWatheRoles;
import org.BsXinQin.kinswathe.items.MedicalKitItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MedicalKitItem.class)
public abstract class MedicalKitSelfHealMixin extends Item {

    protected MedicalKitSelfHealMixin(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity player, Hand hand) {
        return new TypedActionResult<>(watheextended$selfHeal(player), player.getStackInHand(hand));
    }

    @Inject(method = "useOnEntity", at = @At("HEAD"), cancellable = true)
    private void watheextended$selfHealWhileTargeting(ItemStack stack,
                                                      PlayerEntity player,
                                                      LivingEntity target,
                                                      Hand hand,
                                                      CallbackInfoReturnable<ActionResult> cir) {
        ActionResult result = watheextended$selfHeal(player);
        if (result != ActionResult.PASS) {
            cir.setReturnValue(result);
        }
    }

    @Unique
    private ActionResult watheextended$selfHeal(PlayerEntity player) {
        World world = player.getWorld();
        if (!player.isSneaking()) {
            return ActionResult.PASS;
        }

        boolean enabled = world.isClient
                ? WatheExtendedServerConfig.KINSWATHE_PHYSICIAN_SELF_HEAL.clientValue()
                : WatheExtendedServerConfig.KINSWATHE_PHYSICIAN_SELF_HEAL.serverValue();

        if (!enabled || !GameWorldComponent.KEY.get(world).isRole(player, KinsWatheRoles.PHYSICIAN)) {
            return ActionResult.PASS;
        }

        if (!player.isAlive() || player.isSpectator() || player.getItemCooldownManager().isCoolingDown(this)) {
            return ActionResult.FAIL;
        }

        var poison = PlayerPoisonComponent.KEY.get(player);
        if (poison.poisonTicks <= 0) {
            return ActionResult.FAIL;
        }

        if (world.isClient) {
            return ActionResult.CONSUME;
        }

        poison.poisoner = null;
        poison.reset();
        int ticks = (int) Math.clamp(WatheExtendedServerConfig.MEDICAL_KIT_COOLDOWN.serverValue() * 40L, 0, Integer.MAX_VALUE);
        if (ticks > 0) {
            player.getItemCooldownManager().set(this, ticks);
        }

        player.sendMessage(Text.translatable("tip.kinswathe.physician.medical_kit").formatted(Formatting.GREEN), true);
        watheextended$playHealSound(player);

        return ActionResult.SUCCESS;
    }

    @Redirect(method = "useOnEntity", at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/entity/player/PlayerEntity;playSound(Lnet/minecraft/sound/SoundEvent;FF)V")
    )

    private void watheextended$replaceHealSound(PlayerEntity player, SoundEvent sound, float volume, float pitch) {
        watheextended$playHealSound(player);
    }

    @Unique
    private static void watheextended$playHealSound(PlayerEntity player) {
        SoundPlayer.atEntity(player, SoundEvents.ENTITY_HORSE_ARMOR, 0.5f, 1);
    }
}
