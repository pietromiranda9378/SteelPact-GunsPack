package dev.steelpact.tweaks.mixin;

import com.atsuishio.superbwarfare.client.overlay.RenderContext;
import com.atsuishio.superbwarfare.client.overlay.VehicleCrosshairOverlay;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.vehicle.subdata.SeatInfo;
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import com.mojang.blaze3d.systems.RenderSystem;
import dev.steelpact.tweaks.TweaksConfig;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = VehicleCrosshairOverlay.class, remap = false)
public class VehicleCrosshairOverlayMixin {

    private static final ResourceLocation BVP_VIGNETTE = new ResourceLocation("steelpact_tweaks", "textures/gui/bvp_gunner_vignette.png");

    @Inject(method = "render(Lcom/atsuishio/superbwarfare/client/overlay/RenderContext;)V", at = @At("HEAD"))
    private void steelpactTweaks$renderBvpGunnerVignette(RenderContext context, CallbackInfo ci) {
        if (!TweaksConfig.BVP_GUNNER_VIGNETTE.get()) {
            return;
        }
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

        VehicleType vt = vehicle.getVehicleType();
        if (vt == VehicleType.AIRPLANE || vt == VehicleType.HELICOPTER || vt == VehicleType.DRONE) {
            return;
        }
        SeatInfo seat = vehicle.getSeat(seatIndex);
        if (seat == null || seat.getExposedToFire()) {
            return;
        }
        boolean enclosed = seat.isEnclosed() != null ? Boolean.TRUE.equals(seat.isEnclosed()) : seat.getHidePassenger();
        if (!enclosed) {
            return;
        }

        int sw = context.getScreenWidth();
        int sh = context.getScreenHeight();
        GuiGraphics gg = context.getGuiGraphics();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        gg.blit(BVP_VIGNETTE, 0, 0, sw, sh, 0.0F, 0.0F, 1024, 571, 1024, 571);
        RenderSystem.disableBlend();
    }
}
