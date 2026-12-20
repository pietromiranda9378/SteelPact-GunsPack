package dev.steelpact.tweaks.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import vn.taczdof.FreeAimConfig;

/**
 * Permanently disables TaCZ Overhaul's Free Aim system (TaCZ Additions Free Aim is used exclusively).
 */
@Mixin(value = FreeAimConfig.class, remap = false)
public class OverhaulFreeAimConfigMixin {

    @Inject(method = "enabled", at = @At("HEAD"), cancellable = true)
    private static void steelpact$disableOverhaulFreeAim(CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(false);
    }
}
