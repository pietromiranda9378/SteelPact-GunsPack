package dev.steelpact.tweaks.mixin;

import dev.steelpact.tweaks.health.SuppressionCompatHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "ru.liko.suppressionmod.BulletSuppressionHandler", remap = false)
public abstract class BulletSuppressionHandlerMixin {
    @Shadow
    private int suppressionLevel;

    @Shadow
    private int targetLevel;

    @Inject(method = "shouldIgnoreSuppression", at = @At("HEAD"), cancellable = true)
    private void steelpact$ignoreUnderCigarette(CallbackInfoReturnable<Boolean> cir) {
        if (SuppressionCompatHandler.hasSuppressionImmunity()) {
            this.suppressionLevel = 0;
            this.targetLevel = 0;
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "onClientTick", at = @At("HEAD"))
    private void steelpact$clearOnImmunity(CallbackInfo ci) {
        if (SuppressionCompatHandler.hasSuppressionImmunity()) {
            this.suppressionLevel = 0;
            this.targetLevel = 0;
        }
    }

    @ModifyVariable(method = "addProjectileImpact", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private double steelpact$scaleProjectileSuppression(double intensity) {
        return intensity * SuppressionCompatHandler.getSuppressionScale();
    }

    @ModifyVariable(method = "addExplosionShock", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private float steelpact$scaleExplosionSuppression(float shock) {
        return shock * SuppressionCompatHandler.getSuppressionScale();
    }
}
