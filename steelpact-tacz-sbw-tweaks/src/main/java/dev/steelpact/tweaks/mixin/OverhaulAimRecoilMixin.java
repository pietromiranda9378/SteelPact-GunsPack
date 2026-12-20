package dev.steelpact.tweaks.mixin;

import com.tacz.guns.api.client.gameplay.IClientPlayerGunOperator;
import dev.steelpact.tweaks.TweaksCommonConfig;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import vn.taczdof.AimRecoilRev13;

@Mixin(value = AimRecoilRev13.class, remap = false)
public class OverhaulAimRecoilMixin {

    private static boolean isHipfire() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return false;
        try {
            return IClientPlayerGunOperator.fromLocalPlayer(mc.player).getClientAimingProgress(mc.getFrameTime()) < 0.35F;
        } catch (Throwable ignored) {
            return false;
        }
    }

    @Inject(method = "step", at = @At("HEAD"), cancellable = true)
    private static void steelpact$gateOverhaulAimRecoilStep(CallbackInfoReturnable<Boolean> cir) {
        if (!TweaksCommonConfig.isOverhaulImmersionEnabled()) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "advance", at = @At("HEAD"), cancellable = true)
    private static void steelpact$gateOverhaulAimRecoilAdvance(CallbackInfoReturnable<Boolean> cir) {
        if (!TweaksCommonConfig.isOverhaulImmersionEnabled()) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "begin", at = @At("HEAD"), cancellable = true)
    private static void steelpact$gateOverhaulAimRecoilBegin(CallbackInfo ci) {
        if (!TweaksCommonConfig.isOverhaulImmersionEnabled()) {
            ci.cancel();
        }
    }

    @Inject(method = "capture", at = @At("HEAD"), cancellable = true)
    private static void steelpact$gateOverhaulAimRecoilCapture(CallbackInfo ci) {
        if (!TweaksCommonConfig.isOverhaulImmersionEnabled()) {
            ci.cancel();
        }
    }

    @Inject(method = "rotate", at = @At("HEAD"), cancellable = true)
    private static void steelpact$preventHipfireCameraClimb(Object playerObj, double dp, double dy, CallbackInfo ci) {
        if (!TweaksCommonConfig.isOverhaulImmersionEnabled() || isHipfire()) {
            ci.cancel();
        }
    }
}
