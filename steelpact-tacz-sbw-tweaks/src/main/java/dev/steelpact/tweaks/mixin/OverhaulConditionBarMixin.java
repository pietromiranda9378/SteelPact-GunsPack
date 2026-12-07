package dev.steelpact.tweaks.mixin;

import com.tacz.guns.api.item.IGun;
import dev.steelpact.tweaks.TweaksCommonConfig;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vn.taczdof.limb.ConditionBarRev177;

@Mixin(value = ConditionBarRev177.class, remap = false)
public abstract class OverhaulConditionBarMixin {
    @Inject(method = "draw", at = @At("HEAD"), cancellable = true)
    private static void steelpact$gateConditionBar(GuiGraphics graphics, ItemStack stack, int x, int y, CallbackInfo ci) {
        if (!TweaksCommonConfig.ENABLE_GUN_DURABILITY.get() && IGun.getIGunOrNull(stack) != null) {
            ci.cancel();
        }
    }
}
