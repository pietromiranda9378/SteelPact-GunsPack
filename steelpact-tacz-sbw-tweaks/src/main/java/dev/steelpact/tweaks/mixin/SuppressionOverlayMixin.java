package dev.steelpact.tweaks.mixin;

import dev.steelpact.tweaks.health.SuppressionCompatHandler;
import dev.steelpact.tweaks.health.VehicleBlackoutClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "ru.liko.suppressionmod.SuppressionOverlay", remap = false)
public abstract class SuppressionOverlayMixin {
    @Inject(method = "onRenderGui", at = @At("HEAD"), cancellable = true)
    private static void steelpact$skipOverlayOnBlackoutOrCigarette(CallbackInfo ci) {
        if (VehicleBlackoutClient.isBlackedOut() || SuppressionCompatHandler.hasSuppressionImmunity()) {
            ci.cancel();
        }
    }
}
