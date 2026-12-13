package dev.steelpact.tweaks.mixin;

import dev.steelpact.tweaks.health.TarkovHealthHandler;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vn.taczdof.limb.MedicalRev101;

@Mixin(value = MedicalRev101.class, remap = false)
public abstract class OverhaulMedicalRev101Mixin {
    @Inject(method = "noUntargetedUse", at = @At("HEAD"), cancellable = true)
    private static void steelpact$allowDirectMedicalUse(PlayerInteractEvent.RightClickItem event, CallbackInfo ci) {
        if (TarkovHealthHandler.isEnabled()) {
            ci.cancel();
        }
    }
}
