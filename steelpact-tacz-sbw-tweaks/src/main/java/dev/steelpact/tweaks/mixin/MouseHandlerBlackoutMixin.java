package dev.steelpact.tweaks.mixin;

import dev.steelpact.tweaks.health.VehicleBlackoutClient;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
public abstract class MouseHandlerBlackoutMixin {
    @Inject(method = "turnPlayer", at = @At("HEAD"), cancellable = true)
    private void steelpact$lockCameraDuringBlackout(CallbackInfo ci) {
        if (VehicleBlackoutClient.isBlackedOut()) {
            ci.cancel();
        }
    }
}
