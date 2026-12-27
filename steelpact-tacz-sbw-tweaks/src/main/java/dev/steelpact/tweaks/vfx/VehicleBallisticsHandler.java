package dev.steelpact.tweaks.vfx;

import dev.steelpact.tweaks.SteelPactTweaksMod;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.ProjectileImpactEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.lang.reflect.Method;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Vehicle autocannon / tank cannon AP & HE block destruction and penetration,
 * integrated with TaCZ Overhaul's persistent BlockHpData damage system and
 * Voxy far explosion/crater sync.
 *
 * Rules:
 *   - AP / APFSDS / AP-T / API: pierces at 2x .50cal penetration strength, destroying
 *     the struck block (unless unbreakable/heavy bunker) and punching through up to
 *     2 blocks (autocannon 20–40mm) or 4 blocks (MBT 100–125mm), damaging entities behind cover.
 *   - HE / HE-T / HEI / FRAG: detonates on impact with NO penetration, damaging blocks
 *     in a blast radius via BlockHpData and shattering the inner core.
 */
@Mod.EventBusSubscriber(modid = SteelPactTweaksMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class VehicleBallisticsHandler {

    private static volatile boolean bpInit = false;
    private static Method blockHpGetMethod;
    private static Method blockHpDamageMethod;

    private VehicleBallisticsHandler() {}

    private static void ensureBlockHp() {
        if (bpInit) return;
        synchronized (VehicleBallisticsHandler.class) {
            if (bpInit) return;
            try {
                Class<?> cls = Class.forName("vn.persistentballistics.BlockHpData");
                blockHpGetMethod = cls.getMethod("get", ServerLevel.class);
                blockHpDamageMethod = cls.getMethod("damage", BlockPos.class, String.class, int.class, int.class);
            } catch (Throwable ignored) {
            }
            bpInit = true;
        }
    }

    @SubscribeEvent
    public static void onProjectileImpact(ProjectileImpactEvent event) {
        Projectile proj = event.getProjectile();
        if (proj == null || !(proj.level() instanceof ServerLevel level)) return;
        HitResult hit = event.getRayTraceResult();
        if (!(hit instanceof BlockHitResult bhr) || hit.getType() != HitResult.Type.BLOCK) return;

        String clsName = proj.getClass().getName();
        String entId = BuiltInRegistries.ENTITY_TYPE.getKey(proj.getType()).toString().toLowerCase(Locale.ROOT);
        boolean isSmallCannon = clsName.contains("SmallCannonShellEntity") || entId.contains("small_cannon_shell");
        boolean isLargeCannon = clsName.contains("CannonShellEntity") && !isSmallCannon || entId.contains("cannon_shell");
        if (!isSmallCannon && !isLargeCannon) return;

        ShellKind kind = classifyShell(proj, isLargeCannon);
        BlockPos startPos = bhr.getBlockPos();
        Vec3 dir = proj.getDeltaMovement();
        if (dir.lengthSqr() < 1.0E-4) {
            dir = bhr.getLocation().subtract(proj.position());
        }
        if (dir.lengthSqr() < 1.0E-6) return;
        dir = dir.normalize();

        Set<Long> affectedChunks = new HashSet<>();
        if (kind == ShellKind.AP) {
            handleApPenetration(level, proj, startPos, bhr.getLocation(), dir, isLargeCannon, affectedChunks);
        } else {
            handleHeBlast(level, proj, bhr.getLocation(), isLargeCannon, affectedChunks);
        }

        if (!affectedChunks.isEmpty()) {
            float visualRadius = kind == ShellKind.AP
                ? (isLargeCannon ? 2.4F : 1.5F)
                : (isLargeCannon ? 4.8F : 2.8F);
            FarExplosionHandler.broadcastExplosion(
                level, bhr.getLocation().x, bhr.getLocation().y, bhr.getLocation().z,
                visualRadius, affectedChunks
            );
        }
    }

    private enum ShellKind { AP, HE }

    private static ShellKind classifyShell(Projectile proj, boolean isLargeCannon) {
        try {
            if (isLargeCannon) {
                Method m = proj.getClass().getMethod("getShellType");
                Object t = m.invoke(proj);
                if (t != null) {
                    String s = t.toString().toUpperCase(Locale.ROOT);
                    if (s.contains("AP") || s.contains("SABOT") || s.contains("KE")) return ShellKind.AP;
                    if (s.contains("HE") || s.contains("HEAT") || s.contains("FRAG") || s.contains("SHRAPNEL")) return ShellKind.HE;
                }
            }
        } catch (Throwable ignored) {}

        CompoundTag nbt = proj.getPersistentData();
        String tagHint = (nbt.getString("ShellType") + " " + nbt.getString("AmmoName") + " " + nbt.getString("Type")).toLowerCase(Locale.ROOT);
        if (containsAny(tagHint, "apfsds", "apds", "aphe", "ap-t", "api", "3ubr", "3bm", "m791", "m829", "m919", "sabot", "armor_piercing")) {
            return ShellKind.AP;
        }
        if (containsAny(tagHint, "he", "hei", "he-t", "3uof", "3of", "m792", "m107", "frag", "hesh", "heat", "explosive")) {
            return ShellKind.HE;
        }
        // Default: small autocannon shells often default AP; large cannon shells inspect explosion radius
        return isLargeCannon ? ShellKind.HE : ShellKind.AP;
    }

    private static void handleApPenetration(ServerLevel level, Projectile proj,
                                            BlockPos startPos, Vec3 hitLoc, Vec3 dir,
                                            boolean isLargeCannon, Set<Long> affectedChunks) {
        ensureBlockHp();
        // Double .50cal penetration baseline:
        // .50cal in TaCZ Overhaul deals ~60–100 block HP dmg; autocannon AP deals 2x (180–220),
        // tank APFSDS deals ~480 across up to 4 blocks.
        int maxBlocks = isLargeCannon ? 4 : 2;
        int baseBlockDmg = isLargeCannon ? 480 : 200;
        float maxResDestroy = isLargeCannon ? 18.0F : 9.0F;
        float behindCoverDmg = isLargeCannon ? 45.0F : 18.0F;

        double step = 0.65;
        int pierced = 0;
        long lastPosKey = Long.MIN_VALUE;
        for (int i = 0; i < 10 && pierced < maxBlocks; i++) {
            Vec3 sample = (i == 0) ? Vec3.atCenterOf(startPos) : hitLoc.add(dir.scale(i * step));
            BlockPos bp = BlockPos.containing(sample);
            long key = bp.asLong();
            if (key == lastPosKey) continue;
            lastPosKey = key;

            BlockState state = level.getBlockState(bp);
            if (state.isAir() || !state.getFluidState().isEmpty()) continue;

            float speed = state.getDestroySpeed(level, bp);
            if (speed < 0.0F) break; // unbreakable (bedrock, barrier)
            float res = state.getBlock().getExplosionResistance();

            boolean destroyed = false;
            if (res <= maxResDestroy) {
                level.destroyBlock(bp, false, proj.getOwner());
                destroyed = true;
            } else if (blockHpGetMethod != null && blockHpDamageMethod != null) {
                try {
                    Object data = blockHpGetMethod.invoke(null, level);
                    if (data != null) {
                        int maxHp = Math.max(120, Math.round(res * 24.0F));
                        blockHpDamageMethod.invoke(data, bp, "ap_autocannon", baseBlockDmg, maxHp);
                        if (baseBlockDmg >= maxHp) {
                            level.destroyBlock(bp, false, proj.getOwner());
                            destroyed = true;
                        }
                    }
                } catch (Throwable ignored) {}
            }
            affectedChunks.add(packChunk(bp.getX() >> 4, bp.getZ() >> 4));
            pierced++;

            if (!destroyed && res > maxResDestroy * 1.6F) {
                break; // stopped by heavy reinforced bunker
            }
        }

        // Spalling / over-penetration cone hitting entities right behind cover
        Vec3 exit = hitLoc.add(dir.scale(Math.max(1.0, pierced) * 0.9));
        AABB cone = new AABB(hitLoc, exit).inflate(0.85);
        List<LivingEntity> victims = level.getEntitiesOfClass(LivingEntity.class, cone, Entity::isAlive);
        for (LivingEntity v : victims) {
            if (v == proj.getOwner()) continue;
            v.hurt(level.damageSources().indirectMagic(proj, proj.getOwner()), behindCoverDmg);
        }
    }

    private static void handleHeBlast(ServerLevel level, Projectile proj,
                                      Vec3 hitLoc, boolean isLargeCannon, Set<Long> affectedChunks) {
        ensureBlockHp();
        // HE explodes ON IMPACT with ZERO penetration — damages/destroys blocks in a sphere.
        double radius = isLargeCannon ? 3.8 : 2.2;
        double coreRadius = isLargeCannon ? 2.2 : 1.3;
        float maxResDestroy = isLargeCannon ? 12.0F : 6.5F;
        int outerDmg = isLargeCannon ? 260 : 120;

        int rCeil = (int) Math.ceil(radius);
        BlockPos center = BlockPos.containing(hitLoc);
        BlockPos.MutableBlockPos mpos = new BlockPos.MutableBlockPos();
        Object hpData = null;
        if (blockHpGetMethod != null) {
            try { hpData = blockHpGetMethod.invoke(null, level); } catch (Throwable ignored) {}
        }

        for (int dx = -rCeil; dx <= rCeil; dx++) {
            for (int dy = -rCeil; dy <= rCeil; dy++) {
                for (int dz = -rCeil; dz <= rCeil; dz++) {
                    double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
                    if (dist > radius) continue;
                    mpos.set(center.getX() + dx, center.getY() + dy, center.getZ() + dz);
                    BlockState state = level.getBlockState(mpos);
                    if (state.isAir() || state.getBlock() == Blocks.WATER || state.getBlock() == Blocks.LAVA) continue;
                    float speed = state.getDestroySpeed(level, mpos);
                    if (speed < 0.0F) continue;
                    float res = state.getBlock().getExplosionResistance();

                    if (dist <= coreRadius && res <= maxResDestroy) {
                        level.destroyBlock(mpos, false, proj.getOwner());
                        affectedChunks.add(packChunk(mpos.getX() >> 4, mpos.getZ() >> 4));
                    } else if (hpData != null && blockHpDamageMethod != null && res <= maxResDestroy * 2.5F) {
                        try {
                            int maxHp = Math.max(80, Math.round(res * 18.0F));
                            int scaledDmg = Math.max(20, (int) (outerDmg * (1.0 - dist / (radius + 0.5))));
                            blockHpDamageMethod.invoke(hpData, mpos.immutable(), "he_blast", scaledDmg, maxHp);
                            if (scaledDmg >= maxHp) {
                                level.destroyBlock(mpos, false, proj.getOwner());
                                affectedChunks.add(packChunk(mpos.getX() >> 4, mpos.getZ() >> 4));
                            }
                        } catch (Throwable ignored) {}
                    }
                }
            }
        }
    }

    private static long packChunk(int cx, int cz) {
        return (((long) cx) << 32) | (cz & 0xFFFFFFFFL);
    }

    private static boolean containsAny(String s, String... tokens) {
        for (String t : tokens) {
            if (s.contains(t)) return true;
        }
        return false;
    }
}
