package dev.steelpact.tweaks.armorer;

import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.api.item.attachment.AttachmentType;
import com.tacz.guns.api.item.builder.AttachmentItemBuilder;
import com.tacz.guns.api.item.builder.GunItemBuilder;
import dev.steelpact.tweaks.WeaponDesignationHandler;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Physical, reusable weapon preset blueprint produced by the Armorer Workbench
 * (overridden tacz:gun_smith_table).
 *
 * Stores base gun ID, exact selected attachments, optional national designation
 * (e.g., "PM md. 63") and origin faction (e.g., "República de Valéria").
 */
public class PresetBlueprintItem extends Item {

    public static final String NBT_GUN_ID = "GunId";
    public static final String NBT_BASE_NAME = "BaseName";
    public static final String NBT_DESIGNATION = "Designation";
    public static final String NBT_ORIGIN = "Origin";
    public static final String NBT_ATTACHMENTS = "Attachments";

    public PresetBlueprintItem() {
        super(new Item.Properties().stacksTo(1));
    }

    public static ItemStack createBlueprint(ResourceLocation gunId,
                                            String baseName,
                                            String designation,
                                            String origin,
                                            Map<AttachmentType, ResourceLocation> attachments,
                                            Item selfItem) {
        ItemStack stack = new ItemStack(selfItem);
        CompoundTag tag = stack.getOrCreateTag();
        tag.putString(NBT_GUN_ID, gunId.toString());
        if (baseName != null && !baseName.isBlank()) {
            tag.putString(NBT_BASE_NAME, baseName.trim());
        }
        if (designation != null && !designation.isBlank()) {
            tag.putString(NBT_DESIGNATION, designation.trim());
        }
        if (origin != null && !origin.isBlank()) {
            tag.putString(NBT_ORIGIN, origin.trim());
        }
        CompoundTag attTag = new CompoundTag();
        if (attachments != null) {
            for (Map.Entry<AttachmentType, ResourceLocation> e : attachments.entrySet()) {
                if (e.getKey() != null && e.getKey() != AttachmentType.NONE && e.getValue() != null) {
                    attTag.putString(e.getKey().name(), e.getValue().toString());
                }
            }
        }
        tag.put(NBT_ATTACHMENTS, attTag);
        return stack;
    }

    @Nullable
    public static ResourceLocation getGunId(ItemStack bp) {
        if (bp == null || bp.isEmpty() || !bp.hasTag()) {
            return null;
        }
        String raw = bp.getTag().getString(NBT_GUN_ID);
        return raw.isEmpty() ? null : ResourceLocation.tryParse(raw);
    }

    public static String getBaseName(ItemStack bp) {
        if (bp == null || bp.isEmpty() || !bp.hasTag()) {
            return "";
        }
        return bp.getTag().getString(NBT_BASE_NAME);
    }

    public static String getDesignation(ItemStack bp) {
        if (bp == null || bp.isEmpty() || !bp.hasTag()) {
            return "";
        }
        return bp.getTag().getString(NBT_DESIGNATION);
    }

    public static String getOrigin(ItemStack bp) {
        if (bp == null || bp.isEmpty() || !bp.hasTag()) {
            return "";
        }
        return bp.getTag().getString(NBT_ORIGIN);
    }

    public static EnumMap<AttachmentType, ResourceLocation> getAttachments(ItemStack bp) {
        EnumMap<AttachmentType, ResourceLocation> map = new EnumMap<>(AttachmentType.class);
        if (bp == null || bp.isEmpty() || !bp.hasTag()) {
            return map;
        }
        CompoundTag attTag = bp.getTag().getCompound(NBT_ATTACHMENTS);
        for (String key : attTag.getAllKeys()) {
            try {
                AttachmentType type = AttachmentType.valueOf(key);
                if (type != AttachmentType.NONE) {
                    ResourceLocation id = ResourceLocation.tryParse(attTag.getString(key));
                    if (id != null) {
                        map.put(type, id);
                    }
                }
            } catch (IllegalArgumentException ignored) {
            }
        }
        return map;
    }

    /**
     * Builds the exact configured TaCZ weapon ItemStack represented by this preset blueprint,
     * including all attachments and national designation/origin metadata.
     */
    public static ItemStack buildGunFromBlueprint(ItemStack bp) {
        ResourceLocation gunId = getGunId(bp);
        if (gunId == null) {
            return ItemStack.EMPTY;
        }
        ItemStack gun = GunItemBuilder.create().setId(gunId).build();
        IGun iGun = IGun.getIGunOrNull(gun);
        if (iGun == null) {
            return ItemStack.EMPTY;
        }
        EnumMap<AttachmentType, ResourceLocation> atts = getAttachments(bp);
        for (Map.Entry<AttachmentType, ResourceLocation> e : atts.entrySet()) {
            ItemStack att = AttachmentItemBuilder.create().setId(e.getValue()).build();
            if (iGun.allowAttachment(gun, att)) {
                iGun.installAttachment(gun, att);
            }
        }
        String des = getDesignation(bp);
        String ori = getOrigin(bp);
        if (!des.isBlank() || !ori.isBlank()) {
            WeaponDesignationHandler.applyDesignation(gun, des, ori);
        }
        return gun;
    }

    @Override
    public Component getName(ItemStack stack) {
        String des = getDesignation(stack);
        if (!des.isBlank()) {
            return Component.literal("Blueprint: " + des).withStyle(ChatFormatting.AQUA);
        }
        String base = getBaseName(stack);
        if (!base.isBlank()) {
            return Component.literal("Blueprint: " + base).withStyle(ChatFormatting.AQUA);
        }
        return super.getName(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        ResourceLocation gunId = getGunId(stack);
        if (gunId == null) {
            tooltip.add(Component.literal("Blueprint vazio — registre na Bancada de Armeiro.").withStyle(ChatFormatting.GRAY));
            return;
        }
        String base = getBaseName(stack);
        if (base.isBlank()) {
            base = gunId.toString();
        }
        String origin = getOrigin(stack);
        String line = origin.isBlank()
            ? ("Base: " + base)
            : ("Base: " + base + " \u2022 Origem: " + origin);
        tooltip.add(Component.literal(line).withStyle(ChatFormatting.GRAY));

        EnumMap<AttachmentType, ResourceLocation> atts = getAttachments(stack);
        if (atts.isEmpty()) {
            tooltip.add(Component.literal("Configura\u00e7\u00e3o: Padr\u00e3o (sem attachments)").withStyle(ChatFormatting.DARK_GRAY));
        } else {
            tooltip.add(Component.literal("Attachments (" + atts.size() + "):").withStyle(ChatFormatting.GOLD));
            for (Map.Entry<AttachmentType, ResourceLocation> e : atts.entrySet()) {
                String attName = TimelessAPI.getCommonAttachmentIndex(e.getValue())
                    .map(idx -> Component.translatable(idx.getPojo().getName()).getString())
                    .orElse(e.getValue().toString());
                tooltip.add(Component.literal("  - " + e.getKey().name() + ": " + attName).withStyle(ChatFormatting.YELLOW));
            }
        }
        tooltip.add(Component.literal("Use na Bancada de Armeiro (3D) ou Assembly Machine do HBM.").withStyle(ChatFormatting.DARK_AQUA));
    }
}
