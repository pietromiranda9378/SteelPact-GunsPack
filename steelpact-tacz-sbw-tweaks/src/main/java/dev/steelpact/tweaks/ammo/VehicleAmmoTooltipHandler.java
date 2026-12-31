package dev.steelpact.tweaks.ammo;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;

import java.util.List;
import java.util.Locale;

/**
 * Renders standardized, localized (pt_br / pt_pt / en_us / en_gb) ballistic stat cards for
 * all specific SteelPact vehicle ammunition items, replacing any generic legacy description.
 */
public final class VehicleAmmoTooltipHandler {
    private VehicleAmmoTooltipHandler() {}

    public static void onItemTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        if (stack == null || stack.isEmpty()) return;
        AmmoCatalogRegistry.AmmoEntry e = AmmoCatalogRegistry.byItem(stack.getItem());
        if (e == null) return;

        List<Component> tip = event.getToolTip();
        // Keep only the item name line (index 0) and strip any stale generic lines
        while (tip.size() > 1) {
            tip.remove(1);
        }

        ChatFormatting typeColor = colorForType(e);
        ChatFormatting tierColor = switch (e.tier) {
            case 0 -> ChatFormatting.GRAY;
            case 1 -> ChatFormatting.WHITE;
            case 2 -> ChatFormatting.GREEN;
            case 3 -> ChatFormatting.AQUA;
            case 4 -> ChatFormatting.LIGHT_PURPLE;
            default -> ChatFormatting.GOLD;
        };

        // Header: Tier + Type + Flags
        StringBuilder badges = new StringBuilder();
        if (e.du) badges.append(" [DU]");
        if (e.tandem) badges.append(" [TANDEM]");
        if (e.guided) badges.append(e.seeker != null ? " [" + e.seeker + "]" : " [GUIDED]");
        tip.add(Component.translatable("tooltip.steelpact_tweaks.ammo.tier_type",
            Component.literal("T" + e.tier).withStyle(tierColor, ChatFormatting.BOLD),
            Component.literal(e.shellType + badges).withStyle(typeColor)
        ).withStyle(ChatFormatting.GRAY));

        // Belt/pack count when loadAmount > 1 (MG / Autocannon belts)
        if (e.loadAmount > 1) {
            tip.add(Component.translatable("tooltip.steelpact_tweaks.ammo.belt_rounds", e.loadAmount)
                .withStyle(ChatFormatting.DARK_AQUA));
        }

        // Penetration
        if (e.penMm > 0) {
            String penTxt = e.pen1000Mm != null
                ? String.format(Locale.ROOT, "%.1f mm (%.0f mm @ 1km)", e.penMm, e.pen1000Mm)
                : String.format(Locale.ROOT, "%.1f mm", e.penMm);
            tip.add(Component.translatable("tooltip.steelpact_tweaks.ammo.pen", penTxt)
                .withStyle(ChatFormatting.AQUA));
        } else {
            tip.add(Component.translatable("tooltip.steelpact_tweaks.ammo.pen_none")
                .withStyle(ChatFormatting.DARK_GRAY));
        }

        // Damage (x)
        int dmgMain = e.directDamage > 0 ? e.directDamage : e.blastDamage;
        if (e.hullDamage > 0 || e.moduleDamage > 0) {
            tip.add(Component.translatable("tooltip.steelpact_tweaks.ammo.damage_full",
                dmgMain, e.hullDamage, e.moduleDamage).withStyle(ChatFormatting.YELLOW));
        } else if (e.blastDamage > 0) {
            tip.add(Component.translatable("tooltip.steelpact_tweaks.ammo.damage_blast",
                e.blastDamage, String.format(Locale.ROOT, "%.1f", e.blastRadius)).withStyle(ChatFormatting.YELLOW));
        } else {
            tip.add(Component.translatable("tooltip.steelpact_tweaks.ammo.damage_simple", dmgMain)
                .withStyle(ChatFormatting.YELLOW));
        }

        // Dimensionless Overpressure Coefficient (y)
        ChatFormatting pColor = e.pressureCoeff >= 3.0 ? ChatFormatting.RED
            : (e.pressureCoeff >= 1.2 ? ChatFormatting.GOLD
            : (e.pressureCoeff > 0.0 ? ChatFormatting.YELLOW : ChatFormatting.DARK_GRAY));
        tip.add(Component.translatable("tooltip.steelpact_tweaks.ammo.pressure",
            String.format(Locale.ROOT, "%.2f", e.pressureCoeff)).withStyle(pColor));

        // Velocity
        String velTxt;
        if (e.velocityNote != null && !e.velocityNote.isEmpty()) {
            velTxt = e.velocityMs > 0 ? e.velocityMs + " m/s (" + e.velocityNote + ")" : e.velocityNote;
        } else if (e.velocityMs > 0) {
            velTxt = e.velocityMs + " m/s";
        } else {
            velTxt = "—";
        }
        tip.add(Component.translatable("tooltip.steelpact_tweaks.ammo.velocity", velTxt)
            .withStyle(ChatFormatting.GRAY));

        // Explosive mass (TNT eq.)
        if (e.tntKg > 0.0) {
            tip.add(Component.translatable("tooltip.steelpact_tweaks.ammo.tnt",
                String.format(Locale.ROOT, "%.2f kg", e.tntKg)).withStyle(ChatFormatting.GOLD));
        }

        // Guided Min / Max Range
        if (e.guided && (e.minRangeM != null || e.maxRangeM != null)) {
            String minStr = e.minRangeM != null ? e.minRangeM + " m" : "—";
            String maxStr = e.maxRangeM != null ? e.maxRangeM + " m" : "—";
            tip.add(Component.translatable("tooltip.steelpact_tweaks.ammo.range", minStr, maxStr)
                .withStyle(ChatFormatting.GREEN));
        }

        // SHIFT expanded details
        if (Screen.hasShiftDown()) {
            if (e.penCurveDist != null && e.penCurveMm != null && e.penCurveDist.length > 0) {
                StringBuilder curve = new StringBuilder();
                for (int i = 0; i < e.penCurveDist.length; i++) {
                    if (i > 0) curve.append(" | ");
                    curve.append(String.format(Locale.ROOT, "%.0fm:%.0f", e.penCurveDist[i], e.penCurveMm[i]));
                }
                tip.add(Component.translatable("tooltip.steelpact_tweaks.ammo.curve", curve.toString())
                    .withStyle(ChatFormatting.DARK_AQUA));
            }
            if (e.ricochet50Deg > 0.0) {
                tip.add(Component.translatable("tooltip.steelpact_tweaks.ammo.ricochet",
                    String.format(Locale.ROOT, "%.0f°", e.ricochet50Deg)).withStyle(ChatFormatting.GRAY));
            }
            if (e.costIndex > 0) {
                tip.add(Component.translatable("tooltip.steelpact_tweaks.ammo.cost_index", e.costIndex)
                    .withStyle(ChatFormatting.DARK_GRAY));
            }
            if (!e.platforms.isEmpty()) {
                int show = Math.min(5, e.platforms.size());
                String joined = String.join(", ", e.platforms.subList(0, show))
                    + (e.platforms.size() > show ? " (+" + (e.platforms.size() - show) + ")" : "");
                tip.add(Component.translatable("tooltip.steelpact_tweaks.ammo.platforms", joined)
                    .withStyle(ChatFormatting.DARK_GRAY));
            }
            if ("TANK_SHELL".equals(e.category)) {
                tip.add(Component.translatable("tooltip.steelpact_tweaks.ammo.rack_warn")
                    .withStyle(ChatFormatting.DARK_RED));
            }
        } else {
            tip.add(Component.translatable("tooltip.steelpact_tweaks.ammo.hold_shift")
                .withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
        }
    }

    private static ChatFormatting colorForType(AmmoCatalogRegistry.AmmoEntry e) {
        String st = (e.shellType + " " + e.category).toUpperCase(Locale.ROOT);
        if (st.contains("APFSDS") || st.contains("APDS") || st.contains("APCR")) return ChatFormatting.AQUA;
        if (st.contains("HEAT") || st.contains("ATGM")) return ChatFormatting.YELLOW;
        if (st.contains("TERMO") || st.contains("BOMB") || st.contains("GBU")) return ChatFormatting.RED;
        if (st.contains("AAM") || st.contains("SAM")) return ChatFormatting.LIGHT_PURPLE;
        if (st.contains("CRUISE") || st.contains("AGM")) return ChatFormatting.GOLD;
        if (st.contains("HE") || st.contains("APHE")) return ChatFormatting.GOLD;
        return ChatFormatting.WHITE;
    }
}
