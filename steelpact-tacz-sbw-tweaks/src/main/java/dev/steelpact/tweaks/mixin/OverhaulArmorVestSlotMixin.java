package dev.steelpact.tweaks.mixin;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import vn.taczdof.limb.ArmorRev70;

import java.util.Locale;

/**
 * Redirects the 3D physical hitbox protection of TAP Ganesha ballistic vests worn in the LEGGINGS
 * slot (inherited from Flans Mod 1.7.10 so players can wear uniforms + vests together) onto the
 * chest/torso region instead of legs.
 *
 * - Chest hit -> evaluates & wears the vest in EquipmentSlot.LEGS (leaves uniform in CHEST untouched).
 * - Direct leg hit -> ignores vests in EquipmentSlot.LEGS so shooting legs does not hit the chest vest.
 * - Real legwear (farmerpants / fishingpants) stays on LEGS normally.
 */
@Mixin(value = ArmorRev70.class, remap = false)
public abstract class OverhaulArmorVestSlotMixin {
    private static final ThreadLocal<Boolean> STEELPACT_CHEST_TO_VEST = ThreadLocal.withInitial(() -> Boolean.FALSE);
    private static final ThreadLocal<Boolean> STEELPACT_DIRECT_LEG_CHECK = ThreadLocal.withInitial(() -> Boolean.FALSE);

    private static boolean isTapVest(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return false;
        ResourceLocation id = ForgeRegistries.ITEMS.getKey(stack.getItem());
        if (id == null || !"tap_armors".equals(id.getNamespace())) return false;
        String path = id.getPath().toLowerCase(Locale.ROOT);
        // Only farmerpants & fishingpants are actual trousers in tap_armors LEGGINGS
        return !path.contains("pants") && !path.contains("trousers");
    }

    @Inject(method = "slot", at = @At("RETURN"), cancellable = true)
    private static void steelpact$redirectChestToLeggingsVest(
        LivingEntity entity,
        DamageSource source,
        int region,
        CallbackInfoReturnable<EquipmentSlot> cir
    ) {
        STEELPACT_CHEST_TO_VEST.set(Boolean.FALSE);
        STEELPACT_DIRECT_LEG_CHECK.set(Boolean.FALSE);
        EquipmentSlot resolved = cir.getReturnValue();
        if (resolved == EquipmentSlot.CHEST) {
            ItemStack legItem = entity.getItemBySlot(EquipmentSlot.LEGS);
            if (isTapVest(legItem)) {
                STEELPACT_CHEST_TO_VEST.set(Boolean.TRUE);
                cir.setReturnValue(EquipmentSlot.LEGS);
            }
        } else if (resolved == EquipmentSlot.LEGS) {
            STEELPACT_DIRECT_LEG_CHECK.set(Boolean.TRUE);
        }
    }

    @Redirect(
        method = "absorb",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;m_6844_(Lnet/minecraft/world/entity/EquipmentSlot;)Lnet/minecraft/world/item/ItemStack;"
        )
    )
    private static ItemStack steelpact$ignoreVestOnLegHit(LivingEntity entity, EquipmentSlot slot) {
        ItemStack stack = entity.getItemBySlot(slot);
        if (slot == EquipmentSlot.LEGS
            && Boolean.TRUE.equals(STEELPACT_DIRECT_LEG_CHECK.get())
            && !Boolean.TRUE.equals(STEELPACT_CHEST_TO_VEST.get())
            && isTapVest(stack)) {
            return ItemStack.EMPTY;
        }
        return stack;
    }

    @Inject(method = "absorb", at = @At("RETURN"))
    private static void steelpact$clearVestFlags(
        LivingEntity entity,
        DamageSource source,
        float damage,
        CallbackInfoReturnable<Float> cir
    ) {
        STEELPACT_CHEST_TO_VEST.remove();
        STEELPACT_DIRECT_LEG_CHECK.remove();
    }
}
