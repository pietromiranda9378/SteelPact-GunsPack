package dev.steelpact.tweaks.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.tacz.guns.client.model.bedrock.BedrockModel;
import com.tacz.guns.client.renderer.entity.EntityBulletRenderer;
import com.tacz.guns.client.renderer.item.GunItemRendererWrapper;
import com.tacz.guns.client.resource.InternalAssetLoader;
import com.tacz.guns.config.client.RenderConfig;
import com.tacz.guns.entity.EntityKineticBullet;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Replaces TaCZ's dim, 5mm-thin single-pass energySwirl tracer with a realistic two-pass
 * incandescent additive tracer (vivid colored outer halo + white-hot glowing core) using
 * RenderType.eyes at full brightness, preserving exact first-person muzzle alignment.
 */
@Mixin(value = EntityBulletRenderer.class, remap = false)
public abstract class EntityBulletRendererTracerMixin extends EntityRenderer<EntityKineticBullet> {

    protected EntityBulletRendererTracerMixin(EntityRendererProvider.Context context) {
        super(context);
    }

    @Inject(method = "renderTracerAmmo", at = @At("HEAD"), cancellable = true)
    private void steelpact$renderRealisticTracer(
        EntityKineticBullet bullet,
        float[] color,
        float partialTicks,
        PoseStack poseStack,
        int packedLight,
        CallbackInfo ci
    ) {
        ci.cancel();

        if (bullet == null || color == null || color.length < 3) {
            return;
        }
        BedrockModel model = EntityBulletRenderer.getModel().orElse(null);
        if (model == null) {
            return;
        }
        Entity owner = bullet.getOwner();
        if (owner == null) {
            return;
        }

        boolean firstPerson = this.entityRenderDispatcher.options.getCameraType().isFirstPerson()
            && owner instanceof LocalPlayer;
        if (firstPerson && !RenderConfig.FIRST_PERSON_BULLET_TRACER_ENABLE.get()) {
            return;
        }

        Vec3 bulletPos = bullet.getPosition(partialTicks);
        double speed = bullet.getDeltaMovement().length();
        double distFromOwner = bulletPos.distanceTo(owner.getEyePosition(partialTicks));
        double eyeDist = bulletPos.distanceTo(owner.getEyePosition());

        // Show slightly earlier out of the muzzle so streaks feel crisp and continuous
        if (bullet.tickCount < 1 && eyeDist <= 0.85) {
            return;
        }

        double maxLen = Math.max(0.15, distFromOwner * 0.65);
        double outerLen = Math.min(0.45 * speed, Math.min(5.0, maxLen));
        double coreLen = Math.min(0.30 * speed, Math.min(3.2, maxLen));

        float baseWidth = 0.022F * bullet.getTracerSizeOverride() * (float) Math.max(1.0, Math.min(2.6, distFromOwner / 16.0));
        float haloWidth = baseWidth * 1.35F;
        float coreWidth = baseWidth * 0.52F;

        float r = Mth.clamp(color[0], 0.0F, 1.0F);
        float g = Mth.clamp(color[1], 0.0F, 1.0F);
        float b = Mth.clamp(color[2], 0.0F, 1.0F);
        // White-hot incandescent core blended strongly toward white
        float cr = 0.72F + 0.28F * r;
        float cg = 0.72F + 0.28F * g;
        float cb = 0.72F + 0.28F * b;

        poseStack.pushPose();
        try {
            if (firstPerson) {
                Camera camera = Minecraft.getInstance().gameRenderer.getMainCamera();
                Vector3f offset = bullet.getFirstPersonRenderOffset();
                if (offset == null) {
                    offset = new Vector3f(GunItemRendererWrapper.muzzleRenderOffset);
                    bullet.setCameraXRot(camera.getXRot());
                    bullet.setCameraYRot(camera.getYRot());
                    bullet.setFirstPersonRenderOffset(offset);
                }
                double offsetScale = Math.max(0.0, 50.0 - distFromOwner) / 50.0;
                poseStack.mulPose(Axis.YN.rotationDegrees(bullet.getCameraYRot() + 180.0F));
                poseStack.mulPose(Axis.XN.rotationDegrees(bullet.getCameraXRot()));
                poseStack.translate(offset.x * offsetScale, offset.y * offsetScale, offset.z * offsetScale);
                poseStack.mulPose(Axis.XP.rotationDegrees(bullet.getCameraXRot()));
                poseStack.mulPose(Axis.YP.rotationDegrees(bullet.getCameraYRot() + 180.0F));
            }

            float yaw = Mth.lerp(partialTicks, bullet.yRotO, bullet.getYRot()) - 180.0F;
            float pitch = Mth.lerp(partialTicks, bullet.xRotO, bullet.getXRot());
            poseStack.mulPose(Axis.YP.rotationDegrees(yaw));
            poseStack.mulPose(Axis.XP.rotationDegrees(pitch));

            double yOff = firstPerson ? 0.0 : -0.2;
            RenderType glowType = RenderType.eyes(InternalAssetLoader.DEFAULT_BULLET_TEXTURE);

            // Pass 1: Vivid additive outer colored glow halo
            poseStack.pushPose();
            poseStack.translate(0.0, yOff, outerLen * 0.5);
            poseStack.scale(haloWidth, haloWidth, (float) outerLen);
            model.render(poseStack, ItemDisplayContext.NONE, glowType,
                LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, r, g, b, 1.0F);
            poseStack.popPose();

            // Pass 2: Bright white-hot incandescent core
            poseStack.pushPose();
            poseStack.translate(0.0, yOff, coreLen * 0.5);
            poseStack.scale(coreWidth, coreWidth, (float) coreLen);
            model.render(poseStack, ItemDisplayContext.NONE, glowType,
                LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, cr, cg, cb, 1.0F);
            poseStack.popPose();
        } finally {
            poseStack.popPose();
        }
    }
}
