package dev.steelpact.tweaks.mixin;

import me.xjqsh.lrtactical.api.item.IMeleeWeapon;
import me.xjqsh.lrtactical.init.ModItems;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ModItems.class, remap = false)
public abstract class LrModItemsMixin {
    @Inject(method = "getMeleeIcon", at = @At("RETURN"), cancellable = true)
    private static void steelpact$replaceKarambitIcon(CallbackInfoReturnable<ItemStack> cir) {
        ItemStack stack = cir.getReturnValue();
        if (stack != null && !stack.isEmpty()) {
            IMeleeWeapon melee = IMeleeWeapon.of(stack);
            if (melee != null) {
                melee.setId(stack, new ResourceLocation("lrtactical", "dagger"));
                cir.setReturnValue(stack);
            }
        }
    }
}
