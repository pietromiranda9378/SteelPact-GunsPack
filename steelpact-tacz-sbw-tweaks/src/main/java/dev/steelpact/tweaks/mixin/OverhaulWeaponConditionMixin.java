package dev.steelpact.tweaks.mixin;

import dev.steelpact.tweaks.TweaksCommonConfig;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import vn.taczdof.limb.WeaponConditionRev172;

@Mixin(value = WeaponConditionRev172.class, remap = false)
public abstract class OverhaulWeaponConditionMixin {
    @Inject(method = "gun", at = @At("HEAD"), cancellable = true)
    private static void steelpact$gateGunDurability(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (!TweaksCommonConfig.ENABLE_GUN_DURABILITY.get()) {
            cir.setReturnValue(false);
        }
    }
}
