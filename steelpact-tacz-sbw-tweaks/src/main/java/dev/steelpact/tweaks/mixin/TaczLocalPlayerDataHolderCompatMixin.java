package dev.steelpact.tweaks.mixin;

import com.tacz.guns.client.gameplay.LocalPlayerDataHolder;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(value = LocalPlayerDataHolder.class, remap = false)
public abstract class TaczLocalPlayerDataHolderCompatMixin {
    public boolean autoReloadSuppressed = false;
    public boolean clientReloadStarting = false;

    public void cancelShootFutures() {
    }

    public boolean hasPendingShoot() {
        return false;
    }
}
