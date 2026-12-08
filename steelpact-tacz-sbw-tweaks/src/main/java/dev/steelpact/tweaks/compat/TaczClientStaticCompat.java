package dev.steelpact.tweaks.compat;

import com.tacz.guns.client.resource.index.ClientAttachmentIndex;
import net.minecraft.world.item.ItemStack;

import java.util.Optional;

/**
 * Client-only static compatibility helpers for TaCZ 1.2.0 methods on TaCZ 1.1.8.
 */
public final class TaczClientStaticCompat {
    private TaczClientStaticCompat() {
    }

    public static Optional<ClientAttachmentIndex> getClientAttachmentVariantIndex(ItemStack stack) {
        return Optional.empty();
    }
}
