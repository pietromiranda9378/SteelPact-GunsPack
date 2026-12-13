package dev.steelpact.tweaks.mixin;

import dev.steelpact.tweaks.FppArmHider;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.world.entity.EquipmentSlot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HumanoidArmorLayer.class)
public abstract class HumanoidArmorLayerMixin {
    @Inject(method = "setPartVisibility", at = @At("TAIL"))
    private void steelpact$hideFppUniformSleeves(HumanoidModel<?> model, EquipmentSlot slot, CallbackInfo ci) {
        if ((slot == EquipmentSlot.CHEST || slot == EquipmentSlot.LEGS) && FppArmHider.isRenderingOwnFppBodyWithGun()) {
            model.leftArm.visible = false;
            model.rightArm.visible = false;
        }
    }
}
