package dev.steelpact.tweaks.mixin;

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
        this.fakePipEnabled = false;
    }
}
