package dev.steelpact.tweaks.mixin;

import com.atsuishio.superbwarfare.client.overlay.KillMessageOverlay;
import dev.steelpact.tweaks.TweaksConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = KillMessageOverlay.class, remap = false)
public class SbwKillMessageMixin {

    @Inject(method = "shouldRender()Z", at = @At("HEAD"), cancellable = true)
    private void steelpact$hideSbwKillfeed(CallbackInfoReturnable<Boolean> cir) {
        if (TweaksConfig.HIDE_SBW_KILLFEED.get()) {
            cir.setReturnValue(false);
        }
    }
}
