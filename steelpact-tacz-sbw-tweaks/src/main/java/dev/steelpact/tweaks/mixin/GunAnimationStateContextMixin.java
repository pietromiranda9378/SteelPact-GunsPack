package dev.steelpact.tweaks.mixin;

import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.client.animation.statemachine.GunAnimationStateContext;
import com.tacz.guns.resource.index.CommonGunIndex;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = GunAnimationStateContext.class, remap = false)
public class GunAnimationStateContextMixin {
    @Shadow
    private ItemStack currentGunItem;

    @Shadow
    private IGun iGun;

    @Inject(method = "isCrouching()Z", at = @At("HEAD"), cancellable = true)
    private void steelpact$disableLauncherSneakTilt(CallbackInfoReturnable<Boolean> cir) {
        if (steelpact$isLauncher()) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "shouldSlide()Z", at = @At("HEAD"), cancellable = true)
    private void steelpact$disableLauncherSlideTilt(CallbackInfoReturnable<Boolean> cir) {
        if (steelpact$isLauncher()) {
            cir.setReturnValue(false);
        }
    }

    private boolean steelpact$isLauncher() {
        if (this.iGun == null || this.currentGunItem == null) {
            return false;
        }
        ResourceLocation gunId = this.iGun.getGunId(this.currentGunItem);
        if (gunId == null) {
            return false;
        }
        String type = TimelessAPI.getCommonGunIndex(gunId)
            .map(CommonGunIndex::getType)
            .orElse("");
        return "rpg".equals(type);
    }
}
