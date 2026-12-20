package dev.steelpact.tweaks.mixin;

import com.tacz.guns.client.resource.ClientIndexManager;
import dev.steelpact.tweaks.GunDebloatManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Ensures removed duplicate guns are purged from ClientIndexManager on every reload/sync.
 */
@Mixin(value = ClientIndexManager.class, remap = false)
public abstract class ClientIndexManagerMixin {
    @Inject(method = "loadGunIndex()V", at = @At("TAIL"))
    private static void steelpact$purgeRemovedClientGuns(CallbackInfo ci) {
        GunDebloatManager.purgeClientMap();
    }
}
