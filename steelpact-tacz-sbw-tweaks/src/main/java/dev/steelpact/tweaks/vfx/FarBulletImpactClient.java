package dev.steelpact.tweaks.vfx;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Vector3f;

/**
 * Renders lightweight, distance-scaled, force-always TaCZ bullet impact effects
 * visible up to 1500m against distant Voxy/LOD terrain.
 */
@OnlyIn(Dist.CLIENT)
public final class FarBulletImpactClient {

    private static final Vector3f COL_DIRT = new Vector3f(0.46F, 0.34F, 0.22F);
    private static final Vector3f COL_STONE = new Vector3f(0.62F, 0.62F, 0.60F);
    private static final Vector3f COL_SAND = new Vector3f(0.84F, 0.76F, 0.56F);
    private static final Vector3f COL_WOOD = new Vector3f(0.56F, 0.42F, 0.26F);
    private static final Vector3f COL_METAL = new Vector3f(1.00F, 0.74F, 0.30F);
    private static final Vector3f COL_WATER = new Vector3f(0.76F, 0.90F, 1.00F);
    private static final Vector3f COL_ENTITY = new Vector3f(0.68F, 0.14F, 0.14F);

    private FarBulletImpactClient() {
    }

    public static void spawn(double x, double y, double z,
                             float nx, float ny, float nz,
                             byte surface, byte intensity) {
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (level == null) {
            return;
        }
        Camera cam = mc.gameRenderer.getMainCamera();
        double dist = Math.sqrt(cam.getPosition().distanceToSqr(x, y, z));
        if (dist < 28.0 || dist > 1600.0) {
            return;
        }

        RandomSource rand = level.random;
        float distScale = Mth.clamp(0.85F + (float) (dist / 170.0), 0.85F, 4.0F);
        float calScale = switch (intensity) {
            case 0 -> 0.75F;
            case 2 -> 1.45F;
            case 3 -> 2.15F;
            default -> 1.05F;
        };
        float size = Mth.clamp(distScale * calScale, 0.7F, 4.0F);
        Vector3f color = switch (surface) {
            case FarBulletImpactHandler.SURF_DIRT -> COL_DIRT;
            case FarBulletImpactHandler.SURF_SAND -> COL_SAND;
            case FarBulletImpactHandler.SURF_WOOD -> COL_WOOD;
            case FarBulletImpactHandler.SURF_METAL -> COL_METAL;
            case FarBulletImpactHandler.SURF_WATER -> COL_WATER;
            case FarBulletImpactHandler.SURF_ENTITY -> COL_ENTITY;
            default -> COL_STONE;
        };

        DustParticleOptions dust = new DustParticleOptions(color, size);
        int count = switch (intensity) {
            case 0 -> 2;
            case 2 -> 5;
            case 3 -> 8;
            default -> 3;
        };

        double bx = x + nx * 0.18;
        double by = y + ny * 0.18;
        double bz = z + nz * 0.18;
        double spread = 0.08 * distScale;

        for (int i = 0; i < count; i++) {
            double ox = (rand.nextDouble() - 0.5) * spread * 3.0;
            double oy = (rand.nextDouble() - 0.5) * spread * 2.0;
            double oz = (rand.nextDouble() - 0.5) * spread * 3.0;
            double vx = nx * 0.12 + (rand.nextDouble() - 0.5) * 0.08;
            double vy = Math.max(0.06, ny * 0.18) + rand.nextDouble() * 0.12;
            double vz = nz * 0.12 + (rand.nextDouble() - 0.5) * 0.08;
            level.addAlwaysVisibleParticle(dust, true, bx + ox, by + oy, bz + oz, vx, vy, vz);
        }

        // Upward dust/smoke puff for silhouette readability against dark hills
        if (surface != FarBulletImpactHandler.SURF_ENTITY) {
            level.addAlwaysVisibleParticle(
                ParticleTypes.CAMPFIRE_COSY_SMOKE, true,
                bx, by + 0.15, bz,
                nx * 0.04, 0.07 + 0.04 * calScale, nz * 0.04
            );
        }

        // Hot spark flash for metal/vehicle impacts or .50cal+ hits
        if (surface == FarBulletImpactHandler.SURF_METAL || intensity >= 2) {
            int sparks = intensity >= 3 ? 4 : 2;
            for (int i = 0; i < sparks; i++) {
                level.addAlwaysVisibleParticle(
                    ParticleTypes.FLAME, true,
                    bx, by, bz,
                    nx * 0.16 + (rand.nextDouble() - 0.5) * 0.14,
                    ny * 0.16 + rand.nextDouble() * 0.18,
                    nz * 0.16 + (rand.nextDouble() - 0.5) * 0.14
                );
            }
        }
    }
}
