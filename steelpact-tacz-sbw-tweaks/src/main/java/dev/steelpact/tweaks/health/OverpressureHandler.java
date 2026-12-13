package dev.steelpact.tweaks.health;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.EntityMountEvent;
import net.minecraftforge.event.entity.ProjectileImpactEvent;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.ExplosionEvent;

import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Vehicle Crew Overpressure mechanic:
 * - Rapid HE hits accumulate internal pressure inside armored vehicles faster than it decays.
 * - AP hits also add smaller overpressure shock.
 * - Heavy HE (e.g. 207mm / artillery / large bombs) immediately reaches lethal overpressure (>=100),
 *   turning the crew into jelly even in one hit without destroying the vehicle.
 * - Moderate/high overpressure triggers Concussion or Vehicle Blackout ("Desmaio").
 */
public final class OverpressureHandler {
    private static final Map<UUID, Float> VEHICLE_OVERPRESSURE = new ConcurrentHashMap<>();
    private static final Map<UUID, Integer> BLACKOUT_UNTIL_TICK = new ConcurrentHashMap<>();

    private OverpressureHandler() {}

    public static boolean isServerBlackedOut(Player player) {
        if (player == null) return false;
        Integer until = BLACKOUT_UNTIL_TICK.get(player.getUUID());
        if (until == null) return false;
        if (player.tickCount >= until) {
            BLACKOUT_UNTIL_TICK.remove(player.getUUID());
            return false;
        }
        return true;
    }

    public static void onServerTick() {
        Iterator<Map.Entry<UUID, Float>> it = VEHICLE_OVERPRESSURE.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<UUID, Float> e = it.next();
            float next = e.getValue() - 0.35f; // -7.0 / sec natural venting
            if (next <= 0.0f) {
                it.remove();
            } else {
                e.setValue(next);
            }
        }
    }

    public static void onExplosionDetonate(ExplosionEvent.Detonate event) {
        if (event.getLevel().isClientSide()) return;
        Explosion exp = event.getExplosion();
        Vec3 pos = exp.getPosition();

        // Estimate radius from explosion (reflect/fallback via affected blocks & entities)
        float radius = Math.max(2.5f, estimateExplosionRadius(event));
        double searchRadius = Math.max(6.0, radius * 2.0);
        AABB box = new AABB(
            pos.x - searchRadius, pos.y - searchRadius, pos.z - searchRadius,
            pos.x + searchRadius, pos.y + searchRadius, pos.z + searchRadius
        );

        List<Entity> nearby = event.getLevel().getEntities((Entity) null, box, e -> e.isVehicle() && !e.getPassengers().isEmpty());
        for (Entity vehicle : nearby) {
            double dist = vehicle.position().distanceTo(pos);
            double falloff = Math.max(0.15, 1.0 - (dist / (searchRadius + 1.0)));

            // Scale HE overpressure by blast size:
            // Small ~2.5-3.5 (30mm/40mm HE) -> ~14-24 per direct hit (needs rapid sequence)
            // Medium ~4.0-6.0 (105-125mm HE / RPG) -> ~45-68
            // Heavy >= 7.0 (207mm / artillery / heavy bomb) -> 105-150 (1-shot crew wipe)
            float basePressure;
            if (radius >= 7.0f) {
                basePressure = 115.0f + (radius - 7.0f) * 15.0f;
            } else if (radius >= 4.0f) {
                basePressure = 35.0f + (radius - 4.0f) * 14.0f;
            } else {
                basePressure = 12.0f + Math.max(0.0f, radius - 1.5f) * 6.0f;
            }

            float added = (float) (basePressure * falloff);
            if (added >= 2.0f) {
                addVehicleOverpressure(vehicle, added);
            }
        }
    }

    public static void onProjectileImpact(ProjectileImpactEvent event) {
        if (!(event.getRayTraceResult() instanceof EntityHitResult hit)) return;
        Entity target = hit.getEntity();
        if (target.level().isClientSide() || !target.isVehicle() || target.getPassengers().isEmpty()) return;

        Projectile proj = event.getProjectile();
        String cls = proj.getClass().getName().toLowerCase(Locale.ROOT);
        double speed = proj.getDeltaMovement().length();

        // Ignore light infantry small-arms bullets for tank overpressure
        if (cls.contains("kineticbullet") && speed < 1.5) return;

        // AP / non-explosive heavy shells give smaller overpressure shock than HE
        float apPressure = 0.0f;
        if (cls.contains("cannon") || cls.contains("shell") || cls.contains("rocket") || cls.contains("missile")) {
            apPressure = 14.0f;
        } else if (cls.contains("superbwarfare") || cls.contains("berts_vehicle_pack")) {
            apPressure = 10.0f;
        } else if (cls.contains("kineticbullet") && speed >= 2.2) {
            apPressure = 4.0f; // Heavy HMG/anti-material kinetic thud
        }

        if (apPressure > 0.0f) {
            addVehicleOverpressure(target, apPressure);
        }
    }

    private static float estimateExplosionRadius(ExplosionEvent.Detonate event) {
        int blocks = event.getAffectedBlocks().size();
        if (blocks > 180) return 9.0f;
        if (blocks > 90) return 7.0f;
        if (blocks > 35) return 5.0f;
        if (blocks > 10) return 3.5f;
        return 2.6f;
    }

    private static void addVehicleOverpressure(Entity vehicle, float amount) {
        float total = Math.min(150.0f, VEHICLE_OVERPRESSURE.getOrDefault(vehicle.getUUID(), 0.0f) + amount);
        VEHICLE_OVERPRESSURE.put(vehicle.getUUID(), total);

        for (Entity passenger : vehicle.getPassengers()) {
            if (!(passenger instanceof ServerPlayer player) || !player.isAlive()) continue;
            TarkovLimbStatus status = TarkovHealthHandler.getOrCreate(player);

            if (total >= 100.0f) {
                // Lethal blast overpressure: crew turns to jelly instantly
                player.hurt(player.damageSources().explosion(null, null), 1000.0f);
            } else if (total >= 85.0f) {
                triggerBlackout(player, 5, 70, 20);
                status.concussionTicks = Math.max(status.concussionTicks, 180);
                status.setHeavyBleed(TarkovLimbStatus.BODY, true);
                player.hurt(player.damageSources().explosion(null, null), 8.0f);
            } else if (total >= 60.0f) {
                triggerBlackout(player, 5, 55, 18);
                status.concussionTicks = Math.max(status.concussionTicks, 140);
                player.hurt(player.damageSources().explosion(null, null), 2.5f);
            } else if (total >= 35.0f) {
                status.concussionTicks = Math.max(status.concussionTicks, 90);
            }
            TarkovHealthNet.sendToPlayer(player, status);
        }
    }

    private static void triggerBlackout(ServerPlayer player, int fadeIn, int hold, int fadeOut) {
        int total = fadeIn + hold + fadeOut;
        BLACKOUT_UNTIL_TICK.put(player.getUUID(), player.tickCount + fadeIn + hold);
        TarkovHealthNet.sendBlackout(player, fadeIn, hold, fadeOut);
    }

    public static void onEntityMount(EntityMountEvent event) {
        if (event.isDismounting() && event.getEntity() instanceof ServerPlayer player && isServerBlackedOut(player)) {
            event.setCanceled(true);
        }
    }

    public static void onPlayerInteract(PlayerInteractEvent event) {
        if (event.isCancelable() && isServerBlackedOut(event.getEntity())) {
            event.setCanceled(true);
        }
    }

    public static void onAttackEntity(AttackEntityEvent event) {
        if (isServerBlackedOut(event.getEntity())) {
            event.setCanceled(true);
        }
    }

    public static void onUseItemStart(LivingEntityUseItemEvent.Start event) {
        if (event.getEntity() instanceof Player p && isServerBlackedOut(p)) {
            event.setCanceled(true);
        }
    }
}
