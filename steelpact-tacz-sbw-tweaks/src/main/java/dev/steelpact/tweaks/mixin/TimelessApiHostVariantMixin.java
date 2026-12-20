package dev.steelpact.tweaks.mixin;

import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.client.resource.index.ClientAttachmentIndex;
import dev.steelpact.tweaks.HostAttachmentVariantManager;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;

/**
 * Redirects client attachment index lookups inside host-gun render / ADS / zoom / thermal
 * scopes so a single canonical item automatically renders and behaves as the best-fitting
 * duplicate variant for the active gun.
 */
@Mixin(value = TimelessAPI.class, remap = false)
public abstract class TimelessApiHostVariantMixin {

    @Inject(method = "getClientAttachmentIndex", at = @At("HEAD"), cancellable = true)
    private static void steelpact$resolveHostVariant(ResourceLocation attachmentId,
                                                     CallbackInfoReturnable<Optional<ClientAttachmentIndex>> cir) {
        if (attachmentId == null || HostAttachmentVariantManager.isResolving()) {
            return;
        }
        ResourceLocation hostGun = HostAttachmentVariantManager.currentHostGun();
        if (hostGun == null) {
            return;
        }
        ResourceLocation resolved = HostAttachmentVariantManager.resolveId(hostGun, attachmentId);
        if (resolved == null || resolved.equals(attachmentId)) {
            return;
        }
        HostAttachmentVariantManager.setResolving(true);
        try {
            Optional<ClientAttachmentIndex> alt = TimelessAPI.getClientAttachmentIndex(resolved);
            if (alt.isPresent()) {
                cir.setReturnValue(alt);
            }
        } finally {
            HostAttachmentVariantManager.setResolving(false);
        }
    }
}
