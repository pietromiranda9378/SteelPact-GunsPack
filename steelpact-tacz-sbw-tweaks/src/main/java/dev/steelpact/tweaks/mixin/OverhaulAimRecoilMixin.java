package dev.steelpact.tweaks.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import vn.taczdof.AimRecoilRev13;

/**
 * Permanently disables TaCZ Overhaul's AimRecoil/FreeAim camera rotation (TaCZ Additions handles gun recoil/free aim).
 */
@Mixin(value = AimRecoilRev13.class, remap = false)
public class OverhaulAimRecoilMixin {

    @Inject(method = "step", at = @At("HEAD"), cancellable = true)
    private static void steelpact$disableStep(CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(false);
    }

    @Inject(method = "advance", at = @At("HEAD"), cancellable = true)
    private static void steelpact$disableAdvance(CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(false);
    }

    @Inject(method = "begin", at = @At("HEAD"), cancellable = true)
    private static void steelpact$disableBegin(CallbackInfo ci) {
        ci.cancel();
    }

    @Inject(method = "capture", at = @At("HEAD"), cancellable = true)
    private static void steelpact$disableCapture(CallbackInfo ci) {
        ci.cancel();
    }

    @Inject(method = "rotate", at = @At("HEAD"), cancellable = true)
    private static void steelpact$disableRotate(Object playerObj, double dp, double dy, CallbackInfo ci) {
        ci.cancel();
    }
}
