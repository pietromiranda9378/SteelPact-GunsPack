package dev.steelpact.tweaks.mixin;

import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.client.model.BedrockGunModel;
import com.tacz.guns.client.renderer.item.GunItemRendererWrapper;
import com.tacz.guns.client.resource.GunDisplayInstance;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Optional;

@Mixin(value = GunItemRendererWrapper.class, remap = false)
public class GunItemRendererWrapperMixin {

    @Inject(
        method = "renderByItem(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;II)V",
        at = @At("HEAD"),
        cancellable = true,
        remap = true
    )
    private void sbwWtAim$renderAlexKim3dGuiIcon(
        ItemStack stack,
        ItemDisplayContext transformType,
        PoseStack poseStack,
        MultiBufferSource buffer,
        int packedLight,
        int packedOverlay,
        CallbackInfo ci
    ) {
        if (transformType != ItemDisplayContext.GUI || !(stack.getItem() instanceof IGun iGun)) {
            return;
        }
        ResourceLocation gunId = iGun.getGunId(stack);
        if (gunId == null || !"newpack".equals(gunId.getNamespace())) {
            return;
        }
        Optional<GunDisplayInstance> opt = TimelessAPI.getGunDisplay(stack);
        if (opt.isEmpty()) {
            return;
        }
        GunDisplayInstance display = opt.get();
        BedrockGunModel gunModel = display.getGunModel();
        ResourceLocation texture = display.getModelTexture();
        if (gunModel == null || texture == null) {
            return;
        }

        boolean isPistol = TimelessAPI.getCommonGunIndex(gunId)
            .map(idx -> "pistol".equals(idx.getType()))
            .orElse(false);
        float guiScale = isPistol ? 1.05f : 0.52f;

        Window window = Minecraft.getInstance().getWindow();
        double s = window.getGuiScale();
        Matrix4f mat = poseStack.last().pose();
        Vector4f p0 = new Vector4f(0f, 0f, 0f, 1f).mul(mat);
        Vector4f p1 = new Vector4f(1f, 1f, 0f, 1f).mul(mat);
        float minX = Math.min(p0.x, p1.x);
        float maxX = Math.max(p0.x, p1.x);
        float minY = Math.min(p0.y, p1.y);
        float maxY = Math.max(p0.y, p1.y);
        int sx = Math.max(0, (int) Math.floor(minX * s));
        int sy = Math.max(0, (int) Math.floor(window.getHeight() - maxY * s));
        int sw = Math.max(1, (int) Math.ceil((maxX - minX) * s));
        int sh = Math.max(1, (int) Math.ceil((maxY - minY) * s));

        if (buffer instanceof MultiBufferSource.BufferSource bs) {
            bs.endBatch();
        }
        RenderSystem.enableScissor(sx, sy, sw, sh);
        try {
            poseStack.pushPose();
            poseStack.translate(0.5, 0.5, 0.5);
            poseStack.scale(guiScale, guiScale, guiScale);
            poseStack.mulPose(Axis.YP.rotationDegrees(90.0f));
            poseStack.mulPose(Axis.XP.rotationDegrees(-15.0f));
            poseStack.mulPose(Axis.ZP.rotationDegrees(155.0f));
            poseStack.translate(0.0, -1.25, 0.0);
            gunModel.render(
                poseStack,
                stack,
                ItemDisplayContext.FIXED,
                RenderType.entityCutout(texture),
                0xF000F0,
                OverlayTexture.NO_OVERLAY
            );
            poseStack.popPose();
            if (buffer instanceof MultiBufferSource.BufferSource bs) {
                bs.endBatch();
            }
        } finally {
            RenderSystem.disableScissor();
        }
        ci.cancel();
    }
}
