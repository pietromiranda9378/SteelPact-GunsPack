package dev.steelpact.tweaks.mixin;

import com.tacz.guns.api.item.builder.GunItemBuilder;
import com.tacz.guns.init.ModCreativeTabs;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Replaces TaCZ creative-tab icon guns whose default IDs were hidden by GunDebloatManager
 * without altering GunItemBuilder.setId globally.
 *
 * Tab mapping in TaCZ 1.2.0-hotfix2:
 * - lambda$static$45 -> GUN_MG_TAB (tacz:m249 -> rfp:m249_t)
 * - lambda$static$42 -> GUN_RPG_TAB (tacz:rpg7 -> murasamet:rpg7_pg7heat)
 * - lambda$static$39 -> GUN_SMG_TAB (tacz:hk_mp5a5 -> eft:mp5)
 * - lambda$static$36 -> GUN_SHOTGUN_TAB (tacz:db_short -> suffuse:spas12)
 * - lambda$static$33 -> GUN_RIFLE_TAB (tacz:ak47 -> daffas_arsenal:ak47)
 * - lambda$static$30 -> GUN_DMR_TAB (tacz:mk14 - kept in pack)
 * - lambda$static$27 -> GUN_SNIPER_TAB (tacz:ai_awp -> maxstuff:ai_awp)
 * - lambda$static$24 -> GUN_PISTOL_TAB (tacz:glock_17 -> eft:mp443)
 */
@Mixin(value = ModCreativeTabs.class, remap = false)
public abstract class ModCreativeTabsMixin {
    @Unique
    private static ItemStack steelpact$tabIcon(String namespace, String path) {
        return GunItemBuilder.create().setId(new ResourceLocation(namespace, path)).build();
    }

    @Inject(method = "lambda$static$45()Lnet/minecraft/world/item/ItemStack;", at = @At("HEAD"), cancellable = true)
    private static void steelpact$mgIcon(CallbackInfoReturnable<ItemStack> cir) {
        cir.setReturnValue(steelpact$tabIcon("rfp", "m249_t"));
    }

    @Inject(method = "lambda$static$42()Lnet/minecraft/world/item/ItemStack;", at = @At("HEAD"), cancellable = true)
    private static void steelpact$rpgIcon(CallbackInfoReturnable<ItemStack> cir) {
        cir.setReturnValue(steelpact$tabIcon("murasamet", "rpg7_pg7heat"));
    }

    @Inject(method = "lambda$static$39()Lnet/minecraft/world/item/ItemStack;", at = @At("HEAD"), cancellable = true)
    private static void steelpact$smgIcon(CallbackInfoReturnable<ItemStack> cir) {
        cir.setReturnValue(steelpact$tabIcon("eft", "mp5"));
    }

    @Inject(method = "lambda$static$36()Lnet/minecraft/world/item/ItemStack;", at = @At("HEAD"), cancellable = true)
    private static void steelpact$shotgunIcon(CallbackInfoReturnable<ItemStack> cir) {
        cir.setReturnValue(steelpact$tabIcon("suffuse", "spas12"));
    }

    @Inject(method = "lambda$static$33()Lnet/minecraft/world/item/ItemStack;", at = @At("HEAD"), cancellable = true)
    private static void steelpact$rifleIcon(CallbackInfoReturnable<ItemStack> cir) {
        cir.setReturnValue(steelpact$tabIcon("daffas_arsenal", "ak47"));
    }

    @Inject(method = "lambda$static$27()Lnet/minecraft/world/item/ItemStack;", at = @At("HEAD"), cancellable = true)
    private static void steelpact$sniperIcon(CallbackInfoReturnable<ItemStack> cir) {
        cir.setReturnValue(steelpact$tabIcon("maxstuff", "ai_awp"));
    }

    @Inject(method = "lambda$static$24()Lnet/minecraft/world/item/ItemStack;", at = @At("HEAD"), cancellable = true)
    private static void steelpact$pistolIcon(CallbackInfoReturnable<ItemStack> cir) {
        cir.setReturnValue(steelpact$tabIcon("eft", "mp443"));
    }
}
