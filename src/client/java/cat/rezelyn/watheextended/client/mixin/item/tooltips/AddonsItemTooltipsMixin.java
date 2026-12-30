package cat.rezelyn.watheextended.client.mixin.item.tooltips;

import cat.rezelyn.watheextended.WatheExtendedServerConfig;
import cat.rezelyn.watheextended.client.render.hud.AddonItemTooltips;
import dev.doctor4t.wathe.index.WatheItems;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.function.Consumer;

@Environment(EnvType.CLIENT)
@Mixin(value = ItemStack.class, priority = 2000)
public class AddonsItemTooltipsMixin {

    @Unique
    private static int getCooldownSeconds(Identifier id) {
        return switch (id.getNamespace()) {

            case "kinswathe" -> switch (id.getPath()) {
                case "sulfuric_acid_barrel" -> WatheExtendedServerConfig.SULFURIC_ACID_BARREL_COOLDOWN.clientValue();
                case "hunting_knife" -> WatheExtendedServerConfig.HUNTING_KNIFE_COOLDOWN.clientValue();
                case "medical_kit" -> WatheExtendedServerConfig.MEDICAL_KIT_COOLDOWN.clientValue();
                case "pan" -> WatheExtendedServerConfig.PAN_COOLDOWN.clientValue();
                case "poison_injector" -> WatheExtendedServerConfig.POISON_INJECTOR_COOLDOWN.clientValue();
                case "pill" -> WatheExtendedServerConfig.tooltipPillCooldown();
                case "blowgun" -> WatheExtendedServerConfig.BLOWGUN_COOLDOWN.clientValue();
                case "knockout_drug" -> WatheExtendedServerConfig.KNOCKOUT_DRUG_COOLDOWN.clientValue();
                case "capture_device" -> WatheExtendedServerConfig.CAPTURE_DEVICE_COOLDOWN.clientValue();
                case "wrench" -> WatheExtendedServerConfig.WRENCH_COOLDOWN.clientValue();
                case "icon_power_restoration" -> WatheExtendedServerConfig.POWER_RESTORATION_COOLDOWN.clientValue();
                case "icon_weapon_cooldown_refresh" -> WatheExtendedServerConfig.REFRESH_WEAPON_COOLDOWN_COOLDOWN.clientValue();
                case "icon_ability_cooldown_refresh" -> WatheExtendedServerConfig.REFRESH_ABILITY_COOLDOWN_COOLDOWN.clientValue();
                case "icon_potion_effect_refresh" -> WatheExtendedServerConfig.REFRESH_POTION_EFFECT_COOLDOWN.clientValue();
                default -> -1;
            };

            case "stupid_express" -> switch (id.getPath()) {
                case "jerry_can" -> {
                    int value = WatheExtendedServerConfig.STUPIDEXPRESS_JERRY_CAN_COOLDOWN.clientValue();
                    yield value > 0 ? value : dynamicJerryCanCooldown();
                }
                case "lighter" -> {
                    int value = WatheExtendedServerConfig.STUPIDEXPRESS_LIGHTER_COOLDOWN.clientValue();
                    if (value > 0) yield value;
                    int jerrycan = WatheExtendedServerConfig.STUPIDEXPRESS_JERRY_CAN_COOLDOWN.clientValue();
                    yield jerrycan > 0 ? jerrycan : dynamicJerryCanCooldown();
                }
                default -> -1;
            };

            case "starexpress" -> "tape".equals(id.getPath()) ? WatheExtendedServerConfig.STAREXPRESS_TAPE_COOLDOWN.clientValue() : -1;
            default -> -1;
        };
    }

    @Unique
    private static int dynamicJerryCanCooldown() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null) return 20;
        int playerCount = client.world.getPlayers().size();
        return Math.max(20, (int) (45 - 1.66 * playerCount));
    }

    @Unique
    private static String formatCooldown(int time) {
        String second = Text.translatable(time == 1
                        ? "tooltip.watheextended.item.cooldown.second"
                        : "tooltip.watheextended.item.cooldown.seconds")
                .getString();

        if (time < 60) return time + " " + second;
        int minutes = time / 60;

        String minute = Text.translatable(minutes == 1
                        ? "tooltip.watheextended.item.cooldown.minute"
                        : "tooltip.watheextended.item.cooldown.minutes")
                .getString();

        String text = minutes + " " + minute;

        int remaining = time % 60;
        if (remaining == 0) return text;

        String seconds = Text.translatable(remaining == 1
                        ? "tooltip.watheextended.item.cooldown.second"
                        : "tooltip.watheextended.item.cooldown.seconds")
                .getString();

        return text + " " + remaining + " " + seconds;
    }

    @Unique
    private static String formatCooldownShort(int time) {
        if (time < 60) return time + "s";
        int minutes = time / 60;
        int remaining = time % 60;
        return remaining == 0 ? minutes + "m" : minutes + "m" + remaining + "s";
    }

    @Inject(method = "appendAttributeModifiersTooltip", at = @At("HEAD"), cancellable = true)
    private void watheextended$hideAttributeTooltip(Consumer<Text> consumer, PlayerEntity player, CallbackInfo ci) {
        if (((ItemStack) (Object) this).isOf(WatheItems.BAT)) ci.cancel();
    }

    @Inject(method = "getTooltip", at = @At("RETURN"))
    private void watheextended$addModTooltips(
            Item.TooltipContext context,
            @Nullable PlayerEntity player,
            TooltipType type,
            CallbackInfoReturnable<List<Text>> cir) {
        List<Text> lines = cir.getReturnValue();
        if (lines.isEmpty()) return;

        Item item = ((ItemStack) (Object) this).getItem();
        Identifier id = Registries.ITEM.getId(item);
        if (!AddonItemTooltips.hasDescription(id)) return;

        boolean kin = id.getNamespace().equals("kinswathe");
        PlayerEntity viewer = kin ? MinecraftClient.getInstance().player : player;
        if (viewer != null && viewer.getItemCooldownManager().isCoolingDown(item)) {
            if (kin) return;
            var cooldowns = (ItemCooldownManagerAccessor) viewer.getItemCooldownManager();
            var entry = cooldowns.watheextended$getCooldownEntries().get(item);
            int seconds = Math.ceilDiv(entry.watheextended$getEndTick() - cooldowns.watheextended$getTick(), 20);
            lines.add(Text.empty());
            lines.add(Text.translatable("tooltip.watheextended.item.cooldown.active", formatCooldownShort(seconds))
                    .styled(style -> style.withColor(0xC90000)));
            return;
        }

        int seconds = getCooldownSeconds(id);
        if (seconds > 0) {
            lines.add(Text.empty());
            lines.add(Text.translatable("tooltip.watheextended.item.cooldown", formatCooldown(seconds))
                    .formatted(Formatting.DARK_GRAY));
        }
    }
}
