package dev.steelpact.tweaks.mixin;

import dev.steelpact.tweaks.HostAttachmentVariantManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Ensures TaCZ's ADS mouse-sensitivity scaling inside MouseHandler.turnPlayer reads
 * the zoom array of the active host-variant optic.
 */
@Mixin(MouseHandler.class)
public abstract class MouseHandlerHostVariantMixin {

    @Inject(method = "turnPlayer", at = @At("HEAD"))
    private void steelpact$pushHostTurn(CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        ItemStack stack = mc.player != null ? mc.player.getMainHandItem() : ItemStack.EMPTY;
        HostAttachmentVariantManager.pushHostGun(stack);
    }

    @Inject(method = "turnPlayer", at = @At("RETURN"))
    private void steelpact$popHostTurn(CallbackInfo ci) {
        HostAttachmentVariantManager.popHostGun();
    }
}
