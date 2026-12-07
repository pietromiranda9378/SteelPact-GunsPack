package dev.steelpact.tweaks.mixin;

import com.tacz.guns.api.item.IGun;
import dev.steelpact.tweaks.TweaksCommonConfig;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import vn.taczdof.limb.GunRepairRev174;

@Mixin(value = GunRepairRev174.class, remap = false)
public abstract class OverhaulGunRepairMixin {
    @Inject(method = "managed", at = @At("HEAD"), cancellable = true)
    private static void steelpact$gateGunRepair(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (!TweaksCommonConfig.ENABLE_GUN_DURABILITY.get() && IGun.getIGunOrNull(stack) != null) {
            cir.setReturnValue(false);
        }
    }
}
