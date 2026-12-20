package dev.steelpact.tweaks.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.tacz.guns.client.model.BedrockGunModel;
import com.tacz.guns.client.renderer.item.GunItemRendererWrapper;
import dev.steelpact.tweaks.PhysicalBarrelAim;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Stamps the final rendered muzzle forward direction captured by TaCZ Additions'
 * MuzzleDirectionMixin (at HEAD of cacheMuzzlePosition) so PhysicalBarrelAim knows
 * whether the direction is fresh for the current first-person weapon frame.
 */
@Mixin(value = GunItemRendererWrapper.class, remap = false)
public class GunMuzzleCaptureMixin {

    @Inject(method = "cacheMuzzlePosition", at = @At("TAIL"))
    private static void steelpact$recordMuzzleDirection(PoseStack poseStack, BedrockGunModel gunModel, CallbackInfo ci) {
        PhysicalBarrelAim.recordCapture();
    }
}
