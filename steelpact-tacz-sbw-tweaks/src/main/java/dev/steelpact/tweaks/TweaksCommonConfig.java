package dev.steelpact.tweaks;

import net.minecraftforge.common.ForgeConfigSpec;

public final class TweaksCommonConfig {
    public static final ForgeConfigSpec SPEC;

    public static final ForgeConfigSpec.BooleanValue ENABLE_GUN_DURABILITY;
    public static final ForgeConfigSpec.BooleanValue OVERHAUL_STRONGER_RECOIL;
    public static final ForgeConfigSpec.BooleanValue OVERHAUL_HEALTH_SYSTEM;
    public static final ForgeConfigSpec.BooleanValue OVERHAUL_STAMINA;
    public static final ForgeConfigSpec.BooleanValue OVERHAUL_MAGAZINE_RETENTION;
    public static final ForgeConfigSpec.IntValue WEAPON_IMMERSION_SYSTEM;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();

        builder.push("tacz_overhaul");
        ENABLE_GUN_DURABILITY = builder
            .comment("Enable TaCZ Overhaul gun durability, wear, and jamming mechanics.")
            .define("enableGunDurability", false);
        OVERHAUL_STRONGER_RECOIL = builder
            .comment("Enable TaCZ Overhaul stronger recoil multiplier.")
            .define("enableStrongerRecoil", false);
        OVERHAUL_HEALTH_SYSTEM = builder
            .comment("Enable TaCZ Overhaul Advanced Health System.")
            .define("enableHealthSystem", true);
        OVERHAUL_STAMINA = builder
            .comment("Enable TaCZ Overhaul stamina mechanics.")
            .define("enableStamina", true);
        OVERHAUL_MAGAZINE_RETENTION = builder
            .comment("Enable TaCZ Overhaul magazine retention mechanics.")
            .define("enableMagazineRetention", true);
        builder.pop();

        builder.push("immersion");
        WEAPON_IMMERSION_SYSTEM = builder
            .comment("Weapon Immersion System (Free Aim / Recoil Kick / Sway): 1 = TaCZ Additions, 2 = TaCZ Overhaul (default)")
            .defineInRange("weaponImmersionSystem", 2, 1, 2);
        builder.pop();

        SPEC = builder.build();
    }

    public static boolean isAdditionsImmersionEnabled() {
        try {
            return WEAPON_IMMERSION_SYSTEM.get() == 1;
        } catch (Exception ignored) {
            return false;
        }
    }

    public static boolean isOverhaulImmersionEnabled() {
        try {
            return WEAPON_IMMERSION_SYSTEM.get() == 2;
        } catch (Exception ignored) {
            return true;
        }
    }

    private TweaksCommonConfig() {}
}
