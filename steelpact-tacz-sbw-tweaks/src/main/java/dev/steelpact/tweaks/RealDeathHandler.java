package dev.steelpact.tweaks;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraftforge.client.event.ScreenEvent;

/**
 * Port of Silvobi/RealDeath behavior for Forge 1.20.1:
 * On death, cuts to a pitch-black screen and mutes audio for a few seconds,
 * then smoothly fades out to reveal the DeathScreen.
 */
public final class RealDeathHandler {
    private static final long BLACK_HOLD_MS = 3200L;
    private static final long FADE_OUT_MS = 1200L;
    private static long deathStartedMs = -1L;
    private static boolean audioPausedByDeath = false;

    private RealDeathHandler() {}

    public static void onClientTick() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen instanceof DeathScreen) {
            if (deathStartedMs < 0L) {
                deathStartedMs = System.currentTimeMillis();
                if (!audioPausedByDeath) {
                    mc.getSoundManager().pause();
                    audioPausedByDeath = true;
                }
            } else if (audioPausedByDeath && System.currentTimeMillis() - deathStartedMs >= BLACK_HOLD_MS) {
                mc.getSoundManager().resume();
                audioPausedByDeath = false;
            }
        } else {
            if (audioPausedByDeath) {
                mc.getSoundManager().resume();
                audioPausedByDeath = false;
            }
            deathStartedMs = -1L;
        }
    }

    public static void onScreenRenderPost(ScreenEvent.Render.Post event) {
        if (!(event.getScreen() instanceof DeathScreen)) return;
        if (deathStartedMs < 0L) {
            deathStartedMs = System.currentTimeMillis();
        }
        long elapsed = System.currentTimeMillis() - deathStartedMs;
        float alpha;
        if (elapsed < BLACK_HOLD_MS) {
            alpha = 1.0f;
        } else if (elapsed < BLACK_HOLD_MS + FADE_OUT_MS) {
            alpha = 1.0f - (float) (elapsed - BLACK_HOLD_MS) / (float) FADE_OUT_MS;
        } else {
            return;
        }
        int a = Math.max(0, Math.min(255, Math.round(alpha * 255.0f)));
        if (a <= 0) return;
        GuiGraphics gg = event.getGuiGraphics();
        gg.pose().pushPose();
        gg.pose().translate(0, 0, 500);
        gg.fill(0, 0, event.getScreen().width, event.getScreen().height, (a << 24));
        gg.pose().popPose();
    }
}
