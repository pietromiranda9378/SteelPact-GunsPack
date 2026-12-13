package dev.steelpact.tweaks.mixin;

import com.vinlanx.explosionoverhaul.Config;
import dev.steelpact.tweaks.ExplosionOverhaulConfigPatch;
import net.minecraftforge.common.ForgeConfigSpec;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = Config.Client.class, remap = false)
public class ExplosionOverhaulClientConfigMixin {
    @Inject(method = "<init>", at = @At("RETURN"))
    private void steelpact$applyModpackClientDefaults(ForgeConfigSpec.Builder builder, CallbackInfo ci) {
        Config.Client self = (Config.Client) (Object) this;
        ExplosionOverhaulConfigPatch.overrideDefault(builder, self.glowTextureQuality, Config.Client.GlowTextureQuality.QUALITY_64);
        ExplosionOverhaulConfigPatch.overrideDefault(builder, self.particleRenderMode, Config.Client.ParticleRenderMode.VANILA);
        ExplosionOverhaulConfigPatch.overrideDefault(builder, self.particleSizeScale, 1.0);
        ExplosionOverhaulConfigPatch.overrideDefault(builder, self.firstLaunchComplete, true);
        ExplosionOverhaulConfigPatch.overrideDefault(builder, self.enableExplosionParticles, false);
        ExplosionOverhaulConfigPatch.overrideDefault(builder, self.enablePlasmaParticles, false);
        ExplosionOverhaulConfigPatch.overrideDefault(builder, self.enablePlasmaSmokeTrail, true);
        ExplosionOverhaulConfigPatch.overrideDefault(builder, self.plasmaSmokeFrequency, 0.25);
        ExplosionOverhaulConfigPatch.overrideDefault(builder, self.plasmaSmokeCount, 1);
        ExplosionOverhaulConfigPatch.overrideDefault(builder, self.enableFlashEffect, true);
        ExplosionOverhaulConfigPatch.overrideDefault(builder, self.flashMaxOpacity, 0.5);
        ExplosionOverhaulConfigPatch.overrideDefault(builder, self.enableLineSparks, false);
        ExplosionOverhaulConfigPatch.overrideDefault(builder, self.lineSparkAmountMultiplier, 1.0);
        ExplosionOverhaulConfigPatch.overrideDefault(builder, self.enableGroundDustEffect, false);
        ExplosionOverhaulConfigPatch.overrideDefault(builder, self.groundDustQuality, 1.0);
        ExplosionOverhaulConfigPatch.overrideDefault(builder, self.groundDustRaycastFrequency, 10);
        ExplosionOverhaulConfigPatch.overrideDefault(builder, self.enableGroundMistEffect, false);
        ExplosionOverhaulConfigPatch.overrideDefault(builder, self.groundMistQuality, 1.0);
        ExplosionOverhaulConfigPatch.overrideDefault(builder, self.groundMistRaycastFrequency, 10);
        ExplosionOverhaulConfigPatch.overrideDefault(builder, self.enableShockwaveEffect, false);
        ExplosionOverhaulConfigPatch.overrideDefault(builder, self.enableCameraShake, true);
        ExplosionOverhaulConfigPatch.overrideDefault(builder, self.cameraShakeAmplifier, 1.0);
        ExplosionOverhaulConfigPatch.overrideDefault(builder, self.enableWindEffect, true);
        ExplosionOverhaulConfigPatch.overrideDefault(builder, self.windSpeedMultiplier, 1.0);
        ExplosionOverhaulConfigPatch.overrideDefault(builder, self.showWindControls, false);
        ExplosionOverhaulConfigPatch.overrideDefault(builder, self.windVisualizationOpacity, 0.3);
        ExplosionOverhaulConfigPatch.overrideDefault(builder, self.enableConcussion, true);
        ExplosionOverhaulConfigPatch.overrideDefault(builder, self.concussionDurationMultiplier, 1.0);
        ExplosionOverhaulConfigPatch.overrideDefault(builder, self.concussionChanceMultiplier, 1.0);
        ExplosionOverhaulConfigPatch.overrideDefault(builder, self.enableHeartbeatPulse, true);
        ExplosionOverhaulConfigPatch.overrideDefault(builder, self.enableCameraSway, true);
        ExplosionOverhaulConfigPatch.overrideDefault(builder, self.cameraSwayIntensity, 1.0);
        ExplosionOverhaulConfigPatch.overrideDefault(builder, self.enableDeafness, true);
        ExplosionOverhaulConfigPatch.overrideDefault(builder, self.enableLowPass, true);
        ExplosionOverhaulConfigPatch.overrideDefault(builder, self.deafnessChanceMultiplier, 1.0);
        ExplosionOverhaulConfigPatch.overrideDefault(builder, self.lowPassChanceMultiplier, 1.0);
        ExplosionOverhaulConfigPatch.overrideDefault(builder, self.showHeartbeatHUD, false);
    }
}
