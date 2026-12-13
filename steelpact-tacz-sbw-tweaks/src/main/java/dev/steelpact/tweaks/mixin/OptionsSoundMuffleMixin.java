package dev.steelpact.tweaks.mixin;

import dev.steelpact.tweaks.health.VehicleBlackoutClient;
import net.minecraft.client.Options;
import net.minecraft.sounds.SoundSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Options.class)
public abstract class OptionsSoundMuffleMixin {
    @Inject(method = "getSoundSourceVolume", at = @At("RETURN"), cancellable = true)
    private void steelpact$muffleSoundDuringBlackout(SoundSource source, CallbackInfoReturnable<Float> cir) {
        float mult = VehicleBlackoutClient.getAudioVolumeMultiplier();
        if (mult < 0.999f) {
            cir.setReturnValue(cir.getReturnValueF() * mult);
        }
    }
}
