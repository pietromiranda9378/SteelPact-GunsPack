package dev.steelpact.tweaks;

import com.raiiiden.taczadditions.client.FreeAimHandler;
import com.raiiiden.taczadditions.client.MuzzleCache;
import com.raiiiden.taczadditions.config.TacZAdditionsConfig;
import com.tacz.guns.client.event.CameraSetupEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import org.joml.Vector3f;

/**
 * Computes the exact world-space (yawOffset, pitchOffset) matching the FINAL rendered viewmodel
 * barrel direction (MuzzleCache.muzzleForwardDirection, captured after Free Aim, GunMovement sway,
 * Strafe tilt, Recoil Kick, Gun Tuck, hand bobbing, and BedrockGunModel animations).
 *
 * Also projects between ITEM_MODEL_FOV_DYNAMICS and WORLD_FOV_DYNAMICS so shots match the barrel
 * and scope reticle pixel-for-pixel even at high scope magnification (4x, 8x, 12x, ...).
 */
public final class PhysicalBarrelAim {
    private static volatile long lastCaptureMs = 0L;
    private static volatile float capX = 0.0F;
    private static volatile float capY = 0.0F;
    private static volatile float capZ = 0.0F;

    private PhysicalBarrelAim() {}

    public static void recordCapture() {
        Vector3f v = MuzzleCache.muzzleForwardDirection;
        if (v == null || !Float.isFinite(v.x) || !Float.isFinite(v.y) || !Float.isFinite(v.z)) {
            return;
        }
        if (v.x == 0.0F && v.y == 0.0F && v.z == 0.0F) {
            return;
        }
        capX = v.x;
        capY = v.y;
        capZ = v.z;
        lastCaptureMs = System.currentTimeMillis();
    }

    /**
     * Returns [yawOffsetDeg, pitchOffsetDeg] in ServerFreeAimTracker conventions:
     *   +yawOffset = LEFT, +pitchOffset = UP.
     */
    public static float[] getWorldOffsets() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || !mc.options.getCameraType().isFirstPerson()) {
            return new float[]{0.0F, 0.0F};
        }

        double itemToWorldScale = getItemToWorldProjectionScale();
        float maxAngle = 60.0F;
        try {
            maxAngle = TacZAdditionsConfig.COMMON.freeAimMaxBulletAngle.get().floatValue();
        } catch (Throwable ignored) {
        }

        long age = System.currentTimeMillis() - lastCaptureMs;
        if (age <= 250L && (capX != 0.0F || capY != 0.0F || capZ != 0.0F)) {
            // MuzzleDirectionMixin captures Matrix4f column 2 (m20, m21, m22).
            // Matches LaserDotHandler.getBarrelDirection:
            //   left = +m.x, up = -m.y, look = +m.z * (tan(itemFov/2) / tan(worldFov/2)).
            double mx = capX;
            double my = capY;
            double mz = capZ;
            if (mz < 0.0) {
                mx = -mx;
                my = -my;
                mz = -mz;
            }
            if (mz > 1.0E-4) {
                double leftComp = mx;
                double upComp = -my;
                double lookComp = mz * itemToWorldScale;
                float yawOff = (float) Math.toDegrees(Math.atan2(leftComp, lookComp));
                float pitchOff = (float) Math.toDegrees(Math.atan2(upComp, Math.hypot(leftComp, lookComp)));
                if (Float.isFinite(yawOff) && Float.isFinite(pitchOff)) {
                    return new float[]{
                        Mth.clamp(yawOff, -maxAngle, maxAngle),
                        Mth.clamp(pitchOff, -maxAngle, maxAngle)
                    };
                }
            }
        }

        // Fallback if the gun lacks a muzzle_flash bone (project FreeAimHandler properly for scopes).
        if (!FreeAimHandler.isEnabled()) {
            return new float[]{0.0F, 0.0F};
        }
        double yr = Math.toRadians(FreeAimHandler.yawOffset());
        double pr = Math.toRadians(FreeAimHandler.pitchOffset());
        double leftComp = Math.cos(pr) * Math.sin(yr);
        double upComp = Math.sin(pr);
        double lookComp = Math.cos(pr) * Math.cos(yr) * itemToWorldScale;
        float yawOff = (float) Math.toDegrees(Math.atan2(leftComp, Math.max(1.0E-4, lookComp)));
        float pitchOff = (float) Math.toDegrees(Math.atan2(upComp, Math.hypot(leftComp, Math.max(1.0E-4, lookComp))));
        if (!Float.isFinite(yawOff) || !Float.isFinite(pitchOff)) {
            return new float[]{0.0F, 0.0F};
        }
        return new float[]{
            Mth.clamp(yawOff, -maxAngle, maxAngle),
            Mth.clamp(pitchOff, -maxAngle, maxAngle)
        };
    }

    /**
     * tan(itemModelFov / 2) / tan(worldFov / 2) — scaling forward (z) by this converts an
     * item-space barrel slope into the exact matching world-space ray inside zoomed scopes.
     */
    private static double getItemToWorldProjectionScale() {
        try {
            double itemFov = CameraSetupEvent.ITEM_MODEL_FOV_DYNAMICS.get();
            double worldFov = CameraSetupEvent.WORLD_FOV_DYNAMICS.get();
            if (itemFov <= 1.0 || worldFov <= 1.0 || !Double.isFinite(itemFov) || !Double.isFinite(worldFov)) {
                return 1.0;
            }
            double tanItem = Math.tan(Math.toRadians(itemFov * 0.5));
            double tanWorld = Math.tan(Math.toRadians(worldFov * 0.5));
            if (tanItem <= 1.0E-5 || tanWorld <= 1.0E-5) {
                return 1.0;
            }
            return tanItem / tanWorld;
        } catch (Throwable ignored) {
            return 1.0;
        }
    }
}
