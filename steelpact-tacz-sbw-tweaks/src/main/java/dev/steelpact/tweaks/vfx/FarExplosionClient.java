package dev.steelpact.tweaks.vfx;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Vector3f;

import java.lang.reflect.Method;

/**
 * Client-side handler for distant explosion VFX (32m–2500m) and immediate
 * Neo-Voxy LOD crater re-ingestion via VoxelIngestService.tryAutoIngestChunk.
 */
@OnlyIn(Dist.CLIENT)
public final class FarExplosionClient {

    private static final Vector3f COL_SMOKE_DARK = new Vector3f(0.18F, 0.17F, 0.16F);
    private static final Vector3f COL_DIRT_DEBRIS = new Vector3f(0.42F, 0.31F, 0.20F);

    private static volatile boolean voxyChecked = false;
    private static Method tryAutoIngestChunkMethod = null;

    private FarExplosionClient() {}

    private static void ensureVoxy() {
        if (voxyChecked) return;
        synchronized (FarExplosionClient.class) {
            if (voxyChecked) return;
            try {
                Class<?> cls = Class.forName("me.cortex.voxy.common.world.service.VoxelIngestService");
                tryAutoIngestChunkMethod = cls.getMethod("tryAutoIngestChunk", LevelChunk.class);
            } catch (Throwable ignored) {
                tryAutoIngestChunkMethod = null;
            }
            voxyChecked = true;
        }
    }

    public static void handle(double x, double y, double z, float radius,
                              int[] chunkCoords, boolean spawnParticles) {
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (level == null) return;

        // 1) Refresh affected chunks in Neo-Voxy LOD so craters appear immediately
        if (chunkCoords != null && chunkCoords.length >= 2) {
            ensureVoxy();
            if (tryAutoIngestChunkMethod != null) {
                for (int i = 0; i + 1 < chunkCoords.length; i += 2) {
                    int cx = chunkCoords[i];
                    int cz = chunkCoords[i + 1];
                    try {
                        if (level.getChunkSource().hasChunk(cx, cz)) {
                            LevelChunk chunk = level.getChunk(cx, cz);
                            tryAutoIngestChunkMethod.invoke(null, chunk);
                        }
                    } catch (Throwable ignored) {}
                }
            }
        }

        if (!spawnParticles) return;

        // 2) Render distance-scaled always-visible explosion plume up to 2500m
        Camera cam = mc.gameRenderer.getMainCamera();
        double dist = Math.sqrt(cam.getPosition().distanceToSqr(x, y, z));
        if (dist < 28.0 || dist > 2600.0) return;

        RandomSource rand = level.random;
        float distScale = Mth.clamp(1.0F + (float) (dist / 220.0), 1.0F, 4.0F);
        float radScale = Mth.clamp(radius / 3.0F, 0.6F, 3.2F);

        // Bright core flash
        int flames = (int) Mth.clamp(4 + radScale * 4, 4, 14);
        for (int i = 0; i < flames; i++) {
            double ox = (rand.nextDouble() - 0.5) * radius * 0.7;
            double oy = rand.nextDouble() * radius * 0.5;
            double oz = (rand.nextDouble() - 0.5) * radius * 0.7;
            level.addAlwaysVisibleParticle(
                ParticleTypes.FLAME, true,
                x + ox, y + oy, z + oz,
                (rand.nextDouble() - 0.5) * 0.25 * radScale,
                0.15 + rand.nextDouble() * 0.30 * radScale,
                (rand.nextDouble() - 0.5) * 0.25 * radScale
            );
        }

        // Tall smoke column visible against distant sky/mountains
        int puffs = (int) Mth.clamp(5 + radScale * 4, 5, 16);
        DustParticleOptions darkSmoke = new DustParticleOptions(COL_SMOKE_DARK, Mth.clamp(distScale * 1.4F, 1.0F, 4.0F));
        for (int i = 0; i < puffs; i++) {
            double ox = (rand.nextDouble() - 0.5) * radius * 0.9;
            double oy = rand.nextDouble() * radius * 1.1;
            double oz = (rand.nextDouble() - 0.5) * radius * 0.9;
            level.addAlwaysVisibleParticle(
                ParticleTypes.CAMPFIRE_COSY_SMOKE, true,
                x + ox, y + oy, z + oz,
                (rand.nextDouble() - 0.5) * 0.06,
                0.14 + rand.nextDouble() * 0.16 * radScale,
                (rand.nextDouble() - 0.5) * 0.06
            );
            level.addAlwaysVisibleParticle(
                darkSmoke, true,
                x + ox * 0.8, y + oy + 0.5, z + oz * 0.8,
                (rand.nextDouble() - 0.5) * 0.08,
                0.12 + rand.nextDouble() * 0.14,
                (rand.nextDouble() - 0.5) * 0.08
            );
        }

        // Dirt/debris burst
        DustParticleOptions debris = new DustParticleOptions(COL_DIRT_DEBRIS, Mth.clamp(distScale * 1.1F, 0.9F, 4.0F));
        for (int i = 0; i < 6; i++) {
            level.addAlwaysVisibleParticle(
                debris, true,
                x + (rand.nextDouble() - 0.5) * radius,
                y + 0.4,
                z + (rand.nextDouble() - 0.5) * radius,
                (rand.nextDouble() - 0.5) * 0.45 * radScale,
                0.35 + rand.nextDouble() * 0.35 * radScale,
                (rand.nextDouble() - 0.5) * 0.45 * radScale
            );
        }
    }
}
