package dev.steelpact.tweaks.mixin;

import dev.steelpact.tweaks.TweaksCommonConfig;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import vn.taczdof.limb.GunJamRev173;

@Mixin(value = GunJamRev173.class, remap = false)
public abstract class OverhaulGunJamMixin {
    @Inject(method = "eligible", at = @At("HEAD"), cancellable = true)
    private static void steelpact$gateGunJam(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (!TweaksCommonConfig.ENABLE_GUN_DURABILITY.get()) {
            cir.setReturnValue(false);
        }
    }
}
