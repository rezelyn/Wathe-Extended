package cat.rezelyn.watheextended.client.api;

import cat.rezelyn.watheextended.client.render.hud.ability.AbilityConditions;
import cat.rezelyn.watheextended.client.render.hud.ability.AbilityTip;
import cat.rezelyn.watheextended.game.roles.avaricious.PickpocketAbility;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;
import pro.fazeclan.river.stupid_express.cca.AbilityCooldownComponent;
import pro.fazeclan.river.stupid_express.constants.SERoles;

public final class AbilityClient {

    private static KeyBinding binding;
    private static boolean inRange;

    private AbilityClient() {
    }

    public static void register() {
        var loader = FabricLoader.getInstance();
        if (loader.isModLoaded("noellesroles") || loader.isModLoaded("kinswathe")) {
            String name = loader.isModLoaded("noellesroles") ? "key.noellesroles.ability" : "key.kinswathe.ability";
            ClientLifecycleEvents.CLIENT_STARTED.register(client -> {
                for (KeyBinding key : client.options.allKeys) {
                    if (name.equals(key.getTranslationKey())) binding = key;
                }
            });
        } else {
            binding = KeyBindingHelper.registerKeyBinding(
                    new KeyBinding("key.watheextended.ability",
                    InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_F, "category.wathe.keybinds")
            );
        }

        ClientPlayNetworking.registerGlobalReceiver(
                PickpocketAbility.Range.ID, (payload, context) -> inRange = payload.inRange());

        ClientPlayConnectionEvents.DISCONNECT.register(
                (handler, client) -> inRange = false);

        HudRenderCallback.EVENT.register(
                (context, ticks) -> render(context));
    }

    public static void onPress(InputUtil.Key key) {
        if (binding == null || !KeyBindingHelper.getBoundKeyOf(binding).equals(key)) return;
        
        var client = MinecraftClient.getInstance();
        if (client.currentScreen == null
                && PickpocketAbility.isActive(client.player)
                && ClientPlayNetworking.canSend(PickpocketAbility.Use.ID)) {
            ClientPlayNetworking.send(new PickpocketAbility.Use());
        }
    }

    private static void render(DrawContext context) {
        var client = MinecraftClient.getInstance();
        if (binding == null
                || client.options.hudHidden
                || !PickpocketAbility.isActive(client.player)
                || AbilityTip.isHidden(client)) return;
        
        if (AbilityConditions.isDisabledByMood(client.player, SERoles.AVARICIOUS)) {
            AbilityTip.draw(context, client.textRenderer, AbilityTip.disabled(), 0xFFFFFF);
            return;
        }

        String key = binding.getBoundKeyLocalizedText().getString();
        int ticks = AbilityCooldownComponent.KEY.get(client.player).getCooldown();

        if (ticks > 0) {
            AbilityTip.drawNotReady(context, client.textRenderer,
                    AbilityTip.cooldown(String.valueOf(Math.ceilDiv(ticks, 20))), key, 0xFFFFFF);
        } else {
            AbilityTip.draw(context, client.textRenderer,
                    AbilityTip.ready(key, inRange), 0xFFFFFF);
        }
    }
}
