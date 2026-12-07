package dev.steelpact.tweaks.mixin;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vn.taczdof.ExtrasScreenRev104;

@Mixin(value = ExtrasScreenRev104.class, remap = false)
public abstract class OverhaulExtrasScreenMixin {
    @Shadow
    @Final
    private static String[] LABELS;

    @Shadow
    @Final
    private static String[] SHORT;

    @Inject(method = "<clinit>", at = @At("TAIL"))
    private static void steelpact$markVoxelGoreRemoved(CallbackInfo ci) {
        if (LABELS != null && LABELS.length > 4) {
            LABELS[4] = "Voxel Gore [Removed]";
        }
        if (SHORT != null && SHORT.length > 4) {
            SHORT[4] = "Voxel Gore [Removed]";
        }
    }
}
