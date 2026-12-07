package dev.steelpact.tweaks.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import vn.taczdof.ExtrasRev104;

@Mixin(value = ExtrasRev104.class, remap = false)
public abstract class OverhaulExtrasMixin {
    @Inject(method = "gore", at = @At("HEAD"), cancellable = true)
    private static void steelpact$removeVoxelGore(CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(false);
    }

    @Inject(method = "desired", at = @At("HEAD"), cancellable = true)
    private static void steelpact$removeVoxelGoreDesired(int index, CallbackInfoReturnable<Boolean> cir) {
        if (index == 4) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "toggle", at = @At("HEAD"), cancellable = true)
    private static void steelpact$blockVoxelGoreToggle(int index, CallbackInfo ci) {
        if (index == 4) {
            ci.cancel();
        }
    }
}
