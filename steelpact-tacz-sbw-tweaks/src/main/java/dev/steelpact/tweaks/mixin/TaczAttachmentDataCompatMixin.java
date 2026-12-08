package dev.steelpact.tweaks.mixin;

import com.tacz.guns.resource.pojo.data.attachment.AttachmentData;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(value = AttachmentData.class, remap = false)
public abstract class TaczAttachmentDataCompatMixin {
    public boolean hasFlashHider() {
        return false;
    }

    public float getFlashHider() {
        return 0.0F;
    }
}
