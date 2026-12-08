package dev.steelpact.tweaks.mixin;

import dev.steelpact.tweaks.TweaksCommonConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import vn.taczdof.AimRecoilRev13;

@Mixin(value = AimRecoilRev13.class, remap = false)
public class OverhaulAimRecoilMixin {

    @Inject(method = "step", at = @At("HEAD"), cancellable = true)
    private static void steelpact$gateOverhaulAimRecoil(CallbackInfoReturnable<Boolean> cir) {
        if (!TweaksCommonConfig.isOverhaulImmersionEnabled()) {
            cir.setReturnValue(false);
        }
    }
}
