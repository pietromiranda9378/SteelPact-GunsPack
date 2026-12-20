package dev.steelpact.tweaks.mixin;

import com.tacz.guns.client.renderer.scope.ScopeThermalRenderer;
import dev.steelpact.tweaks.HostAttachmentVariantManager;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ScopeThermalRenderer.class, remap = false)
public abstract class ScopeThermalHostVariantMixin {

    @Inject(method = "hasThermalScope", at = @At("HEAD"))
    private static void steelpact$pushHostThermal(ItemStack gunStack, CallbackInfoReturnable<Boolean> cir) {
        HostAttachmentVariantManager.pushHostGun(gunStack);
    }

    @Inject(method = "hasThermalScope", at = @At("RETURN"))
    private static void steelpact$popHostThermal(ItemStack gunStack, CallbackInfoReturnable<Boolean> cir) {
        HostAttachmentVariantManager.popHostGun();
    }
}
