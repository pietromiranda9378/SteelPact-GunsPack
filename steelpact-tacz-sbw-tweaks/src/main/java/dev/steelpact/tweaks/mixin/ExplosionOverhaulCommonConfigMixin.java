package dev.steelpact.tweaks.mixin;

import com.vinlanx.explosionoverhaul.Config;
import dev.steelpact.tweaks.ExplosionOverhaulConfigPatch;
import net.minecraftforge.common.ForgeConfigSpec;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = Config.Common.class, remap = false)
public class ExplosionOverhaulCommonConfigMixin {
    @Inject(method = "<init>", at = @At("RETURN"))
    private void steelpact$applyModpackCommonDefaults(ForgeConfigSpec.Builder builder, CallbackInfo ci) {
        Config.Common self = (Config.Common) (Object) this;
        ExplosionOverhaulConfigPatch.overrideDefault(builder, self.enableAdvancedSoundSpeed, false);
        ExplosionOverhaulConfigPatch.overrideDefault(builder, self.enablePlayerShake, true);
        ExplosionOverhaulConfigPatch.overrideDefault(builder, self.playerShakeAmplifier, 1.0);
        ExplosionOverhaulConfigPatch.overrideDefault(builder, self.enableFallingBlocks, false);
        ExplosionOverhaulConfigPatch.overrideDefault(builder, self.enableExplosionClustering, false);
        ExplosionOverhaulConfigPatch.overrideDefault(builder, self.maxClusterPower, 100);
        ExplosionOverhaulConfigPatch.overrideDefault(builder, self.enableDripstoneFalling, true);
        ExplosionOverhaulConfigPatch.overrideDefault(builder, self.enableCraterDestruction, true);
        ExplosionOverhaulConfigPatch.overrideDefault(builder, self.enableGlassBreaking, true);
        ExplosionOverhaulConfigPatch.overrideDefault(builder, self.enableLampFlicker, true);
        ExplosionOverhaulConfigPatch.overrideDefault(builder, self.dripstoneFallingSearchRadius, 50);
        ExplosionOverhaulConfigPatch.overrideDefault(builder, self.glassBreakingIntervalTicks, 1);
        ExplosionOverhaulConfigPatch.overrideDefault(builder, self.glassBlocksPerCycle, 70);
        ExplosionOverhaulConfigPatch.overrideDefault(builder, self.craterSizeMultiplier, 1.0);
        ExplosionOverhaulConfigPatch.overrideDefault(builder, self.craterCoreRatio, 0.7);
        ExplosionOverhaulConfigPatch.overrideDefault(builder, self.enableAsyncCrater, true);
        ExplosionOverhaulConfigPatch.overrideDefault(builder, self.craterMaxThreads, 0);
        ExplosionOverhaulConfigPatch.overrideDefault(builder, self.craterApplyBlocksPerTick, 50000);
        ExplosionOverhaulConfigPatch.overrideDefault(builder, self.craterMaxFallingBlocksPerTick, 500);
        ExplosionOverhaulConfigPatch.overrideDefault(builder, self.enableDirectChunkWrites, true);
        ExplosionOverhaulConfigPatch.overrideDefault(builder, self.craterChunksPerTick, 120);
        ExplosionOverhaulConfigPatch.overrideDefault(builder, self.lampFlickerSearchRadius, 50);
        ExplosionOverhaulConfigPatch.overrideDefault(builder, self.ambient.enableAmbientExplosions, false);
        ExplosionOverhaulConfigPatch.overrideDefault(builder, self.scan.cpuUsagePercent, 75);
        ExplosionOverhaulConfigPatch.overrideDefault(builder, self.scan.enableBlockIndexing, true);
        ExplosionOverhaulConfigPatch.overrideDefault(builder, self.scan.showScanProgressHUD, true);
    }
}
