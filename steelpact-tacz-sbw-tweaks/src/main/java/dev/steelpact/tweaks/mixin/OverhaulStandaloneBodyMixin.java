package dev.steelpact.tweaks.mixin;

import dev.steelpact.tweaks.TweaksConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import taczoverhaul.StandaloneBody;

@Mixin(value = StandaloneBody.class, remap = false)
public abstract class OverhaulStandaloneBodyMixin {
    @Inject(
        method = {"render", "beforePlayer", "beforeLiving", "afterPlayer", "afterLiving"},
        at = @At("HEAD"),
        cancellable = true
    )
    private void steelpact$gateFirstPersonBody(CallbackInfo ci) {
        if (!TweaksConfig.ENABLE_FIRST_PERSON_BODY.get()) {
            ci.cancel();
        }
    }

    @Inject(method = "ownBodyPass95", at = @At("HEAD"), cancellable = true)
    private static void steelpact$gateOwnBodyPass(CallbackInfoReturnable<Boolean> cir) {
        if (!TweaksConfig.ENABLE_FIRST_PERSON_BODY.get()) {
            cir.setReturnValue(false);
        }
    }
}
