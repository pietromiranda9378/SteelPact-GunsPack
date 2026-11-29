package dev.steelpact.tweaks.mixin;

import com.atsuishio.superbwarfare.client.overlay.RenderContext;
import com.atsuishio.superbwarfare.client.overlay.VehicleCrosshairOverlay;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.GunProp;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = VehicleCrosshairOverlay.class, remap = false)
public class VehicleCrosshairOverlayMixin {

    @Shadow
    private static float scopeScale;

    @Inject(method = "render(Lcom/atsuishio/superbwarfare/client/overlay/RenderContext;)V", at = @At("HEAD"))
    private void sbwWtAim$fillTapGunsightBlackBorders(RenderContext context, CallbackInfo ci) {
        LocalPlayer player = context.getPlayer();
        if (player == null || !(player.getVehicle() instanceof VehicleEntity vehicle)) {
            return;
        }
        CameraType camType = Minecraft.getInstance().options.getCameraType();
        if (camType != CameraType.FIRST_PERSON && !ClientEventHandler.zoomVehicle) {
            return;
        }
        int seatIndex = vehicle.getSeatIndex(player);
        GunData gunData = vehicle.getGunData(seatIndex);
        if (gunData == null) {
            return;
        }

        String crosshair = gunData.get(GunProp.CROSSHAIR);
        if (crosshair == null || "@Empty".equals(crosshair)) {
            return;
        }
        if (ClientEventHandler.zoomVehicle) {
            String zooming = gunData.get(GunProp.CROSSHAIR_ZOOMING);
            if (zooming != null && !"@Empty".equals(zooming)) {
                crosshair = zooming;
            }
        }
        if (!crosshair.contains("tap_") || crosshair.contains("tap_jetcas")) {
            return;
        }

        float nextScale = Mth.lerp(context.getPartialTick(), scopeScale, 1.0f);
        int sw = context.getScreenWidth();
        int sh = context.getScreenHeight();
        int size = Mth.floor(Math.min(sw, sh) * nextScale);
        int x = (sw - size) / 2;
        int y = (sh - size) / 2;

        GuiGraphics gg = context.getGuiGraphics();
        int black = 0xFF000000;
        if (x > 0) {
            gg.fill(0, 0, x, sh, black);
            gg.fill(x + size, 0, sw, sh, black);
        }
        if (y > 0) {
            gg.fill(0, 0, sw, y, black);
            gg.fill(0, y + size, sw, sh, black);
        }
    }
}
