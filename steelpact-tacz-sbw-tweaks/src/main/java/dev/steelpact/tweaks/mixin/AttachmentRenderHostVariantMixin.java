package dev.steelpact.tweaks.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.tacz.guns.api.item.IAttachment;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.api.item.attachment.AttachmentType;
import com.tacz.guns.client.model.IFunctionalRenderer;
import com.tacz.guns.client.model.functional.AttachmentRender;
import dev.steelpact.tweaks.HostAttachmentVariantManager;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Consumer;

/**
 * Establishes host-gun context during AttachmentRender.renderAttachment and applies
 * optional mount_offset translation when a host-variant rule defines one.
 */
@Mixin(value = AttachmentRender.class, remap = false)
public abstract class AttachmentRenderHostVariantMixin {

    @Unique
    private static final ThreadLocal<Boolean> STEELPACT_OFFSET_PUSHED = ThreadLocal.withInitial(() -> Boolean.FALSE);

    @Inject(
        method = "renderAttachment(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemStack;Lcom/tacz/guns/api/item/attachment/AttachmentType;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/world/item/ItemDisplayContext;IILnet/minecraft/client/renderer/MultiBufferSource;Ljava/util/function/Consumer;)V",
        at = @At("HEAD")
    )
    private static void steelpact$pushHost(ItemStack attachmentItem, ItemStack gunItem, AttachmentType type,
                                           PoseStack poseStack, ItemDisplayContext transformType,
                                           int light, int overlay, MultiBufferSource bufferSource,
                                           Consumer<IFunctionalRenderer> consumer, CallbackInfo ci) {
        HostAttachmentVariantManager.pushHostGun(gunItem);
        STEELPACT_OFFSET_PUSHED.set(Boolean.FALSE);
    }

    @Inject(
        method = "renderAttachment(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemStack;Lcom/tacz/guns/api/item/attachment/AttachmentType;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/world/item/ItemDisplayContext;IILnet/minecraft/client/renderer/MultiBufferSource;Ljava/util/function/Consumer;)V",
        at = @At(value = "INVOKE", target = "Ljava/util/Optional;ifPresentOrElse(Ljava/util/function/Consumer;Ljava/lang/Runnable;)V", shift = At.Shift.BEFORE)
    )
    private static void steelpact$applyOffset(ItemStack attachmentItem, ItemStack gunItem, AttachmentType type,
                                              PoseStack poseStack, ItemDisplayContext transformType,
                                              int light, int overlay, MultiBufferSource bufferSource,
                                              Consumer<IFunctionalRenderer> consumer, CallbackInfo ci) {
        if (attachmentItem == null || gunItem == null || attachmentItem.isEmpty() || gunItem.isEmpty()) return;
        IGun iGun = IGun.getIGunOrNull(gunItem);
        IAttachment iAtt = IAttachment.getIAttachmentOrNull(attachmentItem);
        if (iGun == null || iAtt == null) return;
        ResourceLocation gunId = iGun.getGunId(gunItem);
        ResourceLocation attId = iAtt.getAttachmentId(attachmentItem);
        float[] offset = HostAttachmentVariantManager.resolveOffset(gunId, attId);
        if (offset != null) {
            poseStack.pushPose();
            poseStack.translate(offset[0] / 16.0F, -offset[1] / 16.0F, offset[2] / 16.0F);
            STEELPACT_OFFSET_PUSHED.set(Boolean.TRUE);
        }
    }

    @Inject(
        method = "renderAttachment(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemStack;Lcom/tacz/guns/api/item/attachment/AttachmentType;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/world/item/ItemDisplayContext;IILnet/minecraft/client/renderer/MultiBufferSource;Ljava/util/function/Consumer;)V",
        at = @At(value = "INVOKE", target = "Ljava/util/Optional;ifPresentOrElse(Ljava/util/function/Consumer;Ljava/lang/Runnable;)V", shift = At.Shift.AFTER)
    )
    private static void steelpact$popOffset(ItemStack attachmentItem, ItemStack gunItem, AttachmentType type,
                                            PoseStack poseStack, ItemDisplayContext transformType,
                                            int light, int overlay, MultiBufferSource bufferSource,
                                            Consumer<IFunctionalRenderer> consumer, CallbackInfo ci) {
        if (Boolean.TRUE.equals(STEELPACT_OFFSET_PUSHED.get())) {
            poseStack.popPose();
            STEELPACT_OFFSET_PUSHED.set(Boolean.FALSE);
        }
    }

    @Inject(
        method = "renderAttachment(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemStack;Lcom/tacz/guns/api/item/attachment/AttachmentType;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/world/item/ItemDisplayContext;IILnet/minecraft/client/renderer/MultiBufferSource;Ljava/util/function/Consumer;)V",
        at = @At("RETURN")
    )
    private static void steelpact$popHost(ItemStack attachmentItem, ItemStack gunItem, AttachmentType type,
                                          PoseStack poseStack, ItemDisplayContext transformType,
                                          int light, int overlay, MultiBufferSource bufferSource,
                                          Consumer<IFunctionalRenderer> consumer, CallbackInfo ci) {
        if (Boolean.TRUE.equals(STEELPACT_OFFSET_PUSHED.get())) {
            poseStack.popPose();
            STEELPACT_OFFSET_PUSHED.set(Boolean.FALSE);
        }
        HostAttachmentVariantManager.popHostGun();
    }
}
