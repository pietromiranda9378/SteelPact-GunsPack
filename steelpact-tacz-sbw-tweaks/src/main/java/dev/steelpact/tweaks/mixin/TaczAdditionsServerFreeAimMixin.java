package dev.steelpact.tweaks.mixin;

import dev.steelpact.tweaks.TweaksCommonConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "com.raiiiden.taczadditions.server.ServerFreeAimTracker", remap = false)
public class TaczAdditionsServerFreeAimMixin {

    @Inject(method = "isEnforced", at = @At("HEAD"), cancellable = true)
    private static void steelpact$gateServerAdditionsFreeAim(CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(TweaksCommonConfig.isAdditionsImmersionEnabled());
    }
}
