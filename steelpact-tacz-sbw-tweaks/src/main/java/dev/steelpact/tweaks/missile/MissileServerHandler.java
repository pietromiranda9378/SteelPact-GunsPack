package dev.steelpact.tweaks.missile;

import com.tacz.guns.api.event.common.GunShootEvent;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.entity.EntityKineticBullet;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;

import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class MissileServerHandler {
    public static final String TAG_ACTIVE = "sp_manpads_active";
    public static final String TAG_ACTIVE_TICK = "sp_manpads_active_tick";

    private static final Map<UUID, UUID> PLAYER_LOCKED_TARGETS = new ConcurrentHashMap<>();
    private static final Map<UUID, ActiveMissile> ACTIVE_MISSILES = new ConcurrentHashMap<>();

    private static final class ActiveMissile {
        final EntityKineticBullet bullet;
        final MissileSpec spec;
        UUID targetUuid;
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
        }
    }

    public static void clearLockedTarget(UUID playerUuid) {
        if (playerUuid != null) {
            PLAYER_LOCKED_TARGETS.remove(playerUuid);
        }
    }

    public static void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        PLAYER_LOCKED_TARGETS.remove(event.getEntity().getUUID());
    }

    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Player player = event.player;
        if (player.level().isClientSide || !(player.level() instanceof ServerLevel serverLevel)) return;

        ItemStack held = player.getMainHandItem();
        IGun iGun = IGun.getIGunOrNull(held);
        MissileSpec spec = iGun != null ? MissileSpec.get(iGun.getGunId(held)) : null;

        CompoundTag tag = player.getPersistentData();
        if (spec != null && spec.isManpads()) {
            int soundState = tag.getInt(MissileNet.TAG_SOUND_STATE);
            if (soundState == 0) {
                long now = serverLevel.getGameTime();
                if (!tag.getBoolean(TAG_ACTIVE) || now - tag.getLong(TAG_ACTIVE_TICK) >= 58L) {
                    tag.putBoolean(TAG_ACTIVE, true);
                    tag.putLong(TAG_ACTIVE_TICK, now);
                    MissileNet.stopSoundNearby(serverLevel, player.getX(), player.getY(), player.getZ(), SteelPactSounds.MANPADS_LOCKING_IN.get());
                    MissileNet.stopSoundNearby(serverLevel, player.getX(), player.getY(), player.getZ(), SteelPactSounds.MANPADS_READY_TO_FIRE.get());
                    serverLevel.playSound(null, player.getX(), player.getY(), player.getZ(),
                        SteelPactSounds.MANPADS_ACTIVE.get(), SoundSource.PLAYERS, 1.1F, 1.0F);
                }
            } else {
                tag.putBoolean(TAG_ACTIVE, true);
            }
        } else if (tag.getBoolean(TAG_ACTIVE)) {
            tag.putBoolean(TAG_ACTIVE, false);
            tag.putInt(MissileNet.TAG_SOUND_STATE, 0);
            PLAYER_LOCKED_TARGETS.remove(player.getUUID());
            MissileNet.stopAllSoundsNearby(serverLevel, player.getX(), player.getY(), player.getZ());
        } else if (spec == null) {
            PLAYER_LOCKED_TARGETS.remove(player.getUUID());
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

        if (spec.mustLock() && !PLAYER_LOCKED_TARGETS.containsKey(player.getUUID())) {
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
        UUID targetUuid = owner instanceof Player p ? PLAYER_LOCKED_TARGETS.get(p.getUUID()) : null;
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

            Entity target = serverLevel.getEntity(active.targetUuid);
            if (target == null || !target.isAlive()) {
                it.remove();
                continue;
            }

            Vec3 missilePos = bullet.position();
            Vec3 targetCenter = target.getBoundingBox().getCenter();
            double dist = missilePos.distanceTo(targetCenter);

            // Proximity fuze check
            if (active.spec.proximityFuzeRange() > 0.0 && active.ageTicks > 3 && dist <= active.spec.proximityFuzeRange()) {
                serverLevel.explode(
                    bullet,
                    missilePos.x,
                    missilePos.y,
                    missilePos.z,
                    active.spec.explosionRadius(),
                    Level.ExplosionInteraction.NONE
                );
                target.hurt(serverLevel.damageSources().explosion(bullet, bullet.getOwner()), active.spec.explosionDamage());
                bullet.discard();
                it.remove();
                continue;
            }

            Vec3 currentVel = bullet.getDeltaMovement();
            double speed = currentVel.length();
            if (speed < 0.1) {
                speed = 1.0;
                currentVel = bullet.getLookAngle().scale(speed);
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

            Vec3 desiredDir = aimPoint.subtract(missilePos).normalize();
            Vec3 currentDir = currentVel.normalize();

            double dot = Math.max(-1.0, Math.min(1.0, currentDir.dot(desiredDir)));
            double angleDeg = Math.toDegrees(Math.acos(dot));
            if (active.ageTicks > 5 && angleDeg > active.spec.maxOffAxisAngleGuidanceDeg()) {
                // Lost seeker lock
                active.targetUuid = null;
                it.remove();
                continue;
            }

            double nextSpeed = Math.min(active.spec.maxSpeed(), speed + active.spec.thrust());
            double turnAlpha = Math.min(0.45, Math.max(0.12, active.spec.navigationGain() * 0.28));
            Vec3 newDir = currentDir.scale(1.0 - turnAlpha).add(desiredDir.scale(turnAlpha)).normalize();
            Vec3 newVel = newDir.scale(nextSpeed);

            bullet.setDeltaMovement(newVel);
            bullet.hurtMarked = true;
        }
    }
}
