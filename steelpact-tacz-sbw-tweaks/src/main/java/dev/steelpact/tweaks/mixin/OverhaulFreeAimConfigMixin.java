package dev.steelpact.tweaks.mixin;

import dev.steelpact.tweaks.TweaksCommonConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import vn.taczdof.FreeAimConfig;

@Mixin(value = FreeAimConfig.class, remap = false)
public class OverhaulFreeAimConfigMixin {

    @Inject(method = "enabled", at = @At("HEAD"), cancellable = true)
    private static void steelpact$gateOverhaulFreeAim(CallbackInfoReturnable<Boolean> cir) {
        if (!TweaksCommonConfig.isOverhaulImmersionEnabled()) {
            cir.setReturnValue(false);
        }
    }
}
