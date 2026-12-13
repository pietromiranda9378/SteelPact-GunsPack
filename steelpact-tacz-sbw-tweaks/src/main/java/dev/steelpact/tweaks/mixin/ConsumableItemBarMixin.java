package dev.steelpact.tweaks.mixin;

import me.xjqsh.lrtactical.item.ConsumableItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Item.class)
public abstract class ConsumableItemBarMixin {
    @Inject(method = "isBarVisible", at = @At("HEAD"), cancellable = true)
    private void steelpact$alwaysShowMedicalBar(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this instanceof ConsumableItem && stack.getMaxDamage() > 0) {
            cir.setReturnValue(true);
        }
    }
}
