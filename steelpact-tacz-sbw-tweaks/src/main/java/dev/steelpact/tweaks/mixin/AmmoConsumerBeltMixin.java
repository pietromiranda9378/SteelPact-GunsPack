package dev.steelpact.tweaks.mixin;

import com.atsuishio.superbwarfare.data.gun.AmmoConsumer;
import dev.steelpact.tweaks.ammo.AmmoCatalogRegistry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Applies hybrid belt/magazine shot counts (e.g., 250 rounds per 30mm 3UOF6 belt item)
 * directly from AmmoCatalogRegistry without modifying BvpBelt SNBT strings inside vehicle JSONs.
 */
@Mixin(value = AmmoConsumer.class, remap = false)
public abstract class AmmoConsumerBeltMixin {
    @Shadow
    public abstract String getConsumptionItem();

    @Inject(method = "getLoadAmount", at = @At("HEAD"), cancellable = true)
    private void steelpact$beltLoadAmount(CallbackInfoReturnable<Integer> cir) {
        String cons = this.getConsumptionItem();
        if (cons == null || cons.isEmpty()) return;
        AmmoCatalogRegistry.AmmoEntry e = AmmoCatalogRegistry.byRegistryId(cons);
        if (e != null && e.loadAmount > 1) {
            cir.setReturnValue(e.loadAmount);
        }
    }
}
