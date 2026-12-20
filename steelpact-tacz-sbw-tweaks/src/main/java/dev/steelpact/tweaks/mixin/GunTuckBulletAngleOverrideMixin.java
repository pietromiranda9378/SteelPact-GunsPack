package dev.steelpact.tweaks.mixin;

import com.raiiiden.taczadditions.mixin.GunTuckBulletAngleMixin;
import com.raiiiden.taczadditions.server.ServerFreeAimTracker;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.function.Supplier;

/**
 * Prevents double-counting Gun Tuck upward pitch on the server: PhysicalBarrelAim already
 * captures Gun Tuck directly from the rendered viewmodel PoseStack.
 */
@Mixin(value = GunTuckBulletAngleMixin.class, remap = false)
public class GunTuckBulletAngleOverrideMixin {

    @Inject(method = "taczadditions$applyTuckPitch", at = @At("HEAD"), cancellable = true)
    private void steelpact$skipDoubleTuckPitch(Supplier<Float> original, CallbackInfoReturnable<Supplier<Float>> cir) {
        if (ServerFreeAimTracker.isEnforced()) {
            cir.setReturnValue(original);
        }
    }
}
