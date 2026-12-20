package dev.steelpact.tweaks.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.tacz.guns.util.RenderHelper;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.HumanoidArm;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.lang.reflect.Method;

/**
 * TaCZ draws first-person weapon viewmodel arms by calling PlayerRenderer.renderRightHand /
 * renderLeftHand directly, bypassing Forge's RenderArmEvent. Inject right after those calls
 * so SteelPact Uniform sleeves render cleanly on first-person gun arms.
 */
@Mixin(value = RenderHelper.class, remap = false)
public abstract class TaczFirstPersonArmSleeveMixin {
    private static Method renderSleeveMethod;
    private static boolean lookupFailed;

    @Inject(
        method = "renderFirstPersonArm(Lnet/minecraft/client/player/LocalPlayer;Lnet/minecraft/world/entity/HumanoidArm;Lcom/mojang/blaze3d/vertex/PoseStack;ILnet/minecraft/client/renderer/MultiBufferSource;)V",
        at = @At(
            value = "INVOKE",
            target = "Lcom/tacz/guns/client/animation/third/AnimationRenderContext;close()V",
            shift = At.Shift.BEFORE
        )
    )
    private static void steelpact$renderUniformSleeveOnTaczArm(
        LocalPlayer player,
        HumanoidArm arm,
        PoseStack poseStack,
        int packedLight,
        MultiBufferSource buffers,
        CallbackInfo ci
    ) {
        if (lookupFailed || player == null || arm == null || poseStack == null || buffers == null) {
            return;
        }
        try {
            if (renderSleeveMethod == null) {
                Class<?> cls = Class.forName("dev.steelpact.taparmors.client.TapFirstPersonArmRenderer");
                renderSleeveMethod = cls.getMethod(
                    "renderSleeveForArm",
                    AbstractClientPlayer.class,
                    HumanoidArm.class,
                    PoseStack.class,
                    MultiBufferSource.class,
                    int.class
                );
            }
            renderSleeveMethod.invoke(null, player, arm, poseStack, buffers, packedLight);
        } catch (ClassNotFoundException e) {
            lookupFailed = true;
        } catch (Throwable ignored) {
        }
    }
}
