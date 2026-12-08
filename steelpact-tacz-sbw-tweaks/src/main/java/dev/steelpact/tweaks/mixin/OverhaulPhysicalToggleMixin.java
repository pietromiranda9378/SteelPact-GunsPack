package dev.steelpact.tweaks.mixin;

import dev.steelpact.tweaks.TweaksConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import taczoverhaul.PhysicalToggle;

import java.util.Properties;

@Mixin(value = PhysicalToggle.class, remap = false)
public abstract class OverhaulPhysicalToggleMixin {
    @Redirect(
        method = "enabled",
        at = @At(
            value = "INVOKE",
            target = "Ljava/util/Properties;getProperty(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;"
        )
    )
    private static String steelpact$defaultPhysicalDropFalse(Properties props, String key, String defaultValue) {
        if ("physicalItemDrop".equals(key)) {
            try {
                return String.valueOf(TweaksConfig.ENABLE_PHYSICAL_ITEM_DROPS.get());
            } catch (Exception ignored) {
                return "false";
            }
        }
        return props.getProperty(key, defaultValue);
    }
}
