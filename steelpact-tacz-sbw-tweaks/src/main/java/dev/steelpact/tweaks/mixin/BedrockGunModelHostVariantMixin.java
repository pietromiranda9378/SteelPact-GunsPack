package dev.steelpact.tweaks.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.tacz.guns.client.model.BedrockGunModel;
import dev.steelpact.tweaks.HostAttachmentVariantManager;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Establishes host-gun context during BedrockGunModel.render / renderAccelerated so
 * isShowMount(), scope_view positioning, and attachment rendering all see the same variant.
 */
@Mixin(value = BedrockGunModel.class, remap = false)
public abstract class BedrockGunModelHostVariantMixin {

    @Inject(
        method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;Lnet/minecraft/client/renderer/RenderType;IIFFFFLnet/minecraft/client/renderer/MultiBufferSource;)V",
        at = @At("HEAD")
    )
    private void steelpact$pushHostRender(PoseStack matrixStack, ItemStack gunItem, ItemDisplayContext transformType,
                                          RenderType renderType, int light, int overlay,
                                          float red, float green, float blue, float alpha,
                                          MultiBufferSource bufferSource, CallbackInfo ci) {
        HostAttachmentVariantManager.pushHostGun(gunItem);
    }

    @Inject(
        method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;Lnet/minecraft/client/renderer/RenderType;IIFFFFLnet/minecraft/client/renderer/MultiBufferSource;)V",
        at = @At("RETURN")
    )
    private void steelpact$popHostRender(PoseStack matrixStack, ItemStack gunItem, ItemDisplayContext transformType,
                                         RenderType renderType, int light, int overlay,
                                         float red, float green, float blue, float alpha,
                                         MultiBufferSource bufferSource, CallbackInfo ci) {
        HostAttachmentVariantManager.popHostGun();
    }

    @Inject(
        method = "renderAccelerated(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;Lnet/minecraft/client/renderer/RenderType;IILnet/minecraft/client/renderer/MultiBufferSource;)V",
        at = @At("HEAD")
    )
    private void steelpact$pushHostAccel(PoseStack matrixStack, ItemStack gunItem, ItemDisplayContext transformType,
                                         RenderType renderType, int light, int overlay,
                                         MultiBufferSource bufferSource, CallbackInfo ci) {
        HostAttachmentVariantManager.pushHostGun(gunItem);
    }

    @Inject(
        method = "renderAccelerated(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;Lnet/minecraft/client/renderer/RenderType;IILnet/minecraft/client/renderer/MultiBufferSource;)V",
        at = @At("RETURN")
    )
    private void steelpact$popHostAccel(PoseStack matrixStack, ItemStack gunItem, ItemDisplayContext transformType,
                                        RenderType renderType, int light, int overlay,
                                        MultiBufferSource bufferSource, CallbackInfo ci) {
        HostAttachmentVariantManager.popHostGun();
    }
}
