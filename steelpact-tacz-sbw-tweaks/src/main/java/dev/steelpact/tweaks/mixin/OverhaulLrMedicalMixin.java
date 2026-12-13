package dev.steelpact.tweaks.mixin;

import dev.steelpact.tweaks.health.TarkovHealthHandler;
import me.xjqsh.lrtactical.item.index.ConsumableIndex;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vn.taczdof.limb.LimbState;
import vn.taczdof.limb.LimbSystem;
import vn.taczdof.limb.LrMedical;

import java.lang.reflect.Method;

@Mixin(value = LrMedical.class, remap = false)
public abstract class OverhaulLrMedicalMixin {
    private static Method steelpact$stateMethod;

    @Inject(method = "complete", at = @At("HEAD"), cancellable = true)
    private static void steelpact$handleTarkovMedical(LivingEntity user, ConsumableIndex index, CallbackInfo ci) {
        if (!TarkovHealthHandler.isEnabled()) return;
        if (!(user instanceof ServerPlayer player) || index == null) return;

        String id = index.getId().toString();
        if ("lrtactical:amoxycillin".equals(id)) {
            // Amoxicillin is reserved for HBM radiation later; do not touch Tarkov health
            ci.cancel();
            return;
        }

        LimbState state = steelpact$getLimbState(player);
        if (state != null && TarkovHealthHandler.handleLrMedical(player, index, state)) {
            ci.cancel();
        }
    }

    private static LimbState steelpact$getLimbState(LivingEntity entity) {
        try {
            if (steelpact$stateMethod == null) {
                steelpact$stateMethod = LimbSystem.class.getDeclaredMethod("state", LivingEntity.class);
                steelpact$stateMethod.setAccessible(true);
            }
            return (LimbState) steelpact$stateMethod.invoke(null, entity);
        } catch (Exception ignored) {
            return null;
        }
    }
}
