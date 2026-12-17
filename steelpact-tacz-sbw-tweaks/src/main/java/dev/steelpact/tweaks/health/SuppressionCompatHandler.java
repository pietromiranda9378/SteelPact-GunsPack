package dev.steelpact.tweaks.health;

import net.minecraft.client.Minecraft;

/**
 * Client-side bridge between Tarkov Health, Cigarettes (3s suppression immunity),
 * Vehicle Blackout, and TaCZ/SBW SuppressionMod.
 */
public final class SuppressionCompatHandler {
    private static int suppressionImmunityTicks = 0;

    private SuppressionCompatHandler() {}

    public static void grantImmunity(int ticks) {
        if (ticks > suppressionImmunityTicks) {
            suppressionImmunityTicks = ticks;
        }
    }

    public static boolean hasSuppressionImmunity() {
        return suppressionImmunityTicks > 0;
    }

    public static void onClientTick() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.isPaused()) return;
        if (mc.player == null || !mc.player.isAlive()) {
            suppressionImmunityTicks = 0;
            return;
        }
        if (suppressionImmunityTicks > 0) {
            suppressionImmunityTicks--;
        }
    }

    public static float getSuppressionScale() {
        if (hasSuppressionImmunity()) {
            return 0.0f;
        }
        if (TarkovHealthNet.clientStatus().painkillerTicks > 0) {
            return 0.45f;
        }
        return 1.0f;
    }
}
