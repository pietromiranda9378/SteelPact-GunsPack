package dev.steelpact.tweaks;

import net.minecraftforge.common.ForgeConfigSpec;

public final class TweaksCommonConfig {
    public static final ForgeConfigSpec SPEC;

    public static final ForgeConfigSpec.BooleanValue ENABLE_GUN_DURABILITY;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();

        builder.push("tacz_overhaul");
        ENABLE_GUN_DURABILITY = builder
            .comment("Enable TaCZ Overhaul gun durability, wear, and jamming mechanics.")
            .define("enableGunDurability", false);
        builder.pop();

        SPEC = builder.build();
    }

    private TweaksCommonConfig() {}
}
