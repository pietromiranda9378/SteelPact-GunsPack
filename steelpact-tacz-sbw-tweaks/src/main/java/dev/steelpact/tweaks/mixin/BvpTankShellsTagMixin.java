package dev.steelpact.tweaks.mixin;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Extends BvpTankShells' hardcoded 9-ID set with the #berts_vehicle_pack:cannon_shells item tag
 * so ammo-rack cook-off and warnings (>20 / >50 shells) keep working with all specific tank shells.
 */
@Mixin(targets = "com.yourname.berts_vehicle_pack.ammo.BvpTankShells", remap = false)
public abstract class BvpTankShellsTagMixin {
    private static final TagKey<Item> CANNON_SHELLS_TAG =
        ItemTags.create(new ResourceLocation("berts_vehicle_pack", "cannon_shells"));

    @Inject(method = "isCannonShell(Lnet/minecraft/world/item/Item;)Z", at = @At("HEAD"), cancellable = true)
    private static void steelpact$checkCannonShellTag(Item item, CallbackInfoReturnable<Boolean> cir) {
        if (item != null && new ItemStack(item).is(CANNON_SHELLS_TAG)) {
            cir.setReturnValue(Boolean.TRUE);
        }
    }
}
