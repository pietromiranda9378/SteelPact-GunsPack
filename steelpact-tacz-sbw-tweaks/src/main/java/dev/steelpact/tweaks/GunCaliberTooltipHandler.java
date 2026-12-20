package dev.steelpact.tweaks;

import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.resource.index.CommonGunIndex;
import com.tacz.guns.resource.pojo.data.gun.BulletData;
import com.tacz.guns.resource.pojo.data.gun.ExtraDamage;
import com.tacz.guns.resource.pojo.data.gun.GunData;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;

import java.util.List;
import java.util.Locale;

/**
 * Displays standardized caliber-based damage, penetration, and velocity in TaCZ gun tooltips
 * so players see the actual runtime ballistic values instead of conflicting raw pack JSON numbers.
 */
public final class GunCaliberTooltipHandler {
    private GunCaliberTooltipHandler() {}

    public static void onItemTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        if (stack == null || stack.isEmpty()) return;
        IGun gun = IGun.getIGunOrNull(stack);
        if (gun == null) return;
        ResourceLocation gunId = gun.getGunId(stack);
        if (gunId == null) return;

        CommonGunIndex index = TimelessAPI.getCommonGunIndex(gunId).orElse(null);
        if (index == null || "rpg".equalsIgnoreCase(index.getType())) return;
        GunData data = index.getGunData();
        if (data == null || data.getBulletData() == null) return;

        BulletData bullet = data.getBulletData();
        ExtraDamage extra = bullet.getExtraDamage();
        float dmg = bullet.getDamageAmount();
        int pellets = Math.max(1, bullet.getBulletAmount());
        float penPct = extra == null ? 0.0f : extra.getArmorIgnore() * 100.0f;
        float speedMs = bullet.getSpeed() * 2.0f * 20.0f; // GlobalBulletSpeedModifier=2.0, ticks->s

        List<Component> tip = event.getToolTip();
        // Remove conflicting raw "Damage" lines from pack/TaCZ descriptions when present
        tip.removeIf(c -> {
            String s = c.getString().toLowerCase(Locale.ROOT).trim();
            return s.startsWith("damage:") || s.startsWith("dano:") || s.startsWith("伤害:");
        });

        String ammoLabel = data.getAmmoId() == null ? "?" : data.getAmmoId().getPath().toUpperCase(Locale.ROOT);
        String dmgText = pellets > 1
            ? String.format(Locale.ROOT, "%.1fx%d (%.1f)", dmg, pellets, dmg * pellets)
            : String.format(Locale.ROOT, "%.1f", dmg);
        tip.add(Component.literal("Balística SteelPact (" + ammoLabel + ")")
            .withStyle(ChatFormatting.GOLD));
        tip.add(Component.literal("  Dano (calibre/munição): " + dmgText + " | Pen.: " + String.format(Locale.ROOT, "%.0f%%", penPct))
            .withStyle(ChatFormatting.GRAY));
        tip.add(Component.literal("  Vel. boca: " + String.format(Locale.ROOT, "%.0f m/s", speedMs))
            .withStyle(ChatFormatting.DARK_GRAY));
    }
}
