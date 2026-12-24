package dev.steelpact.tweaks.vfx;

import com.tacz.guns.api.event.common.EntityHurtByGunEvent;
import com.tacz.guns.api.event.server.AmmoHitBlockEvent;
import com.tacz.guns.entity.EntityKineticBullet;
import dev.steelpact.tweaks.SteelPactTweaksMod;
import dev.steelpact.tweaks.health.TarkovHealthNet;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;

import java.util.Locale;

/**
 * Broadcasts lightweight, rate-limited far bullet impact effects for TaCZ projectiles
 * so players 32m–1500m away see dust plumes, stone chips, metal sparks, water splashes,
 * and entity hits against distant Voxy/LOD terrain.
 */
@Mod.EventBusSubscriber(modid = SteelPactTweaksMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class FarBulletImpactHandler {

    public static final byte SURF_DIRT = 0;
    public static final byte SURF_STONE = 1;
    public static final byte SURF_SAND = 2;
    public static final byte SURF_WOOD = 3;
    public static final byte SURF_METAL = 4;
    public static final byte SURF_WATER = 5;
    public static final byte SURF_ENTITY = 6;

    private static final double MIN_SEND_DIST_SQ = 32.0 * 32.0;
    private static final double MAX_SEND_DIST_SQ = 1500.0 * 1500.0;
    private static final int MAX_PACKETS_PER_TICK = 12;

    private static long lastGameTime = -1L;
    private static int sentThisTick = 0;

    private FarBulletImpactHandler() {
    }

    @SubscribeEvent
    public static void onAmmoHitBlock(AmmoHitBlockEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level)) {
            return;
        }
        BlockHitResult hit = event.getHitResult();
        if (hit == null) {
            return;
        }
        Vec3 loc = hit.getLocation();
        Direction face = hit.getDirection();
        float nx = face != null ? face.getStepX() : 0.0F;
        float ny = face != null ? face.getStepY() : 1.0F;
        float nz = face != null ? face.getStepZ() : 0.0F;

        byte surface = classifySurface(event.getState());
        byte intensity = classifyIntensity(event.getAmmo());
        broadcast(level, loc.x, loc.y, loc.z, nx, ny, nz, surface, intensity);
    }

    @SubscribeEvent
    public static void onEntityHurt(EntityHurtByGunEvent.Post event) {
        Entity victim = event.getHurtEntity();
        if (victim == null || !(victim.level() instanceof ServerLevel level)) {
            return;
        }
        double x = victim.getX();
        double y = victim.getY() + victim.getBbHeight() * 0.55;
        double z = victim.getZ();

        Entity bullet = event.getBullet();
        byte intensity = (bullet instanceof EntityKineticBullet ekb) ? classifyIntensity(ekb) : 1;
        String entId = BuiltInRegistries.ENTITY_TYPE.getKey(victim.getType()).toString().toLowerCase(Locale.ROOT);
        boolean isVehicle = entId.contains("superbwarfare:") || entId.contains("berts_vehicle_pack:");
        byte surface = isVehicle ? SURF_METAL : SURF_ENTITY;
        broadcast(level, x, y, z, 0.0F, 1.0F, 0.0F, surface, intensity);
    }

    private static void broadcast(ServerLevel level, double x, double y, double z,
                                  float nx, float ny, float nz, byte surface, byte intensity) {
        long now = level.getGameTime();
        if (now != lastGameTime) {
            lastGameTime = now;
            sentThisTick = 0;
        }
        if (sentThisTick >= MAX_PACKETS_PER_TICK) {
            return;
        }

        TarkovHealthNet.FarBulletImpactPacket pkt = null;
        for (ServerPlayer player : level.players()) {
            double dSq = player.distanceToSqr(x, y, z);
            if (dSq < MIN_SEND_DIST_SQ || dSq > MAX_SEND_DIST_SQ) {
                continue;
            }
            if (pkt == null) {
                pkt = new TarkovHealthNet.FarBulletImpactPacket(x, y, z, nx, ny, nz, surface, intensity);
                sentThisTick++;
            }
            TarkovHealthNet.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), pkt);
        }
    }

    private static byte classifySurface(BlockState state) {
        if (state == null || state.isAir()) {
            return SURF_STONE;
        }
        if (!state.getFluidState().isEmpty()) {
            return SURF_WATER;
        }
        ResourceLocation key = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        String p = key != null ? key.getPath().toLowerCase(Locale.ROOT) : "";
        if (p.contains("water") || p.contains("ice") || p.contains("snow")) {
            return SURF_WATER;
        }
        if (p.contains("sand") || p.contains("gravel") || p.contains("terracotta")) {
            return SURF_SAND;
        }
        SoundType st = state.getSoundType();
        if (st == SoundType.METAL || st == SoundType.ANVIL || st == SoundType.COPPER || st == SoundType.NETHERITE_BLOCK) {
            return SURF_METAL;
        }
        if (st == SoundType.WOOD || st == SoundType.BAMBOO_WOOD || st == SoundType.CHERRY_WOOD) {
            return SURF_WOOD;
        }
        if (st == SoundType.GRASS || st == SoundType.GRAVEL || st == SoundType.ROOTED_DIRT || st == SoundType.MUD) {
            return SURF_DIRT;
        }
        if (st == SoundType.SAND) {
            return SURF_SAND;
        }
        return SURF_STONE;
    }

    private static byte classifyIntensity(EntityKineticBullet ammo) {
        if (ammo == null) {
            return 1;
        }
        ResourceLocation id = ammo.getAmmoId();
        String p = id != null ? id.toString().toLowerCase(Locale.ROOT) : "";
        if (p.contains("rpg") || p.contains("40mm") || p.contains("at4") || p.contains("missile") || p.contains("rocket") || p.contains("grenade")) {
            return 3;
        }
        if (p.contains("50bmg") || p.contains("50_bmg") || p.contains("127x") || p.contains("12_7") || p.contains("145x") || p.contains("338") || p.contains("408") || p.contains("20mm") || p.contains("23mm")) {
            return 2;
        }
        if (p.contains("9x19") || p.contains("9mm") || p.contains("9x18") || p.contains("45acp") || p.contains("22lr") || p.contains("380")) {
            return 0;
        }
        return 1;
    }
}
