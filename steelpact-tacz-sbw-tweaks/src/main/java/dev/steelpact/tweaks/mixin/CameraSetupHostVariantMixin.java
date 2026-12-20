package dev.steelpact.tweaks.mixin;

import com.tacz.guns.client.event.CameraSetupEvent;
import dev.steelpact.tweaks.HostAttachmentVariantManager;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.event.ViewportEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Ensures scope magnification & gun-model FOV match the active host-variant optic's zoom/FOV.
 */
@Mixin(value = CameraSetupEvent.class, remap = false)
public abstract class CameraSetupHostVariantMixin {

    @Inject(method = "applyScopeMagnification", at = @At("HEAD"))
    private static void steelpact$pushHostMag(ViewportEvent.ComputeFov event, CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        ItemStack stack = mc.player != null ? mc.player.getMainHandItem() : ItemStack.EMPTY;
        HostAttachmentVariantManager.pushHostGun(stack);
    }

    @Inject(method = "applyScopeMagnification", at = @At("RETURN"))
    private static void steelpact$popHostMag(ViewportEvent.ComputeFov event, CallbackInfo ci) {
        HostAttachmentVariantManager.popHostGun();
    }

    @Inject(method = "applyGunModelFovModifying", at = @At("HEAD"))
    private static void steelpact$pushHostFov(ViewportEvent.ComputeFov event, CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        ItemStack stack = mc.player != null ? mc.player.getMainHandItem() : ItemStack.EMPTY;
        HostAttachmentVariantManager.pushHostGun(stack);
    }

    @Inject(method = "applyGunModelFovModifying", at = @At("RETURN"))
    private static void steelpact$popHostFov(ViewportEvent.ComputeFov event, CallbackInfo ci) {
        HostAttachmentVariantManager.popHostGun();
    }
}
