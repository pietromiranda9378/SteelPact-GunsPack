package dev.steelpact.tweaks.mixin;

import com.tacz.guns.client.gui.overlay.KillAmountOverlay;
import dev.steelpact.tweaks.TweaksConfig;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = KillAmountOverlay.class, remap = false)
public class TaczKillAmountMixin {

    @Inject(
        method = "render(Lnet/minecraftforge/client/gui/overlay/ForgeGui;Lnet/minecraft/client/gui/GuiGraphics;FII)V",
        at = @At("HEAD"),
        cancellable = true
    )
    private void steelpact$hideTaczKillfeed(ForgeGui gui, GuiGraphics guiGraphics, float partialTick, int width, int height, CallbackInfo ci) {
        if (TweaksConfig.HIDE_TACZ_KILLFEED.get()) {
            ci.cancel();
        }
    }
}
