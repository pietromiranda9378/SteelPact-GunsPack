package dev.steelpact.tweaks.mixin;

import com.raiiiden.taczadditions.config.TacZAdditionsConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Keeps server-side Free Aim bullet deflection enabled whenever TaCZ Additions Free Aim is enabled,
 * independent of the removed TaCZ Overhaul Free Aim toggle.
 */
@Mixin(targets = "com.raiiiden.taczadditions.server.ServerFreeAimTracker", remap = false)
public class TaczAdditionsServerFreeAimMixin {

    @Inject(method = "isEnforced", at = @At("HEAD"), cancellable = true)
    private static void steelpact$gateServerAdditionsFreeAim(CallbackInfoReturnable<Boolean> cir) {
        boolean on = Boolean.TRUE.equals(TacZAdditionsConfig.COMMON.enableFreeAim.get())
            && Boolean.TRUE.equals(TacZAdditionsConfig.COMMON.freeAimAffectsBulletAngle.get());
        cir.setReturnValue(on);
    }
}
