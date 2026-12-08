package dev.steelpact.tweaks.mixin;

import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.client.resource.index.ClientAttachmentIndex;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import java.util.Optional;

/**
 * Provides TaCZ 1.2.0's TimelessAPI.getClientAttachmentVariantIndex(ItemStack) on TaCZ 1.1.8
 * so Overhaul 2.1's scope zoom/variable lens classes fall back to getClientAttachmentIndex cleanly.
 */
@Mixin(value = TimelessAPI.class, remap = false)
public class TaczTimelessApiCompatMixin {

    @Unique
    private static Optional<ClientAttachmentIndex> getClientAttachmentVariantIndex(ItemStack stack) {
        return Optional.empty();
    }
}
