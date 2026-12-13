package dev.steelpact.tweaks.mixin;

import dev.steelpact.tweaks.TweaksCommonConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import vn.taczdof.extras.ExtraOptions;

@Mixin(value = ExtraOptions.class, remap = false)
public abstract class OverhaulExtraOptionsMixin {
    @Inject(method = "enabled", at = @At("HEAD"), cancellable = true)
    private static void steelpact$gateExtraOption(String key, CallbackInfoReturnable<Boolean> cir) {
        if ("reloadWhileSprinting".equals(key)) {
            try {
                cir.setReturnValue(TweaksCommonConfig.OVERHAUL_RELOAD_WHILE_SPRINTING.get());
            } catch (Exception ignored) {
                cir.setReturnValue(false);
            }
        }
    }
}
