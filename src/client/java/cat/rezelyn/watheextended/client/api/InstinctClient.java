package cat.rezelyn.watheextended.client.api;

import cat.rezelyn.watheextended.client.WatheExtendedClientConfig;
import cat.rezelyn.watheextended.WatheExtendedServerConfig;


import cat.rezelyn.watheextended.client.sound.InstinctLoopSound;
import cat.rezelyn.watheextended.game.compat.InstinctAccess;
import cat.rezelyn.watheextended.index.WatheExtendedSounds;
import dev.doctor4t.wathe.client.WatheClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.sound.SoundEvent;

/**
 * Client-side Instinct state machine <br>
 * <br>
 * <b>Responsibilities:</b>
 *
 * <ul>
 *   <li>Handles the toggle / hold key
 *   <li>Drains or recharges the charge
 *   <li>Fades the HUD in and out
 *   <li>Plays the activation / deactivation audio when the active state changes
 * </ul>
 */
public final class InstinctClient {

    private static final int ZERO_BLOCK_TICKS = 60; // 3s

    private static boolean toggled;
    private static boolean keyWasDown;
    private static boolean previousActive;
    private static float spentCharge;
    private static int blockedTicks;
    private static int hudIdleTicks;
    private static float hudOpacity;

    private static InstinctLoopSound loopSound;

    private InstinctClient() {
    }

    /**
     * Charge as a 0..1 fraction of the capacity
     */
    public static float getCharge() {
        float capacity = getCapacity();
        return capacity <= 0.0f ? 1.0f : Math.max(0.0f, capacity - spentCharge) / capacity;
    }

    public static boolean shouldRenderHud() {
        return !isUnlimited() && hudOpacity > 0.0f;
    }

    public static float getHudOpacity() {
        return hudOpacity;
    }

    public static boolean canUse() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || WatheClient.instinctKeybind == null) {
            return false;
        }
        try {
            return InstinctAccess.canUse(client.player);
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static boolean isUnlimited() {
        MinecraftClient client = MinecraftClient.getInstance();
        return client.player != null
                && (client.player.isCreative()
                || client.player.isSpectator()
                || getCapacity() <= 0.0f);
    }

    public static boolean isActive() {
        if (!canActivate()) {
            return false;
        }
        return "TOGGLE".equalsIgnoreCase(WatheExtendedClientConfig.INSTINCT_MODE.get()) ? toggled : WatheClient.instinctKeybind.isPressed();
    }

    public static void resetToggle() {
        toggled = false;
    }

    /**
     * Resets all Instinct state and stops the looping ambience. Used when joining or leaving
     */
    public static void reset() {
        toggled = false;
        keyWasDown = false;
        previousActive = false;
        spentCharge = 0.0f;
        blockedTicks = 0;
        hudIdleTicks = 0;
        hudOpacity = 0.0f;

        if (loopSound != null) {
            MinecraftClient.getInstance().getSoundManager().stop(loopSound);
            loopSound = null;
        }
    }

    /**
     * Per-tick Instinct logic, call from the client tick event
     */
    public static void tick(MinecraftClient client) {
        pollKey();

        boolean activeBeforeTick = isActive();
        updateCharge(activeBeforeTick);
        boolean activeAfterTick = isActive();

        updateHud(activeBeforeTick, activeAfterTick);

        if (activeAfterTick != previousActive) {
            if (activeAfterTick) {
                startAudio(client);
            } else {
                stopAudio(client);
            }
            previousActive = activeAfterTick;
        }
    }

    private static boolean canActivate() {
        return canUse() && (isUnlimited() || (blockedTicks == 0 && spentCharge < getCapacity()));
    }

    private static float getCapacity() {
        return Math.max(0.0f, WatheExtendedServerConfig.INSTINCT_CAPACITY.clientValue());
    }

    private static float getDrainRate() {
        return Math.max(0.0f, WatheExtendedServerConfig.INSTINCT_DRAIN_RATE.clientValue());
    }

    private static float getReloadRate() {
        return Math.max(0.0f, WatheExtendedServerConfig.INSTINCT_RELOAD_RATE.clientValue());
    }

    private static void pollKey() {
        boolean keyDown = WatheClient.instinctKeybind != null && WatheClient.instinctKeybind.isPressed();
        boolean pressedThisTick = keyDown && !keyWasDown;
        keyWasDown = keyDown;

        if (!pressedThisTick || !"TOGGLE".equalsIgnoreCase(WatheExtendedClientConfig.INSTINCT_MODE.get())) {
            return;
        }
        if (toggled) {
            toggled = false;
        } else if (canActivate()) {
            toggled = true;
        }
    }

    /**
     * Drains the charge while active and recharges it otherwise. Running out blocks Instinct for {@value #ZERO_BLOCK_TICKS} ticks and switches toggled Instinct off, used to prevent the player from holding it indefinitely and causing the audio cues to repeat rapidly and basically cheesing the mechanic
     *
     * <p>Unlimited Instinct keeps the charge full
     *
     * @param active whether Instinct was active at the start of this tick
     */
    private static void updateCharge(boolean active) {
        float capacity = getCapacity();
        if (isUnlimited()) {
            spentCharge = 0.0f;
            blockedTicks = 0;
            return;
        }

        if (blockedTicks > 0) {
            blockedTicks--;
        }

        spentCharge = active
                ? Math.min(capacity, spentCharge + getDrainRate() / 20)
                : Math.max(0.0f, Math.min(spentCharge, capacity) - getReloadRate() / 20);

        if (active && spentCharge >= capacity) {
            blockedTicks = ZERO_BLOCK_TICKS;
            toggled = false;
        }
    }

    /**
     * Fades the HUD towards its target opacity. It stays visible while Instinct is active, for 20 ticks afterward, or permanently if the client is using the "always show" option
     */
    private static void updateHud(boolean activeBeforeTick, boolean activeAfterTick) {
        if (activeBeforeTick || activeAfterTick) {
            hudIdleTicks = 0;
        } else {
            hudIdleTicks = Math.min(20 + 1, hudIdleTicks + 1);
        }

        boolean shouldShowHud = !isUnlimited()
                && canUse()
                && (WatheExtendedClientConfig.ALWAYS_SHOW_INSTINCT_HUD.get()
                || activeAfterTick
                || hudIdleTicks <= 20);

        if (shouldShowHud) {
            hudOpacity = Math.min(WatheExtendedClientConfig.INSTINCT_HUD_OPACITY.get(), hudOpacity + 0.1f);
        } else {
            hudOpacity = Math.max(0.0f, hudOpacity - 0.1f);
        }
    }

    private static void startAudio(MinecraftClient client) {
        playSound(client, WatheExtendedSounds.INSTINCT_IN);

        if (loopSound == null
                || loopSound.isDone()
                || !client.getSoundManager().isPlaying(loopSound)) {
            loopSound = new InstinctLoopSound();
            client.getSoundManager().play(loopSound);
        } else {
            loopSound.fadeIn();
        }
    }

    private static void stopAudio(MinecraftClient client) {
        playSound(client, WatheExtendedSounds.INSTINCT_OUT);

        if (loopSound != null) {
            loopSound.fadeOut();
        }
    }

    // @todo: use custom sound category
    private static void playSound(MinecraftClient client, SoundEvent sound) {
        client.getSoundManager().play(PositionedSoundInstance.ambient(sound, 0.8f, 1.0f));
    }
}
