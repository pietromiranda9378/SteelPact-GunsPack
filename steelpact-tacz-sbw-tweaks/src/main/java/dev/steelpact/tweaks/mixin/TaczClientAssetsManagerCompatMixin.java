package dev.steelpact.tweaks.mixin;

import com.tacz.guns.client.resource.ClientAssetsManager;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(value = ClientAssetsManager.class, remap = false)
public abstract class TaczClientAssetsManagerCompatMixin {
    public long getPackInfoReloadVersion() {
        return 0L;
    }
}
