package dev.steelpact.tweaks.missile;

import com.tacz.guns.api.event.common.GunShootEvent;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.entity.EntityKineticBullet;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;

import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class MissileServerHandler {
    public static final String TAG_ACTIVE = "sp_manpads_active";
    public static final String TAG_ACTIVE_TICK = "sp_manpads_active_tick";

    private static final double FLARE_SCAN_RADIUS = 44.0;
    private static final double FLARE_TARGET_RADIUS = 24.0;
    private static final double FLARE_CONE_DEG = 115.0;
    private static final long LOCK_GRACE_MS = 1200L;

    private static final Map<UUID, UUID> PLAYER_LOCKED_TARGETS = new ConcurrentHashMap<>();
    private static final Map<UUID, LockGraceEntry> PLAYER_LAST_LOCKS = new ConcurrentHashMap<>();
    private static final Map<UUID, ActiveMissile> ACTIVE_MISSILES = new ConcurrentHashMap<>();

    private static Class<?> flareDecoyClass;
    private static boolean flareDecoyLookedUp = false;

    private record LockGraceEntry(UUID targetUuid, long expiryMs) {}

    private static final class ActiveMissile {
        final EntityKineticBullet bullet;
        final MissileSpec spec;
        UUID targetUuid;
        boolean distracted = false;
        int ageTicks = 0;

        ActiveMissile(EntityKineticBullet bullet, MissileSpec spec, UUID targetUuid) {
            this.bullet = bullet;
            this.spec = spec;
            this.targetUuid = targetUuid;
        }
    }

    private MissileServerHandler() {}

    public static void setLockedTarget(UUID playerUuid, UUID targetUuid) {
        if (playerUuid != null && targetUuid != null) {
            PLAYER_LOCKED_TARGETS.put(playerUuid, targetUuid);
            PLAYER_LAST_LOCKS.put(playerUuid, new LockGraceEntry(targetUuid, System.currentTimeMillis() + LOCK_GRACE_MS));
        }
    }

    public static void clearLockedTarget(UUID playerUuid) {
        if (playerUuid != null) {
            UUID prev = PLAYER_LOCKED_TARGETS.remove(playerUuid);
            if (prev != null) {
                PLAYER_LAST_LOCKS.put(playerUuid, new LockGraceEntry(prev, System.currentTimeMillis() + LOCK_GRACE_MS));
            }
        }
    }

    private static UUID resolveLockedTargetForShot(UUID playerUuid) {
        UUID active = PLAYER_LOCKED_TARGETS.get(playerUuid);
        if (active != null) return active;
        LockGraceEntry grace = PLAYER_LAST_LOCKS.get(playerUuid);
        if (grace != null && grace.expiryMs() >= System.currentTimeMillis()) {
            return grace.targetUuid();
        }
        return null;
    }

    public static void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        UUID id = event.getEntity().getUUID();
        PLAYER_LOCKED_TARGETS.remove(id);
        PLAYER_LAST_LOCKS.remove(id);
    }

    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Player player = event.player;
        if (player.level().isClientSide || !(player.level() instanceof ServerLevel serverLevel)) return;

        ItemStack held = player.getMainHandItem();
        IGun iGun = IGun.getIGunOrNull(held);
        MissileSpec spec = iGun != null ? MissileSpec.get(iGun.getGunId(held)) : null;

        CompoundTag tag = player.getPersistentData();
        if (spec == null) {
            if (tag.getBoolean(TAG_ACTIVE)) {
                tag.putBoolean(TAG_ACTIVE, false);
                tag.putInt(MissileNet.TAG_SOUND_STATE, 0);
                MissileNet.stopAllSoundsNearby(serverLevel, player.getX(), player.getY(), player.getZ());
            }
            PLAYER_LOCKED_TARGETS.remove(player.getUUID());
        } else if (spec.isManpads()) {
            // Audio loops seamlessly client-side via TweaksManpadsSoundLoop; do not spam server playSound.
            tag.putBoolean(TAG_ACTIVE, true);
        }
    }

    public static void onGunShoot(GunShootEvent event) {
        if (event.getLogicalSide().isClient()) return;
        LivingEntity shooter = event.getShooter();
        if (!(shooter instanceof Player player)) return;

        ItemStack gunStack = event.getGunItemStack();
        IGun iGun = IGun.getIGunOrNull(gunStack);
        if (iGun == null) return;
        MissileSpec spec = MissileSpec.get(iGun.getGunId(gunStack));
        if (spec == null) return;

        if (spec.mustLock() && resolveLockedTargetForShot(player.getUUID()) == null) {
            event.setCanceled(true);
            player.displayClientMessage(
                Component.literal("Travamento de alvo obrigatório (LOCK REQUIRED)").withStyle(ChatFormatting.RED),
                true
            );
        }
    }

    public static void onEntityJoinLevel(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide) return;
        if (!(event.getEntity() instanceof EntityKineticBullet bullet)) return;
        MissileSpec spec = MissileSpec.get(bullet.getGunId());
        if (spec == null) return;

        bullet.setNoGravity(true);
        Entity owner = bullet.getOwner();
        UUID targetUuid = owner instanceof Player p ? resolveLockedTargetForShot(p.getUUID()) : null;
        if (targetUuid != null) {
            ACTIVE_MISSILES.put(bullet.getUUID(), new ActiveMissile(bullet, spec, targetUuid));
        }
    }

    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (!(event.level instanceof ServerLevel serverLevel)) return;
        if (ACTIVE_MISSILES.isEmpty()) return;

        Iterator<Map.Entry<UUID, ActiveMissile>> it = ACTIVE_MISSILES.entrySet().iterator();
        while (it.hasNext()) {
            ActiveMissile active = it.next().getValue();
            EntityKineticBullet bullet = active.bullet;
            if (bullet.level() != serverLevel) continue;
            if (!bullet.isAlive() || bullet.isRemoved() || active.targetUuid == null) {
                it.remove();
                continue;
            }

            active.ageTicks++;
            if (active.ageTicks > active.spec.fuelTicks()) {
                bullet.setNoGravity(false);
                it.remove();
                continue;
            }

            Vec3 missilePos = bullet.position();
            Vec3 currentVel = bullet.getDeltaMovement();
            double speed = currentVel.length();
            if (speed < 0.1) {
                speed = 1.0;
                currentVel = bullet.getLookAngle().scale(speed);
            }
            Vec3 currentDir = currentVel.normalize();

            Entity target = serverLevel.getEntity(active.targetUuid);
            if (target == null || !target.isAlive()) {
                if (active.distracted) {
                    active.distracted = false;
                }
                it.remove();
                continue;
            }

            // Countermeasure flare distraction for MANPADS missiles.
            if (active.spec.isManpads() && !active.distracted && active.ageTicks >= 2) {
                Entity flare = findDistractingFlare(serverLevel, missilePos, currentDir, target.getBoundingBox().getCenter());
                if (flare != null) {
                    active.targetUuid = flare.getUUID();
                    active.distracted = true;
                    target = flare;
                }
            }

            AABB targetBox = target.getBoundingBox();
            Vec3 targetCenter = targetBox.getCenter();
            double dist = missilePos.distanceTo(targetCenter);

            // Proximity fuze check against target bounding box (catches large aircraft wings/fuselage).
            if (active.spec.proximityFuzeRange() > 0.0 && active.ageTicks > 3
                && targetBox.inflate(active.spec.proximityFuzeRange()).contains(missilePos)) {
                serverLevel.explode(
                    bullet,
                    missilePos.x,
                    missilePos.y,
                    missilePos.z,
                    active.spec.explosionRadius(),
                    Level.ExplosionInteraction.NONE
                );
                if (!active.distracted) {
                    target.hurt(serverLevel.damageSources().explosion(bullet, bullet.getOwner()), active.spec.explosionDamage());
                } else {
                    target.discard();
                }
                bullet.discard();
                it.remove();
                continue;
            }

            // Predict lead position
            double timeToGo = dist / Math.max(speed, active.spec.maxSpeed());
            Vec3 aimPoint = targetCenter.add(target.getDeltaMovement().scale(Math.min(timeToGo, 12.0)));

            // Top-attack profile for ATGM (FGM-172)
            if (active.spec.flightProfile() == MissileSpec.FlightProfile.TOP_ATTACK) {
                double horizDist = Math.hypot(targetCenter.x - missilePos.x, targetCenter.z - missilePos.z);
                if (horizDist > 22.0) {
                    aimPoint = new Vec3(aimPoint.x, targetCenter.y + 18.0, aimPoint.z);
                }
            }

            Vec3 diff = aimPoint.subtract(missilePos);
            if (diff.lengthSqr() < 1.0E-6) continue;
            Vec3 desiredDir = diff.normalize();

            double dot = Math.max(-1.0, Math.min(1.0, currentDir.dot(desiredDir)));
            double angleDeg = Math.toDegrees(Math.acos(dot));
            if (active.ageTicks > 6 && !active.distracted && angleDeg > active.spec.maxOffAxisAngleGuidanceDeg()) {
                active.targetUuid = null;
                it.remove();
                continue;
            }

            double nextSpeed = Math.min(active.spec.maxSpeed(), speed + active.spec.thrust());
            double baseTurn = active.spec.navigationGain() * 0.34;
            double turnAlpha = active.distracted ? 0.62 : Math.min(0.58, Math.max(0.22, baseTurn));
            Vec3 newDir = currentDir.scale(1.0 - turnAlpha).add(desiredDir.scale(turnAlpha)).normalize();
            Vec3 newVel = newDir.scale(nextSpeed);

            bullet.setNoGravity(true);
            bullet.setDeltaMovement(newVel);
            double horiz = Math.hypot(newDir.x, newDir.z);
            float yaw = (float) (Mth.atan2(newDir.x, newDir.z) * (180.0 / Math.PI));
            float pitch = (float) (Mth.atan2(newDir.y, horiz) * (180.0 / Math.PI));
            bullet.setYRot(yaw);
            bullet.setXRot(pitch);
            bullet.yRotO = yaw;
            bullet.xRotO = pitch;
            bullet.hurtMarked = true;
        }
    }

    private static Entity findDistractingFlare(ServerLevel level, Vec3 missilePos, Vec3 missileDir, Vec3 targetPos) {
        AABB missileBox = new AABB(missilePos, missilePos).inflate(FLARE_SCAN_RADIUS);
        AABB targetBox = new AABB(targetPos, targetPos).inflate(FLARE_TARGET_RADIUS);
        Entity best = null;
        double bestScore = Double.MAX_VALUE;

        List<Entity> candidates = level.getEntitiesOfClass(Entity.class, missileBox.minmax(targetBox), MissileServerHandler::isFlareEntity);
        for (Entity flare : candidates) {
            if (!flare.isAlive() || flare.isRemoved()) continue;
            Vec3 flarePos = flare.getBoundingBox().getCenter();
            double distMissile = flarePos.distanceTo(missilePos);
            double distTarget = flarePos.distanceTo(targetPos);
            if (distMissile > FLARE_SCAN_RADIUS && distTarget > FLARE_TARGET_RADIUS) continue;

            Vec3 toFlare = flarePos.subtract(missilePos);
            if (toFlare.lengthSqr() < 1.0E-6) continue;
            double dot = Math.max(-1.0, Math.min(1.0, missileDir.dot(toFlare.normalize())));
            double angle = Math.toDegrees(Math.acos(dot));
            if (angle > FLARE_CONE_DEG) continue;

            double score = distMissile + distTarget * 0.5;
            if (score < bestScore) {
                bestScore = score;
                best = flare;
            }
        }
        return best;
    }

    private static boolean isFlareEntity(Entity e) {
        if (!flareDecoyLookedUp) {
            flareDecoyLookedUp = true;
            try {
                flareDecoyClass = Class.forName("com.atsuishio.superbwarfare.entity.projectile.FlareDecoyEntity");
            } catch (Throwable ignored) {
                flareDecoyClass = null;
            }
        }
        if (flareDecoyClass != null && flareDecoyClass.isInstance(e)) {
            return true;
        }
        String name = e.getClass().getName();
        return name.endsWith("FlareDecoyEntity") || name.contains("FlareDecoy");
    }
}
