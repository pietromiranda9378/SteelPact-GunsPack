package dev.steelpact.tweaks.mixin;

import com.mojang.blaze3d.platform.InputConstants;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Guards InputConstants.isKeyDown(long window, int key) against negative/unknown keycodes
 * (e.g. GLFW_KEY_UNKNOWN = -1 when a player unbinds a key).
 *
 * Fixes mods like Golem-Core (dev.golem.core.client.KeyMappings.isHeld) and SuperbWarfare
 * (VehicleControlBindings) spamming GLFW error 65539 "Invalid key -1" every single frame
 * and tanking FPS down to ~10 FPS from synchronous GL error logging.
 */
@Mixin(InputConstants.class)
public abstract class InputConstantsGuardMixin {
    @Inject(method = "isKeyDown", at = @At("HEAD"), cancellable = true)
    private static void steelpact$ignoreNegativeKey(long window, int key, CallbackInfoReturnable<Boolean> cir) {
        if (key < 0) {
            cir.setReturnValue(false);
        }
    }
}
