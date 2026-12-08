package dev.steelpact.tweaks.compat;

import net.minecraft.world.entity.Entity;

/**
 * Common static compatibility helpers for TaCZ 1.2.0 methods on TaCZ 1.1.8.
 */
public final class TaczStaticCompat {
    private TaczStaticCompat() {
    }

    public static boolean isBulletDamageIgnored(Entity entity) {
        return false;
    }
}
