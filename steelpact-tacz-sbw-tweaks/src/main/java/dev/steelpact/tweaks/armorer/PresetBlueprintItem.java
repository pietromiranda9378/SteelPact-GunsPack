package dev.steelpact.tweaks.armorer;

import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.api.item.attachment.AttachmentType;
import com.tacz.guns.api.item.builder.AttachmentItemBuilder;
import com.tacz.guns.api.item.builder.GunItemBuilder;
import dev.steelpact.tweaks.WeaponDesignationHandler;
import dev.steelpact.tweaks.armor.SteelPactItems;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.Nullable;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Physical, reusable blueprint issued freely by the Blueprint Box (overridden
 * superbwarfare:blueprint_research_table) or customized in the 3D Armorer Workbench
 * (overridden tacz:gun_smith_table).
 *
 * Supports both weapons (Kind="gun", with optional attachments & national designation)
 * and vehicles (Kind="vehicle", storing the SBW/VehiclePack EntityType ID).
 */
public class PresetBlueprintItem extends Item {

    public static final String NBT_KIND = "Kind";
    public static final String KIND_GUN = "gun";
    public static final String KIND_VEHICLE = "vehicle";

    public static final String NBT_GUN_ID = "GunId";
    public static final String NBT_VEHICLE_ID = "VehicleId";
    public static final String NBT_TIER = "Tier";
    public static final String NBT_BASE_NAME = "BaseName";
    public static final String NBT_DESIGNATION = "Designation";
    public static final String NBT_ORIGIN = "Origin";
    public static final String NBT_ATTACHMENTS = "Attachments";

    public static final ResourceLocation HBM_BLUEPRINT_ID = new ResourceLocation("hbm", "steelpact_blueprint");

    public PresetBlueprintItem() {
        super(new Item.Properties().stacksTo(1));
    }

    /**
     * Resolves the native HBM {@code hbm:steelpact_blueprint} item when HBM is present,
     * falling back to the legacy {@code steelpact_tweaks:preset_blueprint} item otherwise.
     */
    public static Item resolveBlueprintItem() {
        Item hbmItem = ForgeRegistries.ITEMS.getValue(HBM_BLUEPRINT_ID);
        if (hbmItem != null && hbmItem != Items.AIR) {
            return hbmItem;
        }
        return SteelPactItems.PRESET_BLUEPRINT.get();
    }

    /** Returns true for either native {@code hbm:steelpact_blueprint} or legacy {@code steelpact_tweaks:preset_blueprint}. */
    public static boolean isAnyBlueprint(@Nullable ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        if (stack.getItem() == SteelPactItems.PRESET_BLUEPRINT.get()) {
            return true;
        }
        ResourceLocation key = ForgeRegistries.ITEMS.getKey(stack.getItem());
        return HBM_BLUEPRINT_ID.equals(key);
    }

    public static ItemStack createBlueprint(ResourceLocation gunId,
                                            String baseName,
                                            String designation,
                                            String origin,
                                            Map<AttachmentType, ResourceLocation> attachments,
                                            Item selfItem) {
        ItemStack stack = new ItemStack(selfItem);
        CompoundTag tag = stack.getOrCreateTag();
        tag.putString(NBT_KIND, KIND_GUN);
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

    public static ItemStack createVehicleBlueprint(ResourceLocation vehicleId,
                                                   String baseName,
                                                   int tier,
                                                   String origin,
                                                   Item selfItem) {
        ItemStack stack = new ItemStack(selfItem);
        CompoundTag tag = stack.getOrCreateTag();
        tag.putString(NBT_KIND, KIND_VEHICLE);
        tag.putString(NBT_VEHICLE_ID, vehicleId.toString());
        tag.putInt(NBT_TIER, Math.max(1, Math.min(5, tier)));
        if (baseName != null && !baseName.isBlank()) {
            tag.putString(NBT_BASE_NAME, baseName.trim());
        }
        if (origin != null && !origin.isBlank()) {
            tag.putString(NBT_ORIGIN, origin.trim());
        }
        return stack;
    }

    public static String getKind(ItemStack bp) {
        if (bp == null || bp.isEmpty() || !bp.hasTag()) {
            return "";
        }
        String k = bp.getTag().getString(NBT_KIND);
        if (!k.isEmpty()) {
            return k;
        }
        if (!bp.getTag().getString(NBT_VEHICLE_ID).isEmpty()) {
            return KIND_VEHICLE;
        }
        return !bp.getTag().getString(NBT_GUN_ID).isEmpty() ? KIND_GUN : "";
    }

    public static boolean isVehicleBlueprint(ItemStack bp) {
        return KIND_VEHICLE.equals(getKind(bp)) && getVehicleId(bp) != null;
    }

    @Nullable
    public static ResourceLocation getGunId(ItemStack bp) {
        if (bp == null || bp.isEmpty() || !bp.hasTag()) {
            return null;
        }
        String raw = bp.getTag().getString(NBT_GUN_ID);
        return raw.isEmpty() ? null : ResourceLocation.tryParse(raw);
    }

    @Nullable
    public static ResourceLocation getVehicleId(ItemStack bp) {
        if (bp == null || bp.isEmpty() || !bp.hasTag()) {
            return null;
        }
        String raw = bp.getTag().getString(NBT_VEHICLE_ID);
        return raw.isEmpty() ? null : ResourceLocation.tryParse(raw);
    }

    public static int getTier(ItemStack bp) {
        if (bp == null || bp.isEmpty() || !bp.hasTag()) {
            return 0;
        }
        return bp.getTag().getInt(NBT_TIER);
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

    /**
     * Resolves the matching SBW vehicle container ItemStack for a vehicle blueprint.
     */
    public static ItemStack buildVehicleContainerFromBlueprint(ItemStack bp) {
        ResourceLocation vehId = getVehicleId(bp);
        if (vehId == null) {
            return ItemStack.EMPTY;
        }
        return BlueprintCatalogIndex.findVehicleContainer(vehId.toString());
    }

    @Override
    public Component getName(ItemStack stack) {
        if (isVehicleBlueprint(stack)) {
            String base = getBaseName(stack);
            if (base.isBlank()) {
                ResourceLocation vid = getVehicleId(stack);
                base = vid != null ? vid.toString() : "Ve\u00edculo";
            }
            return Component.literal("Planta: " + base).withStyle(ChatFormatting.GOLD);
        }
        String des = getDesignation(stack);
        if (!des.isBlank()) {
            return Component.literal("Planta: " + des).withStyle(ChatFormatting.AQUA);
        }
        String base = getBaseName(stack);
        if (!base.isBlank()) {
            return Component.literal("Planta: " + base).withStyle(ChatFormatting.AQUA);
        }
        return super.getName(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        if (isVehicleBlueprint(stack)) {
            ResourceLocation vid = getVehicleId(stack);
            int tier = getTier(stack);
            String origin = getOrigin(stack);
            String meta = (tier > 0 ? ("Tier " + tier) : "Ve\u00edculo")
                + (origin.isBlank() ? "" : (" \u2022 " + origin));
            tooltip.add(Component.literal(meta).withStyle(ChatFormatting.GRAY));
            tooltip.add(Component.literal(vid != null ? vid.toString() : "").withStyle(ChatFormatting.DARK_GRAY));
            tooltip.add(Component.literal("Coloque no slot 1 da Assembly Machine (HBM).").withStyle(ChatFormatting.DARK_AQUA));
            return;
        }
        ResourceLocation gunId = getGunId(stack);
        if (gunId == null) {
            tooltip.add(Component.literal("Pegue uma planta na Caixa de Blueprints.").withStyle(ChatFormatting.GRAY));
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
            tooltip.add(Component.literal("Config: Padr\u00e3o").withStyle(ChatFormatting.DARK_GRAY));
        } else {
            tooltip.add(Component.literal("Attachments: " + atts.size() + " instalado(s)").withStyle(ChatFormatting.YELLOW));
        }
        tooltip.add(Component.literal("Editar Armamento (Bancada) ou Assembly Machine (HBM).").withStyle(ChatFormatting.DARK_AQUA));
    }
}
