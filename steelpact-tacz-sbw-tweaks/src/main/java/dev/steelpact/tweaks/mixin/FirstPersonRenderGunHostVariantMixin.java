package dev.steelpact.tweaks.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.tacz.guns.client.event.FirstPersonRenderGunEvent;
import com.tacz.guns.client.model.BedrockGunModel;
import com.tacz.guns.client.resource.pojo.display.gun.AdsPath;
import dev.steelpact.tweaks.HostAttachmentVariantManager;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Establishes host-gun context during FirstPersonRenderGunEvent.applyFirstPersonPositioningTransform
 * so ADS camera positioning (getScopeViewPath, view count, mount offset) always resolves from the
 * active host-variant optic instead of the canonical base item.
 *
 * Fixes ADS misalignment on polymorphic optics (e.g., eft:m9130s PU scope, maxstuff AK dovetail
 * PSO-1/OKP-7/Retro 3x, and pistol<->rifle micro-dots).
 */
@Mixin(value = FirstPersonRenderGunEvent.class, remap = false)
public abstract class FirstPersonRenderGunHostVariantMixin {

    @Inject(
        method = "applyFirstPersonPositioningTransform(Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/tacz/guns/client/model/BedrockGunModel;Lnet/minecraft/world/item/ItemStack;FFLcom/tacz/guns/client/resource/pojo/display/gun/AdsPath;)V",
        at = @At("HEAD")
    )
    private static void steelpact$pushHostAdsPos(PoseStack poseStack, BedrockGunModel model, ItemStack gunItem,
                                                 float aimProgress, float partialTicks, AdsPath adsPath, CallbackInfo ci) {
        HostAttachmentVariantManager.pushHostGun(gunItem);
    }

    @Inject(
        method = "applyFirstPersonPositioningTransform(Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/tacz/guns/client/model/BedrockGunModel;Lnet/minecraft/world/item/ItemStack;FFLcom/tacz/guns/client/resource/pojo/display/gun/AdsPath;)V",
        at = @At("RETURN")
    )
    private static void steelpact$popHostAdsPos(PoseStack poseStack, BedrockGunModel model, ItemStack gunItem,
                                                float aimProgress, float partialTicks, AdsPath adsPath, CallbackInfo ci) {
        HostAttachmentVariantManager.popHostGun();
    }
}
