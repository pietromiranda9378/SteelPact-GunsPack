package dev.steelpact.tweaks.armor;

import dev.steelpact.tweaks.TweaksCommonConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.ForgeRegistries;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurio;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

import javax.annotation.Nullable;
import java.util.List;

public class BallisticPlateItem extends Item implements ICurioItem {
    private static final String GANESHA_NAMESPACE = "tap_armors";
    private final BallisticPlateTier tier;

    public BallisticPlateItem(BallisticPlateTier tier) {
        super(new Item.Properties().stacksTo(1).durability(tier.defaultDurability));
        this.tier = tier;
    }

    public BallisticPlateTier getTier() {
        return tier;
    }

    @Override
    public int getMaxDamage(ItemStack stack) {
        return tier.getDurability();
    }

    public static boolean hasGaneshaVestEquipped(@Nullable LivingEntity entity) {
        if (entity == null) return false;
        try {
            if (!TweaksCommonConfig.PLATE_REQUIRE_GANESHA_VEST.get()) {
                return true;
            }
        } catch (Exception ignored) {
            // Keep default requirement if config not loaded yet
        }
        ItemStack legs = entity.getItemBySlot(EquipmentSlot.LEGS);
        if (legs.isEmpty()) return false;
        if (legs.getItem() instanceof ArmorItem armor && armor.getEquipmentSlot() != EquipmentSlot.LEGS) {
            return false;
        }
        ResourceLocation id = ForgeRegistries.ITEMS.getKey(legs.getItem());
        return id != null && GANESHA_NAMESPACE.equals(id.getNamespace());
    }

    @Override
    public boolean canEquip(SlotContext slotContext, ItemStack stack) {
        return hasGaneshaVestEquipped(slotContext.entity());
    }

    @Override
    public boolean canEquipFromUse(SlotContext slotContext, ItemStack stack) {
        return hasGaneshaVestEquipped(slotContext.entity());
    }

    @Override
    public ICurio.SoundInfo getEquipSound(SlotContext slotContext, ItemStack stack) {
        return new ICurio.SoundInfo(SoundEvents.ARMOR_EQUIP_IRON, 1.0f, 1.0f);
    }

    @Override
    public void curioTick(SlotContext slotContext, ItemStack stack) {
        LivingEntity entity = slotContext.entity();
        if (entity == null || entity.level().isClientSide()) return;
        if (!hasGaneshaVestEquipped(entity)) {
            ItemStack copy = stack.copy();
            CuriosApi.getCuriosInventory(entity).ifPresent(inv ->
                inv.getStacksHandler(slotContext.identifier()).ifPresent(handler ->
                    handler.getStacks().setStackInSlot(slotContext.index(), ItemStack.EMPTY)
                )
            );
            if (entity instanceof Player player) {
                if (!player.getInventory().add(copy)) {
                    player.drop(copy, false);
                }
                player.displayClientMessage(
                    Component.literal("Placa balística removida: requer colete Ganesha equipado.").withStyle(ChatFormatting.YELLOW),
                    true
                );
            } else {
                entity.spawnAtLocation(copy);
            }
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("Classe: " + tier.nijLabel + " (" + tier.armorType + ")").withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.literal("Protege: " + tier.protectsDesc).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal(String.format("Resistência: %.1f mm RHA | Blunt: %d%% | Durab.: %d/%d",
            tier.getMaxRhaMm(),
            Math.round(tier.getBluntFraction() * 100.0),
            Math.max(0, getMaxDamage(stack) - stack.getDamageValue()),
            getMaxDamage(stack))).withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.literal("• Slot Curios (protege apenas o Tórax)").withStyle(ChatFormatting.DARK_GREEN));
        tooltip.add(Component.literal("• Requer colete Ganesha equipado").withStyle(ChatFormatting.RED));
    }
}
