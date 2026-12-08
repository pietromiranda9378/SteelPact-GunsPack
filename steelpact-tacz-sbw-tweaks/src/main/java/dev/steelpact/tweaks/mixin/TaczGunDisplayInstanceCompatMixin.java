package dev.steelpact.tweaks.mixin;

import com.tacz.guns.client.model.BedrockAmmoModel;
import com.tacz.guns.client.resource.GunDisplayInstance;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

/**
 * Provides TaCZ 1.2.0 GunDisplayInstance methods on TaCZ 1.1.8 for Overhaul 2.1 compatibility.
 */
@Mixin(value = GunDisplayInstance.class, remap = false)
public abstract class TaczGunDisplayInstanceCompatMixin {

    @Shadow
    private ResourceLocation displayId;

    public ResourceLocation getDisplayId() {
        return this.displayId;
    }

    public BedrockAmmoModel getShellModel() {
        return null;
    }

    public ResourceLocation getShellTextureLocation() {
        return null;
    }
}
