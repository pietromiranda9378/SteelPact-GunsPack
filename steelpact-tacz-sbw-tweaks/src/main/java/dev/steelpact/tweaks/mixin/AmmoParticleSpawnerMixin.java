package dev.steelpact.tweaks.mixin;

import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.client.particle.AmmoParticleSpawner;
import com.tacz.guns.client.resource.pojo.display.ammo.AmmoParticle;
import com.tacz.guns.entity.EntityKineticBullet;
import com.tacz.guns.resource.index.CommonGunIndex;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Locale;
import java.util.Optional;
import java.util.Set;

/**
 * Removes gray smoke / vapor bullet wake trails (mycelium, smoke, poof, cloud, campfire_cosy_smoke,
 * large_smoke) from snipers, marksman rifles, rifles, SMGs, shotguns, and pistols while keeping them
 * on HMGs/MGs that already use them (e.g., suffuse:qjz171 .50 cal, rfp:m2hb) and on rockets/missiles/
 * grenades/flareguns.
 */
@Mixin(value = AmmoParticleSpawner.class, remap = false)
public abstract class AmmoParticleSpawnerMixin {

    @Unique
    private static final Set<String> SMOKE_TRAIL_PARTICLES = Set.of(
        "minecraft:mycelium",
        "minecraft:smoke",
        "minecraft:poof",
        "minecraft:cloud",
        "minecraft:campfire_cosy_smoke",
        "minecraft:large_smoke"
    );

    @Inject(
        method = "spawnParticle(Lcom/tacz/guns/entity/EntityKineticBullet;Lcom/tacz/guns/client/resource/pojo/display/ammo/AmmoParticle;)V",
        at = @At("HEAD"),
        cancellable = true
    )
    private static void steelpact$filterGrayBulletTrail(EntityKineticBullet bullet, AmmoParticle ammoParticle, CallbackInfo ci) {
        if (bullet == null || ammoParticle == null) return;
        ParticleOptions opts = ammoParticle.getParticleOptions();
        if (opts == null) return;

        ResourceLocation particleId = BuiltInRegistries.PARTICLE_TYPE.getKey(opts.getType());
        if (particleId == null || !SMOKE_TRAIL_PARTICLES.contains(particleId.toString())) {
            return;
        }

        // Preserve smoke trails on rockets, missiles, grenades, flamethrowers, flareguns
        ResourceLocation ammoId = bullet.getAmmoId();
        String a = ammoId != null ? ammoId.toString().toLowerCase(Locale.ROOT) : "";
        if (steelpact$containsAny(a, "rpg", "at4", "gustav", "fgm", "fim", "m72", "dzj", "pf98",
                "40mm", "35he", "3071", "gl30", "90mm", "rocket", "missile", "flare", "dragonbreath")) {
            return;
        }

        // Preserve gray trails on HMGs / MGs that already have them (e.g. QJZ-171 .50, M2HB, etc.)
        ResourceLocation gunId = bullet.getGunId();
        if (steelpact$isHmgOrMg(gunId)) {
            return;
        }

        ci.cancel();
    }

    @Unique
    private static boolean steelpact$isHmgOrMg(ResourceLocation gunId) {
        if (gunId == null) return false;
        String g = gunId.toString().toLowerCase(Locale.ROOT);
        if (steelpact$containsAny(g, "qjz", "qjy", "m2hb", "dshk", "kord", "nsv", "browning", "hmg", "mg338")) {
            return true;
        }
        try {
            Optional<CommonGunIndex> opt = TimelessAPI.getCommonGunIndex(gunId);
            if (opt.isPresent() && "mg".equalsIgnoreCase(opt.get().getType())) {
                return true;
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    @Unique
    private static boolean steelpact$containsAny(String s, String... tokens) {
        for (String t : tokens) {
            if (s.contains(t)) return true;
        }
        return false;
    }
}
