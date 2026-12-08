package dev.steelpact.tweaks.mixin;

import com.tacz.guns.util.EntityUtil;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(value = EntityUtil.class, remap = false)
public abstract class TaczEntityUtilCompatMixin {
    private static boolean isBulletDamageIgnored(Entity entity) {
        return false;
    }
}
