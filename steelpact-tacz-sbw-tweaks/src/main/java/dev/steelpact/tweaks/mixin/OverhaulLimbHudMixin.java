package dev.steelpact.tweaks.mixin;

import dev.steelpact.tweaks.health.TarkovHealthHandler;
import dev.steelpact.tweaks.health.TarkovHealthHud;
import dev.steelpact.tweaks.health.TarkovHealthNet;
import net.minecraftforge.client.event.MovementInputUpdateEvent;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.client.event.ViewportEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vn.taczdof.limb.HudRev74;
import vn.taczdof.limb.LimbHud;
import vn.taczdof.limb.LimbNet;

@Mixin(value = LimbHud.class, remap = false)
public abstract class OverhaulLimbHudMixin {
    @Shadow
    static LimbNet.Snapshot current() {
        return null;
    }

    @Inject(method = "draw", at = @At("HEAD"), cancellable = true)
    private static void steelpact$drawTarkovHud(RenderGuiEvent.Post event, CallbackInfo ci) {
        if (!TarkovHealthHandler.isEnabled()) return;
        HudRev74.vignette(event);
        TarkovHealthHud.draw(event.getGuiGraphics(), current());
        ci.cancel();
    }

    @Inject(method = "input", at = @At("HEAD"), cancellable = true)
    private static void steelpact$suppressLimpInputOnPainkiller(MovementInputUpdateEvent event, CallbackInfo ci) {
        if (TarkovHealthHandler.isEnabled() && TarkovHealthNet.clientStatus().painkillerTicks > 0) {
            ci.cancel();
        }
    }

    @Inject(method = "camera", at = @At("HEAD"), cancellable = true)
    private static void steelpact$suppressCameraRollOnPainkiller(ViewportEvent.ComputeCameraAngles event, CallbackInfo ci) {
        if (TarkovHealthHandler.isEnabled() && TarkovHealthNet.clientStatus().painkillerTicks > 0) {
            ci.cancel();
        }
    }
}
