package dev.steelpact.tweaks.mixin;

import dev.steelpact.tweaks.health.TarkovHealthHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import vn.taczdof.limb.LimbState;

import java.util.Random;

@Mixin(value = LimbState.class, remap = false)
public abstract class OverhaulLimbStateMixin {
    @Shadow
    public int[] hp;

    @Unique
    private int steelpact$blackedMaskBeforeHeal = 0;

    @Inject(method = "healTickCost", at = @At("HEAD"))
    private void steelpact$captureBlackedLimbs(Random rng, boolean full, CallbackInfoReturnable<Integer> cir) {
        if (!TarkovHealthHandler.isEnabled() || hp == null) {
            steelpact$blackedMaskBeforeHeal = 0;
            return;
        }
        int mask = 0;
        for (int i = 0; i < Math.min(6, hp.length); i++) {
            if (hp[i] <= 0) {
                mask |= (1 << i);
            }
        }
        steelpact$blackedMaskBeforeHeal = mask;
    }

    @Inject(method = "healTickCost", at = @At("RETURN"))
    private void steelpact$keepBlackedLimbsZero(Random rng, boolean full, CallbackInfoReturnable<Integer> cir) {
        if (steelpact$blackedMaskBeforeHeal == 0 || hp == null) return;
        for (int i = 0; i < Math.min(6, hp.length); i++) {
            if ((steelpact$blackedMaskBeforeHeal & (1 << i)) != 0) {
                hp[i] = 0;
            }
        }
    }
}
