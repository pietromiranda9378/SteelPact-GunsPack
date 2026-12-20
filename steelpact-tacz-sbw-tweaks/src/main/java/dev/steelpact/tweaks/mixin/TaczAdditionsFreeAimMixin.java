package dev.steelpact.tweaks.mixin;

import com.raiiiden.taczadditions.client.FreeAimHandler;
import com.raiiiden.taczadditions.config.TacZAdditionsConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Lets TaCZ Additions Free Aim follow its own client/common config directly
 * (TaCZ Overhaul Free Aim is permanently disabled).
 */
@Mixin(value = FreeAimHandler.class, remap = false)
public class TaczAdditionsFreeAimMixin {

    @Inject(method = "isEnabled", at = @At("HEAD"), cancellable = true)
    private static void steelpact$gateAdditionsFreeAim(CallbackInfoReturnable<Boolean> cir) {
        boolean clientOn = Boolean.TRUE.equals(TacZAdditionsConfig.CLIENT.freeAimEnabled.get());
        boolean commonOn = Boolean.TRUE.equals(TacZAdditionsConfig.COMMON.enableFreeAim.get());
        cir.setReturnValue(clientOn && commonOn);
    }
}
