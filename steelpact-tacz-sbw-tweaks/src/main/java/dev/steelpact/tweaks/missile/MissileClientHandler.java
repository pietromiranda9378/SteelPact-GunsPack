package dev.steelpact.tweaks.missile;

import com.tacz.guns.api.entity.IGunOperator;
import com.tacz.guns.api.event.common.GunShootEvent;
import com.tacz.guns.api.item.IGun;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.event.TickEvent;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public final class MissileClientHandler {
    private static final int MANPADS_MAX_GRACE_TICKS = 14;
    private static final double LOCK_HOLD_ANGLE_MULTIPLIER = 1.45;
    private static final int AIRBORNE_MIN_CLEARANCE_BLOCKS = 2;

    private static UUID currentTargetUuid = null;
    private static String currentTargetName = "";
    private static double currentTargetDist = 0.0;
    private static int lockingTicks = 0;
    private static int lostLockTicks = 0;
    private static int lockSyncCounter = 0;
    private static boolean locked = false;
    private static MissileSpec activeSpec = null;

    private static Method sbwFarVehiclesMethod;
    private static boolean sbwFarVehiclesLookedUp = false;

    private MissileClientHandler() {}

    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        Level level = mc.level;
        if (player == null || level == null || !player.isAlive()) {
            resetLock(true);
            TweaksManpadsSoundLoop.stopAll();
            return;
        }
        if (mc.isPaused()) {
            TweaksManpadsSoundLoop.stopAll();
            return;
        }

        ItemStack held = player.getMainHandItem();
        IGun iGun = IGun.getIGunOrNull(held);
        MissileSpec spec = iGun != null ? MissileSpec.get(iGun.getGunId(held)) : null;
        activeSpec = spec;

        if (spec == null) {
            resetLock(true);
            TweaksManpadsSoundLoop.stopAll();
            return;
        }

        float aimProgress = IGunOperator.fromLivingEntity(player).getSynAimingProgress();
        float minAim = (currentTargetUuid != null) ? 0.55f : 0.7f;
        if (aimProgress < minAim) {
            resetLock(true);
            if (spec.isManpads()) {
                TweaksManpadsSoundLoop.setStage(player, 0);
            } else {
                TweaksManpadsSoundLoop.stopAll();
            }
            return;
        }

        Entity best = findBestTarget(player, level, spec);
        if (best == null) {
            if (currentTargetUuid != null) {
                lostLockTicks++;
                if (lostLockTicks <= MANPADS_MAX_GRACE_TICKS) {
                    if (spec.isManpads()) {
                        TweaksManpadsSoundLoop.setStage(player, locked ? 2 : 1);
                    }
                    return;
                }
            }
            resetLock(true);
            if (spec.isManpads()) {
                TweaksManpadsSoundLoop.setStage(player, 0);
            }
            return;
        }

        lostLockTicks = 0;

        if (currentTargetUuid == null || !currentTargetUuid.equals(best.getUUID())) {
            currentTargetUuid = best.getUUID();
            currentTargetName = best.getDisplayName().getString();
            lockingTicks = 0;
            locked = false;
            lockSyncCounter = 0;
            MissileNet.sendLockTarget(null);
        }

        currentTargetDist = player.getEyePosition().distanceTo(best.getBoundingBox().getCenter());
        lockingTicks++;

        if (lockingTicks >= spec.lockingTimeTicks()) {
            if (!locked) {
                locked = true;
                lockSyncCounter = 0;
                MissileNet.sendLockTarget(currentTargetUuid);
            } else if (++lockSyncCounter >= 10) {
                lockSyncCounter = 0;
                MissileNet.sendLockTarget(currentTargetUuid);
            }
            if (spec.isManpads()) {
                TweaksManpadsSoundLoop.setStage(player, 2);
            }
        } else {
            if (spec.isManpads()) {
                TweaksManpadsSoundLoop.setStage(player, 1);
            }
        }
    }

    public static void onGunShootClient(GunShootEvent event) {
        if (!event.getLogicalSide().isClient()) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || event.getShooter() != mc.player) return;

        ItemStack stack = event.getGunItemStack();
        IGun iGun = IGun.getIGunOrNull(stack);
        if (iGun == null) return;
        MissileSpec spec = MissileSpec.get(iGun.getGunId(stack));
        if (spec == null) return;

        if (spec.mustLock() && (!locked || currentTargetUuid == null)) {
            event.setCanceled(true);
            mc.player.displayClientMessage(
                Component.literal("Sem travamento de alvo (LOCK REQUIRED)").withStyle(ChatFormatting.RED),
                true
            );
            return;
        }

        if (locked && currentTargetUuid != null) {
            // Re-send target right on shot so the server always has it before projectile join.
            MissileNet.sendLockTarget(currentTargetUuid);
        }
    }

    public static void onRenderOverlayPost(RenderGuiOverlayEvent.Post event) {
        if (activeSpec == null) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) return;
        float aimProgress = IGunOperator.fromLivingEntity(mc.player).getSynAimingProgress();
        float minAim = (currentTargetUuid != null) ? 0.55f : 0.7f;
        if (aimProgress < minAim) return;

        GuiGraphics gg = event.getGuiGraphics();
        int sw = mc.getWindow().getGuiScaledWidth();
        int sh = mc.getWindow().getGuiScaledHeight();
        int cx = sw / 2;
        int cy = sh / 2;

        String header = activeSpec.isManpads() ? "[MANPADS]" : "[ATGM]";
        if (currentTargetUuid == null) {
            String msg = header + " SEEKING...";
            int w = mc.font.width(msg);
            gg.drawString(mc.font, msg, cx - w / 2, cy + 28, 0xFFAAAAAA, true);
            return;
        }

        int pct = Math.min(100, (int) Math.round((lockingTicks * 100.0) / Math.max(1, activeSpec.lockingTimeTicks())));
        String distStr = String.format("%.0fm", currentTargetDist);
        if (locked) {
            String msg = header + " LOCKED [" + currentTargetName + "] " + distStr;
            int w = mc.font.width(msg);
            gg.drawString(mc.font, msg, cx - w / 2, cy + 28, 0xFF33FF55, true);
        } else {
            String msg = header + " LOCKING " + pct + "% [" + currentTargetName + "] " + distStr;
            int w = mc.font.width(msg);
            gg.drawString(mc.font, msg, cx - w / 2, cy + 28, 0xFFFFAA00, true);
        }
    }

    public static void resetAllOnLogout() {
        resetLock(false);
        TweaksManpadsSoundLoop.stopAll();
        activeSpec = null;
    }

    private static void resetLock(boolean notifyServer) {
        if (currentTargetUuid != null || locked || lockingTicks > 0 || lostLockTicks > 0) {
            currentTargetUuid = null;
            currentTargetName = "";
            currentTargetDist = 0.0;
            lockingTicks = 0;
            lostLockTicks = 0;
            lockSyncCounter = 0;
            locked = false;
            if (notifyServer) {
                MissileNet.sendLockTarget(null);
            }
        }
    }

    private static Entity findBestTarget(Player player, Level level, MissileSpec spec) {
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle().normalize();
        double maxDistSqr = spec.maxLockingDistance() * spec.maxLockingDistance();

        List<Entity> candidates = new ArrayList<>();
        Set<UUID> seen = new HashSet<>();

        for (Entity e : mcEntities(level)) {
            if (e != null && seen.add(e.getUUID())) {
                candidates.add(e);
            }
        }
        for (Entity far : getSbwFarVehicles()) {
            if (far != null && seen.add(far.getUUID())) {
                candidates.add(far);
            }
        }

        // First try holding onto the currently locking/locked target with hysteresis angle.
        if (currentTargetUuid != null) {
            double holdAngle = spec.maxOffAxisAngleLockingDeg() * LOCK_HOLD_ANGLE_MULTIPLIER;
            for (Entity e : candidates) {
                if (!currentTargetUuid.equals(e.getUUID())) continue;
                if (isValidTarget(player, level, spec, e, eye, look, maxDistSqr, holdAngle)) {
                    return e;
                }
                break;
            }
        }

        Entity best = null;
        double bestAngle = spec.maxOffAxisAngleLockingDeg();

        for (Entity e : candidates) {
            if (!isValidTarget(player, level, spec, e, eye, look, maxDistSqr, bestAngle)) continue;
            double angle = offAxisAngleDeg(eye, look, e.getBoundingBox().getCenter());
            if (angle < bestAngle) {
                bestAngle = angle;
                best = e;
            }
        }
        return best;
    }

    private static boolean isValidTarget(
        Player player,
        Level level,
        MissileSpec spec,
        Entity e,
        Vec3 eye,
        Vec3 look,
        double maxDistSqr,
        double maxAngleDeg
    ) {
        if (!e.isAlive() || e == player || e == player.getVehicle() || e.isSpectator()) return false;
        if (e instanceof Projectile || e instanceof ItemEntity || e instanceof ExperienceOrb) return false;
        if (isFlareDecoy(e)) return false;

        Vec3 center = e.getBoundingBox().getCenter();
        double d2 = eye.distanceToSqr(center);
        if (d2 > maxDistSqr || d2 < 4.0) return false;

        if (offAxisAngleDeg(eye, look, center) > maxAngleDeg) return false;
        if (spec.offTheGroundOnly() && !isAirborneTarget(level, e)) return false;

        HitResult hit = level.clip(new ClipContext(eye, center, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        return hit.getType() != HitResult.Type.BLOCK;
    }

    private static double offAxisAngleDeg(Vec3 eye, Vec3 look, Vec3 targetCenter) {
        Vec3 dir = targetCenter.subtract(eye).normalize();
        double dot = Math.max(-1.0, Math.min(1.0, look.dot(dir)));
        return Math.toDegrees(Math.acos(dot));
    }

    private static boolean isFlareDecoy(Entity e) {
        String name = e.getClass().getName();
        return name.endsWith("FlareDecoyEntity") || name.contains("FlareDecoy");
    }

    private static Iterable<Entity> mcEntities(Level level) {
        if (level instanceof net.minecraft.client.multiplayer.ClientLevel cl) {
            return cl.entitiesForRendering();
        }
        return List.of();
    }

    private static boolean isAirborneTarget(Level level, Entity e) {
        if (e.onGround() || e.isInWater()) return false;
        BlockPos pos = e.blockPosition();
        if (!level.isLoaded(pos)) {
            return true;
        }
        for (int dy = 1; dy <= AIRBORNE_MIN_CLEARANCE_BLOCKS; dy++) {
            if (!level.getBlockState(pos.below(dy)).isAir()) {
                return false;
            }
        }
        return true;
    }

    private static List<Entity> getSbwFarVehicles() {
        if (!sbwFarVehiclesLookedUp) {
            sbwFarVehiclesLookedUp = true;
            try {
                Class<?> cls = Class.forName("com.atsuishio.superbwarfare.client.FarVehicleClient");
                sbwFarVehiclesMethod = cls.getMethod("getFarVehicleEntities");
            } catch (Throwable ignored) {
                sbwFarVehiclesMethod = null;
            }
        }
        if (sbwFarVehiclesMethod == null) return List.of();
        try {
            Object res = sbwFarVehiclesMethod.invoke(null);
            if (res instanceof Collection<?> col) {
                List<Entity> out = new ArrayList<>(col.size());
                for (Object o : col) {
                    if (o instanceof Entity e) out.add(e);
                }
                return out;
            }
        } catch (Throwable ignored) {}
        return List.of();
    }
}
