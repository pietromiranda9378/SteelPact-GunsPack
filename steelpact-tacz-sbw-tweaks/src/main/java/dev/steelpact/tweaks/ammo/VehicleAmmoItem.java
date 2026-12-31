package dev.steelpact.tweaks.ammo;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;

/**
 * Specific real-world vehicle munition item (belt/clip for MGs & autocannons, unitary for
 * tank shells, rockets, ATGMs, SAMs, AAMs, AGMs, cruise missiles, and bombs).
 */
public class VehicleAmmoItem extends Item {
    private final AmmoCatalogRegistry.AmmoEntry entry;

    public VehicleAmmoItem(AmmoCatalogRegistry.AmmoEntry entry) {
        super(new Properties()
            .stacksTo(entry.maxStack)
            .rarity(rarityForTier(entry.tier)));
        this.entry = entry;
    }

    public AmmoCatalogRegistry.AmmoEntry getEntry() {
        return entry;
    }

    private static Rarity rarityForTier(int tier) {
        return switch (tier) {
            case 2 -> Rarity.UNCOMMON;
            case 3 -> Rarity.RARE;
            case 4, 5 -> Rarity.EPIC;
            default -> Rarity.COMMON;
        };
    }
}
