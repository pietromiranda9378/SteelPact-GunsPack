package dev.steelpact.tweaks.mixin;

import com.tacz.guns.api.item.IGun;
import dev.steelpact.tweaks.MagazineFamilyRegistry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import vn.taczdof.mag.MagData;
import vn.taczdof.mag.NativeMagazines;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Mixin(value = NativeMagazines.class, remap = false)
public abstract class OverhaulMagazinesMixin {
    @Redirect(
        method = {"candidate", "canReload", "feed", "earlyEject", "emptyReloadCompleted", "drop"},
        at = @At(
            value = "INVOKE",
            target = "Lcom/tacz/guns/api/item/IGun;getGunId(Lnet/minecraft/world/item/ItemStack;)Lnet/minecraft/resources/ResourceLocation;"
        ),
        require = 0
    )
    private static ResourceLocation steelpact$canonicalizeMagGunId(IGun gun, ItemStack stack) {
        return MagazineFamilyRegistry.canonicalize(gun.getGunId(stack));
    }

    @Inject(method = "variants", at = @At("RETURN"), cancellable = true)
    private static void steelpact$deduplicateMagazineVariants(CallbackInfoReturnable<List<ItemStack>> cir) {
        List<ItemStack> original = cir.getReturnValue();
        if (original == null || original.isEmpty()) return;

        List<ItemStack> deduped = new ArrayList<>(original.size());
        Set<String> seen = new HashSet<>();
        for (ItemStack stack : original) {
            MagData data = MagData.read(stack);
            if (data == null || !data.valid()) {
                deduped.add(stack);
                continue;
            }
            ResourceLocation canonGun = MagazineFamilyRegistry.canonicalize(data.gun());
            String key = canonGun + "|" + data.capacity();
            if (seen.add(key)) {
                if (!canonGun.equals(data.gun())) {
                    MagData unified = new MagData(canonGun, data.ammo(), canonGun, data.capacity(), data.variant(), data.rounds());
                    deduped.add(unified.stack());
                } else {
                    deduped.add(stack);
                }
            }
        }
        cir.setReturnValue(deduped);
    }
}
