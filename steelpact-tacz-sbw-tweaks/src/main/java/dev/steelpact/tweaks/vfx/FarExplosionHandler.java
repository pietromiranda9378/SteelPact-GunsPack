package dev.steelpact.tweaks.vfx;

import dev.steelpact.tweaks.SteelPactTweaksMod;
import dev.steelpact.tweaks.health.TarkovHealthNet;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.level.ExplosionEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;

import java.util.HashSet;
import java.util.Set;

/**
 * Broadcasts distant explosions and affected chunk coordinates (32m–2500m)
 * so clients render large-scale far explosion VFX and immediately refresh
 * craters in Neo-Voxy LOD sections.
 */
@Mod.EventBusSubscriber(modid = SteelPactTweaksMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class FarExplosionHandler {

    private static final double MIN_DIST_SQ = 32.0 * 32.0;
    private static final double MAX_DIST_SQ = 2500.0 * 2500.0;
    private static final int MAX_CHUNKS = 16;

    private FarExplosionHandler() {}

    @SubscribeEvent
    public static void onExplosionDetonate(ExplosionEvent.Detonate event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        Explosion exp = event.getExplosion();
        Vec3 pos = exp.getPosition();

        Set<Long> chunks = new HashSet<>();
        for (BlockPos bp : event.getAffectedBlocks()) {
            if (chunks.size() >= MAX_CHUNKS) break;
            chunks.add((((long) (bp.getX() >> 4)) << 32) | ((bp.getZ() >> 4) & 0xFFFFFFFFL));
        }
        int cx = ((int) Math.floor(pos.x)) >> 4;
        int cz = ((int) Math.floor(pos.z)) >> 4;
        chunks.add((((long) cx) << 32) | (cz & 0xFFFFFFFFL));

        float radius = 3.0F;
        try {
            java.lang.reflect.Field f = Explosion.class.getDeclaredField("f_46017_"); // radius SRG
            f.setAccessible(true);
            radius = Math.max(1.5F, Math.min(24.0F, f.getFloat(exp)));
        } catch (Throwable ignored) {
            try {
                java.lang.reflect.Field f = Explosion.class.getDeclaredField("radius");
                f.setAccessible(true);
                radius = Math.max(1.5F, Math.min(24.0F, f.getFloat(exp)));
            } catch (Throwable ignored2) {}
        }

        broadcastExplosion(level, pos.x, pos.y, pos.z, radius, chunks);
    }

    public static void broadcastExplosion(ServerLevel level, double x, double y, double z,
                                          float radius, Set<Long> packedChunks) {
        int[] coords = new int[Math.min(MAX_CHUNKS, packedChunks.size()) * 2];
        int i = 0;
        for (long pk : packedChunks) {
            if (i >= coords.length) break;
            coords[i++] = (int) (pk >> 32);
            coords[i++] = (int) pk;
        }

        TarkovHealthNet.FarExplosionPacket pkt = null;
        for (ServerPlayer player : level.players()) {
            double dSq = player.distanceToSqr(x, y, z);
            // Send crater chunk refresh even within 32m–2500m (Voxy caches near & far)
            if (dSq > MAX_DIST_SQ) continue;
            if (pkt == null) {
                pkt = new TarkovHealthNet.FarExplosionPacket(x, y, z, radius, coords, dSq >= MIN_DIST_SQ);
            }
            if (dSq < MIN_DIST_SQ) {
                // Near player: only trigger Voxy ingest, don't duplicate vanilla explosion particles
                TarkovHealthNet.CHANNEL.send(
                    PacketDistributor.PLAYER.with(() -> player),
                    new TarkovHealthNet.FarExplosionPacket(x, y, z, radius, coords, false)
                );
            } else {
                TarkovHealthNet.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), pkt);
            }
        }
    }
}
