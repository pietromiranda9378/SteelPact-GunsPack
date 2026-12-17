package dev.steelpact.tweaks.mixin;

import com.tacz.guns.entity.EntityKineticBullet;
import com.tacz.guns.util.TacHitResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.HashSet;
import java.util.Set;

/**
 * Prevents EntityKineticBullet from damaging the same entity twice on a single projectile pass.
 */
@Mixin(value = EntityKineticBullet.class, remap = false)
public abstract class EntityKineticBulletDoubleHurtMixin {
    @Unique
    private Set<Integer> steelpact$hitEntities;

    @Inject(method = "onHitEntity", at = @At("HEAD"), cancellable = true)
    private void steelpact$preventDoubleHurt(TacHitResult result, Vec3 startVec, Vec3 endVec, CallbackInfo ci) {
        if (result == null) return;
        Entity hit = result.getEntity();
        if (hit == null) return;
        if (this.steelpact$hitEntities == null) {
            this.steelpact$hitEntities = new HashSet<>(4);
        }
        if (!this.steelpact$hitEntities.add(hit.getId())) {
            ci.cancel();
        }
    }
}
