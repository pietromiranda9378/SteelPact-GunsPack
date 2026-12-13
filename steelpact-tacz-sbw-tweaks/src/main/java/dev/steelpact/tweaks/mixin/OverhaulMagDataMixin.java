package dev.steelpact.tweaks.mixin;

import com.tacz.guns.resource.index.CommonGunIndex;
import dev.steelpact.tweaks.MagazineFamilyRegistry;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import vn.taczdof.mag.MagData;

@Mixin(value = MagData.class, remap = false)
public abstract class OverhaulMagDataMixin {
    @Shadow
    @Final
    private ResourceLocation gun;

    @Shadow
    @Final
    private int capacity;

    @Inject(method = "supported", at = @At("HEAD"), cancellable = true)
    private static void steelpact$disableMagForHamsterSks(ResourceLocation gunId, CommonGunIndex index, CallbackInfoReturnable<Boolean> cir) {
        if (gunId != null && "hamster".equals(gunId.getNamespace()) && "sks".equals(gunId.getPath())) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "name", at = @At("HEAD"), cancellable = true)
    private void steelpact$familyMagDisplayName(CallbackInfoReturnable<String> cir) {
        MagazineFamilyRegistry.Family fam = MagazineFamilyRegistry.getFamily(this.gun);
        if (fam != null) {
            cir.setReturnValue(fam.displayName + " (" + this.capacity + ")");
        }
    }
}
