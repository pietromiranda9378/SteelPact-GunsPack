package dev.steelpact.tweaks.mixin;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import me.xjqsh.lrtactical.item.FlashShieldItem;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.UUID;

@Mixin(value = FlashShieldItem.class, remap = false)
public abstract class LrFlashShieldMixin {
    @Unique
    private static final UUID STEELPACT_SHIELD_SLOW_MAIN = UUID.fromString("9e7a2b50-8c1f-4e3a-9d6b-111111111101");
    @Unique
    private static final UUID STEELPACT_SHIELD_SLOW_OFF = UUID.fromString("9e7a2b50-8c1f-4e3a-9d6b-111111111102");

    @Unique
    private static final Multimap<Attribute, AttributeModifier> STEELPACT_MAINHAND_MODIFIERS =
        ImmutableMultimap.of(
            Attributes.MOVEMENT_SPEED,
            new AttributeModifier(
                STEELPACT_SHIELD_SLOW_MAIN,
                "Flash shield movement penalty",
                -0.50D,
                AttributeModifier.Operation.MULTIPLY_TOTAL
            )
        );

    @Unique
    private static final Multimap<Attribute, AttributeModifier> STEELPACT_OFFHAND_MODIFIERS =
        ImmutableMultimap.of(
            Attributes.MOVEMENT_SPEED,
            new AttributeModifier(
                STEELPACT_SHIELD_SLOW_OFF,
                "Flash shield movement penalty",
                -0.50D,
                AttributeModifier.Operation.MULTIPLY_TOTAL
            )
        );

    @Inject(method = "getAttributeModifiers", at = @At("HEAD"), cancellable = true)
    private void steelpact$apply50PercentSlow(
        EquipmentSlot slot,
        ItemStack stack,
        CallbackInfoReturnable<Multimap<Attribute, AttributeModifier>> cir
    ) {
        if (slot == EquipmentSlot.MAINHAND) {
            cir.setReturnValue(STEELPACT_MAINHAND_MODIFIERS);
        } else if (slot == EquipmentSlot.OFFHAND) {
            cir.setReturnValue(STEELPACT_OFFHAND_MODIFIERS);
        }
    }
}
