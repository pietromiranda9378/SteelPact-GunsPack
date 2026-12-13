package dev.steelpact.tweaks.mixin;

import dev.steelpact.tweaks.health.TarkovHealthHandler;
import net.minecraftforge.client.event.InputEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vn.taczdof.limb.MedicalScreenRev101;

@Mixin(value = MedicalScreenRev101.class, remap = false)
public abstract class OverhaulMedicalScreenMixin {
    @Inject(method = "input", at = @At("HEAD"), cancellable = true)
    private static void steelpact$disableOldSelectionScreen(InputEvent.InteractionKeyMappingTriggered event, CallbackInfo ci) {
        if (TarkovHealthHandler.isEnabled()) {
            ci.cancel();
        }
    }
}
