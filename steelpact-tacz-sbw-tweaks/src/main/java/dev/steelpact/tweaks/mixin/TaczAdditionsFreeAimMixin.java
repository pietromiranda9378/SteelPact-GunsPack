package dev.steelpact.tweaks.mixin;

import com.raiiiden.taczadditions.client.FreeAimHandler;
import dev.steelpact.tweaks.TweaksCommonConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = FreeAimHandler.class, remap = false)
public class TaczAdditionsFreeAimMixin {

    @Inject(method = "isEnabled", at = @At("HEAD"), cancellable = true)
    private static void steelpact$gateAdditionsFreeAim(CallbackInfoReturnable<Boolean> cir) {
        if (!TweaksCommonConfig.isAdditionsImmersionEnabled()) {
            cir.setReturnValue(false);
        }
    }
}
