package dev.steelpact.tweaks.mixin;

import com.atsuishio.superbwarfare.client.overlay.CrossHairOverlay;
import com.atsuishio.superbwarfare.client.overlay.RenderContext;
import com.atsuishio.superbwarfare.data.gun.GunData;
import dev.steelpact.tweaks.TweaksConfig;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = CrossHairOverlay.class, remap = false)
public class SbwCrossHairMixin {

    @Inject(method = "render(Lcom/atsuishio/superbwarfare/client/overlay/RenderContext;)V", at = @At("HEAD"))
    private void steelpact$clearSbwHitmarkers(RenderContext context, CallbackInfo ci) {
        if (TweaksConfig.HIDE_SBW_HITMARKER.get()) {
            CrossHairOverlay.hitIndicator = 0;
            CrossHairOverlay.headIndicator = 0;
            CrossHairOverlay.killIndicator = 0;
            CrossHairOverlay.vehicleIndicator = 0;
        }
    }

    @Inject(method = "renderKillIndicatorDynamic(Lnet/minecraft/client/gui/GuiGraphics;IIFF)V", at = @At("HEAD"), cancellable = true)
    private void steelpact$hideSbwDynamicKillIndicator(GuiGraphics guiGraphics, int w, int h, float alpha, float progress, CallbackInfo ci) {
        if (TweaksConfig.HIDE_SBW_HITMARKER.get()) {
            ci.cancel();
        }
    }

    @Inject(method = "normalCrossHair(Lnet/minecraft/client/gui/GuiGraphics;IIDFF)V", at = @At("HEAD"), cancellable = true)
    private void steelpact$hideSbwNormalCrosshair(GuiGraphics guiGraphics, int w, int h, double spread, float alpha, float scale, CallbackInfo ci) {
        if (TweaksConfig.HIDE_SBW_CROSSHAIR.get()) {
            ci.cancel();
        }
    }

    @Inject(method = "shotgunCrossHair(Lnet/minecraft/client/gui/GuiGraphics;FFF)V", at = @At("HEAD"), cancellable = true)
    private void steelpact$hideSbwShotgunCrosshair(GuiGraphics guiGraphics, float w, float h, float spread, CallbackInfo ci) {
        if (TweaksConfig.HIDE_SBW_CROSSHAIR.get()) {
            ci.cancel();
        }
    }

    @Inject(method = "renderGunDefaultCrosshair(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/player/Player;IIFFFFFD)V", at = @At("HEAD"), cancellable = true)
    private void steelpact$hideSbwGunDefaultCrosshair(GuiGraphics guiGraphics, ItemStack stack, Player player, int w, int h, float a, float b, float c, float d, float e, double spread, CallbackInfo ci) {
        if (TweaksConfig.HIDE_SBW_CROSSHAIR.get()) {
            ci.cancel();
        }
    }

    @Inject(method = "renderRepairToolCrosshair(Lnet/minecraft/client/gui/GuiGraphics;Lcom/atsuishio/superbwarfare/data/gun/GunData;Lnet/minecraft/world/entity/player/Player;IIFF)V", at = @At("HEAD"), cancellable = true)
    private void steelpact$hideSbwRepairToolCrosshair(GuiGraphics guiGraphics, GunData data, Player player, int w, int h, float a, float b, CallbackInfo ci) {
        if (TweaksConfig.HIDE_SBW_CROSSHAIR.get()) {
            ci.cancel();
        }
    }

    @Inject(method = "renderBocekCrosshair(Lnet/minecraft/client/gui/GuiGraphics;Lcom/atsuishio/superbwarfare/data/gun/GunData;Lnet/minecraft/world/entity/player/Player;IIFFFFFD)V", at = @At("HEAD"), cancellable = true)
    private void steelpact$hideSbwBocekCrosshair(GuiGraphics guiGraphics, GunData data, Player player, int w, int h, float a, float b, float c, float d, float e, double spread, CallbackInfo ci) {
        if (TweaksConfig.HIDE_SBW_CROSSHAIR.get()) {
            ci.cancel();
        }
    }

    @Inject(method = "renderGrenadeCrosshair(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/world/item/ItemStack;II)V", at = @At("HEAD"), cancellable = true)
    private void steelpact$hideSbwGrenadeCrosshair(GuiGraphics guiGraphics, ItemStack stack, int w, int h, CallbackInfo ci) {
        if (TweaksConfig.HIDE_SBW_CROSSHAIR.get()) {
            ci.cancel();
        }
    }
}
