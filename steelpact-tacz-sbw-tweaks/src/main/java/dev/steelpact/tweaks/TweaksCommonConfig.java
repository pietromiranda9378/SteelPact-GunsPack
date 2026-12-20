package dev.steelpact.tweaks;

import net.minecraftforge.common.ForgeConfigSpec;

public final class TweaksCommonConfig {
    public static final ForgeConfigSpec SPEC;

    public static final ForgeConfigSpec.BooleanValue ENABLE_GUN_DURABILITY;
    public static final ForgeConfigSpec.BooleanValue OVERHAUL_STRONGER_RECOIL;
    public static final ForgeConfigSpec.BooleanValue OVERHAUL_HEALTH_SYSTEM;
    public static final ForgeConfigSpec.BooleanValue OVERHAUL_STAMINA;
    public static final ForgeConfigSpec.BooleanValue OVERHAUL_MAGAZINE_RETENTION;
    public static final ForgeConfigSpec.BooleanValue OVERHAUL_RELOAD_WHILE_SPRINTING;
    public static final ForgeConfigSpec.IntValue WEAPON_IMMERSION_SYSTEM;

    public static final ForgeConfigSpec.BooleanValue PLATE_REQUIRE_GANESHA_VEST;
    public static final ForgeConfigSpec.BooleanValue PLATE_PROTECT_THORAX_ONLY;

    public static final ForgeConfigSpec.IntValue PLATE_NIJ1_DURABILITY;
    public static final ForgeConfigSpec.DoubleValue PLATE_NIJ1_MAX_RHA_MM;
    public static final ForgeConfigSpec.DoubleValue PLATE_NIJ1_BLUNT_FRACTION;

    public static final ForgeConfigSpec.IntValue PLATE_NIJ2A_DURABILITY;
    public static final ForgeConfigSpec.DoubleValue PLATE_NIJ2A_MAX_RHA_MM;
    public static final ForgeConfigSpec.DoubleValue PLATE_NIJ2A_BLUNT_FRACTION;

    public static final ForgeConfigSpec.IntValue PLATE_NIJ2_DURABILITY;
    public static final ForgeConfigSpec.DoubleValue PLATE_NIJ2_MAX_RHA_MM;
    public static final ForgeConfigSpec.DoubleValue PLATE_NIJ2_BLUNT_FRACTION;

    public static final ForgeConfigSpec.IntValue PLATE_NIJ3A_DURABILITY;
    public static final ForgeConfigSpec.DoubleValue PLATE_NIJ3A_MAX_RHA_MM;
    public static final ForgeConfigSpec.DoubleValue PLATE_NIJ3A_BLUNT_FRACTION;

    public static final ForgeConfigSpec.IntValue PLATE_NIJ3_DURABILITY;
    public static final ForgeConfigSpec.DoubleValue PLATE_NIJ3_MAX_RHA_MM;
    public static final ForgeConfigSpec.DoubleValue PLATE_NIJ3_BLUNT_FRACTION;

    public static final ForgeConfigSpec.IntValue PLATE_NIJ4_DURABILITY;
    public static final ForgeConfigSpec.DoubleValue PLATE_NIJ4_MAX_RHA_MM;
    public static final ForgeConfigSpec.DoubleValue PLATE_NIJ4_BLUNT_FRACTION;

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
            .define("enableStamina", false);
        OVERHAUL_MAGAZINE_RETENTION = builder
            .comment("Enable TaCZ Overhaul magazine retention mechanics.")
            .define("enableMagazineRetention", true);
        OVERHAUL_RELOAD_WHILE_SPRINTING = builder
            .comment("Allow reloading while sprinting (TaCZ Overhaul).")
            .define("reloadWhileSprinting", false);
        builder.pop();

        builder.push("immersion");
        WEAPON_IMMERSION_SYSTEM = builder
            .comment("Weapon Immersion System (Free Aim / Recoil Kick / Sway): 1 = TaCZ Additions, 2 = TaCZ Overhaul (default)")
            .defineInRange("weaponImmersionSystem", 2, 1, 2);
        builder.pop();

        builder.push("ballistic_plates");
        PLATE_REQUIRE_GANESHA_VEST = builder
            .comment("Exigir um colete Ganesha (namespace tap_armors, slot de calças) para equipar e manter placas balísticas no Curios.")
            .define("requireGaneshaVest", true);
        PLATE_PROTECT_THORAX_ONLY = builder
            .comment("Placa balística protege apenas o tórax (braços e pernas sempre expostos).")
            .define("protectThoraxOnly", true);

        PLATE_NIJ1_DURABILITY = builder.comment("NIJ I (Obsoleto) - Durabilidade inicial da placa").defineInRange("nij1Durability", 12, 1, 1000);
        PLATE_NIJ1_MAX_RHA_MM = builder.comment("NIJ I - Penetração máxima bloqueada (mm RHA eq.)").defineInRange("nij1MaxRhaMm", 2.0, 0.0, 200.0);
        PLATE_NIJ1_BLUNT_FRACTION = builder.comment("NIJ I - Fração de blunt damage transmitido ao reter projétil").defineInRange("nij1BluntFraction", 0.22, 0.0, 1.0);

        PLATE_NIJ2A_DURABILITY = builder.comment("NIJ IIA (Obsoleto) - Durabilidade inicial da placa").defineInRange("nij2aDurability", 18, 1, 1000);
        PLATE_NIJ2A_MAX_RHA_MM = builder.comment("NIJ IIA - Penetração máxima bloqueada (mm RHA eq.)").defineInRange("nij2aMaxRhaMm", 3.0, 0.0, 200.0);
        PLATE_NIJ2A_BLUNT_FRACTION = builder.comment("NIJ IIA - Fração de blunt damage transmitido").defineInRange("nij2aBluntFraction", 0.20, 0.0, 1.0);

        PLATE_NIJ2_DURABILITY = builder.comment("NIJ II (Flexível) - Durabilidade inicial da placa").defineInRange("nij2Durability", 25, 1, 1000);
        PLATE_NIJ2_MAX_RHA_MM = builder.comment("NIJ II - Penetração máxima bloqueada (mm RHA eq.)").defineInRange("nij2MaxRhaMm", 5.5, 0.0, 200.0);
        PLATE_NIJ2_BLUNT_FRACTION = builder.comment("NIJ II - Fração de blunt damage transmitido").defineInRange("nij2BluntFraction", 0.18, 0.0, 1.0);

        PLATE_NIJ3A_DURABILITY = builder.comment("NIJ IIIA (Flexível) - Durabilidade inicial da placa").defineInRange("nij3aDurability", 35, 1, 1000);
        PLATE_NIJ3A_MAX_RHA_MM = builder.comment("NIJ IIIA - Penetração máxima bloqueada (mm RHA eq.)").defineInRange("nij3aMaxRhaMm", 9.0, 0.0, 200.0);
        PLATE_NIJ3A_BLUNT_FRACTION = builder.comment("NIJ IIIA - Fração de blunt damage transmitido").defineInRange("nij3aBluntFraction", 0.16, 0.0, 1.0);

        PLATE_NIJ3_DURABILITY = builder.comment("NIJ III (Placa Rígida) - Durabilidade inicial da placa").defineInRange("nij3Durability", 55, 1, 1000);
        PLATE_NIJ3_MAX_RHA_MM = builder.comment("NIJ III - Penetração máxima bloqueada (mm RHA eq.)").defineInRange("nij3MaxRhaMm", 15.5, 0.0, 200.0);
        PLATE_NIJ3_BLUNT_FRACTION = builder.comment("NIJ III - Fração de blunt damage transmitido").defineInRange("nij3BluntFraction", 0.10, 0.0, 1.0);

        PLATE_NIJ4_DURABILITY = builder.comment("NIJ IV (Placa Rígida) - Durabilidade inicial da placa").defineInRange("nij4Durability", 80, 1, 1000);
        PLATE_NIJ4_MAX_RHA_MM = builder.comment("NIJ IV - Penetração máxima bloqueada (mm RHA eq.)").defineInRange("nij4MaxRhaMm", 24.0, 0.0, 200.0);
        PLATE_NIJ4_BLUNT_FRACTION = builder.comment("NIJ IV - Fração de blunt damage transmitido").defineInRange("nij4BluntFraction", 0.08, 0.0, 1.0);
        builder.pop();

        SPEC = builder.build();
    }

    private static volatile Integer serverWeaponImmersionOverride = null;

    public static void setServerWeaponImmersionOverride(Integer value) {
        serverWeaponImmersionOverride = value;
    }

    public static int getEffectiveWeaponImmersionSystem() {
        Integer override = serverWeaponImmersionOverride;
        if (override != null) {
            return override;
        }
        try {
            return WEAPON_IMMERSION_SYSTEM.get();
        } catch (Exception ignored) {
            return 2;
        }
    }

    public static boolean isAdditionsImmersionEnabled() {
        return getEffectiveWeaponImmersionSystem() == 1;
    }

    public static boolean isOverhaulImmersionEnabled() {
        return getEffectiveWeaponImmersionSystem() == 2;
    }

    public static void resetImmersionRuntimeState() {
        try {
            Class<?> ov = Class.forName("vn.taczdof.AimRecoilRev13");
            ov.getMethod("clear").invoke(null);
        } catch (Throwable ignored) {
        }
        try {
            Class<?> ad = Class.forName("com.raiiiden.taczadditions.client.FreeAimHandler");
            ad.getMethod("reset").invoke(null);
        } catch (Throwable ignored) {
        }
    }

    private TweaksCommonConfig() {}
}
