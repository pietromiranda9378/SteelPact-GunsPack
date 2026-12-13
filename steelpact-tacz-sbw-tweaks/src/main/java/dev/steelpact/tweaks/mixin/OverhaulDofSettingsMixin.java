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
    public boolean enabled;
    @Shadow
    public float lowOpacity;
    @Shadow
    public float highOpacity;
    @Shadow
    public float lowBlurPixels;
    @Shadow
    public float highBlurPixels;
    @Shadow
    public boolean fakePipEnabled;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void steelpact$disablePipAndBlurByDefault(CallbackInfo ci) {
        steelpact$clearBlur();
        try {
            this.fakePipEnabled = TweaksConfig.ENABLE_PIP_SCOPES.get();
        } catch (Exception ignored) {
            this.fakePipEnabled = false;
        }
    }

    @Inject(method = "load", at = @At("TAIL"))
    private void steelpact$syncPipAndClearBlurOnLoad(CallbackInfo ci) {
        steelpact$clearBlur();
        try {
            this.fakePipEnabled = TweaksConfig.ENABLE_PIP_SCOPES.get();
        } catch (Exception ignored) {
        }
    }

    private void steelpact$clearBlur() {
        this.enabled = false;
        this.lowOpacity = 0.0f;
        this.highOpacity = 0.0f;
        this.lowBlurPixels = 0.0f;
        this.highBlurPixels = 0.0f;
    }
}
