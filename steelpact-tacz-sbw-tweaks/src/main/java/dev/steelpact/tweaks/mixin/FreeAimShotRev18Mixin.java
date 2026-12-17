package dev.steelpact.tweaks.mixin;

import com.tacz.guns.api.entity.IGunOperator;
import com.tacz.guns.api.entity.ShootResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import vn.taczdof.FreeAimShotRev18;

import java.util.function.Supplier;

@Mixin(value = FreeAimShotRev18.class, remap = false)
public abstract class FreeAimShotRev18Mixin {
    @Inject(method = "shoot", at = @At("HEAD"), cancellable = true)
    private static void steelpact$zeroFreeAimDeviationInAds(
        IGunOperator op,
        Supplier<Float> pitch,
        Supplier<Float> yaw,
        long timestamp,
        float spread,
        Object other,
        CallbackInfoReturnable<ShootResult> cir
    ) {
        if (op != null && (op.getSynIsAiming() || op.getSynAimingProgress() >= 0.6f)) {
            cir.setReturnValue(op.shoot(pitch, yaw, timestamp));
        }
    }
}
