package dev.steelpact.tweaks.health;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.sounds.SoundSource;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.MovementInputUpdateEvent;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;

/**
 * Client-side blackout ("desmaio") effect for tank/vehicle overpressure:
 * - Very fast fade-in to solid black
 * - Muffled game audio (scales down all sound categories)
 * - Locks camera, movement, and interactions until fade-out
 */
public final class VehicleBlackoutClient {
    private static int fadeInTicks = 0;
    private static int holdTicks = 0;
    private static int fadeOutTicks = 0;
    private static int elapsedTicks = 0;
    private static float currentAlpha = 0.0f;
    private static boolean active = false;
    private static boolean updatingSound = false;

    private VehicleBlackoutClient() {}

    public static void trigger(int fadeIn, int hold, int fadeOut) {
        fadeInTicks = Math.max(1, fadeIn);
        holdTicks = Math.max(1, hold);
        fadeOutTicks = Math.max(1, fadeOut);
        elapsedTicks = 0;
        active = true;
        currentAlpha = 0.1f;
        refreshMasterAudioVolume();
    }

    public static boolean isBlackedOut() {
        return active && currentAlpha > 0.15f;
    }

    public static float getAudioVolumeMultiplier() {
        if (!active || currentAlpha <= 0.001f) return 1.0f;
        return Math.max(0.05f, 1.0f - 0.95f * currentAlpha);
    }

    public static void onClientTick() {
        if (!active) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || !mc.player.isAlive()) {
            reset();
            return;
        }
        elapsedTicks++;
        int total = fadeInTicks + holdTicks + fadeOutTicks;
        if (elapsedTicks >= total) {
            reset();
            return;
        }
        if (elapsedTicks <= fadeInTicks) {
            currentAlpha = (float) elapsedTicks / (float) fadeInTicks;
        } else if (elapsedTicks <= fadeInTicks + holdTicks) {
            currentAlpha = 1.0f;
        } else {
            int outElapsed = elapsedTicks - fadeInTicks - holdTicks;
            currentAlpha = Math.max(0.0f, 1.0f - (float) outElapsed / (float) fadeOutTicks);
        }
        refreshMasterAudioVolume();
    }

    private static void reset() {
        active = false;
        currentAlpha = 0.0f;
        elapsedTicks = 0;
        refreshMasterAudioVolume();
    }

    private static void refreshMasterAudioVolume() {
        if (updatingSound) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.options == null || mc.getSoundManager() == null) return;
        updatingSound = true;
        try {
            mc.getSoundManager().updateSourceVolume(SoundSource.MASTER, mc.options.getSoundSourceVolume(SoundSource.MASTER));
        } catch (Throwable ignored) {
        } finally {
            updatingSound = false;
        }
    }

    public static void onRenderOverlayPost(RenderGuiOverlayEvent.Post event) {
        if (!active || currentAlpha <= 0.005f) return;
        // Render once per frame after hotbar/vignette
        if (!"minecraft:hotbar".equals(event.getOverlay().id().toString())) return;
        int a = Math.max(0, Math.min(255, Math.round(currentAlpha * 255.0f)));
        if (a <= 0) return;
        GuiGraphics gg = event.getGuiGraphics();
        gg.pose().pushPose();
        gg.pose().translate(0, 0, 450);
        gg.fill(0, 0, event.getWindow().getGuiScaledWidth(), event.getWindow().getGuiScaledHeight(), (a << 24));
        gg.pose().popPose();
    }

    public static void onMovementInput(MovementInputUpdateEvent event) {
        if (!isBlackedOut()) return;
        event.getInput().forwardImpulse = 0.0f;
        event.getInput().leftImpulse = 0.0f;
        event.getInput().up = false;
        event.getInput().down = false;
        event.getInput().left = false;
        event.getInput().right = false;
        event.getInput().jumping = false;
        event.getInput().shiftKeyDown = false;
    }

    public static void onInteractionKey(InputEvent.InteractionKeyMappingTriggered event) {
        if (isBlackedOut()) {
            event.setSwingHand(false);
            event.setCanceled(true);
        }
    }
}
