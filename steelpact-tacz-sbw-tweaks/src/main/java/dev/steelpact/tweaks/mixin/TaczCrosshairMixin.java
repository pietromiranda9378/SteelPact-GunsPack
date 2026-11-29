package dev.steelpact.tweaks.mixin;

import com.mojang.blaze3d.platform.Window;
import com.tacz.guns.client.event.RenderCrosshairEvent;
import dev.steelpact.tweaks.TweaksConfig;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = RenderCrosshairEvent.class, remap = false)
public class TaczCrosshairMixin {

    @Inject(
        method = "renderCrosshair(Lnet/minecraft/client/gui/GuiGraphics;Lcom/mojang/blaze3d/platform/Window;)V",
        at = @At("HEAD"),
        cancellable = true
    )
    private static void steelpact$hideTaczCrosshair(GuiGraphics graphics, Window window, CallbackInfo ci) {
        if (TweaksConfig.HIDE_TACZ_CROSSHAIR.get()) {
            ci.cancel();
        }
    }

    @Inject(
        method = "renderHitMarker(Lnet/minecraft/client/gui/GuiGraphics;Lcom/mojang/blaze3d/platform/Window;)V",
        at = @At("HEAD"),
        cancellable = true
    )
    private static void steelpact$hideTaczHitmarker(GuiGraphics graphics, Window window, CallbackInfo ci) {
        if (TweaksConfig.HIDE_TACZ_HITMARKER.get()) {
            ci.cancel();
        }
    }
}
