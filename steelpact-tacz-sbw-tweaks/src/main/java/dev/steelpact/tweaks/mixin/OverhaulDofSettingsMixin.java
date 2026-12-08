package dev.steelpact.tweaks.mixin;

import dev.steelpact.tweaks.TweaksConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vn.taczdof.DofSettings;

@Mixin(value = DofSettings.class, remap = false)
public abstract class OverhaulDofSettingsMixin {
    @Shadow
    public boolean fakePipEnabled;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void steelpact$disablePipByDefault(CallbackInfo ci) {
        try {
            this.fakePipEnabled = TweaksConfig.ENABLE_PIP_SCOPES.get();
        } catch (Exception ignored) {
            this.fakePipEnabled = false;
        }
    }

    @Inject(method = "load", at = @At("TAIL"))
    private void steelpact$syncPipOnLoad(CallbackInfo ci) {
        try {
            this.fakePipEnabled = TweaksConfig.ENABLE_PIP_SCOPES.get();
        } catch (Exception ignored) {
        }
    }
}
