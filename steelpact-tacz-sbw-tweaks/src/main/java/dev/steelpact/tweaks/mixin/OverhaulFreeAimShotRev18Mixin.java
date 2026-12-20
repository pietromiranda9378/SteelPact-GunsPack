package dev.steelpact.tweaks.mixin;

import com.tacz.guns.api.entity.IGunOperator;
import com.tacz.guns.api.entity.ShootResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import vn.taczdof.FreeAimShotRev18;

import java.util.function.Supplier;

/**
 * Permanently bypasses TaCZ Overhaul's FreeAimShotRev18 shot deflection so only TaCZ Additions Free Aim steers bullets.
 */
@Mixin(value = FreeAimShotRev18.class, remap = false)
public class OverhaulFreeAimShotRev18Mixin {

    @Inject(
        method = "shoot(Lcom/tacz/guns/api/entity/IGunOperator;Ljava/util/function/Supplier;Ljava/util/function/Supplier;JFLjava/lang/Object;)Lcom/tacz/guns/api/entity/ShootResult;",
        at = @At("HEAD"),
        cancellable = true
    )
    private static void steelpact$bypassOverhaulFreeAimShot(
        IGunOperator operator,
        Supplier<Float> pitch,
        Supplier<Float> yaw,
        long timestamp,
        float spread,
        Object packet,
        CallbackInfoReturnable<ShootResult> cir
    ) {
        cir.setReturnValue(operator.shoot(pitch, yaw, timestamp, spread));
    }
}
