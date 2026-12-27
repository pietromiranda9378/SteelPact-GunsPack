package dev.steelpact.tweaks;

import net.minecraftforge.common.ForgeConfigSpec;

public final class TweaksConfig {
    public static final ForgeConfigSpec SPEC;

    public static final ForgeConfigSpec.BooleanValue HIDE_TACZ_CROSSHAIR;
    public static final ForgeConfigSpec.BooleanValue HIDE_TACZ_HITMARKER;
    public static final ForgeConfigSpec.BooleanValue HIDE_TACZ_KILLFEED;

    public static final ForgeConfigSpec.BooleanValue HIDE_SBW_CROSSHAIR;
    public static final ForgeConfigSpec.BooleanValue HIDE_SBW_HITMARKER;
    public static final ForgeConfigSpec.BooleanValue HIDE_SBW_KILLFEED;

    public static final ForgeConfigSpec.BooleanValue ENABLE_FIRST_PERSON_BODY;
    public static final ForgeConfigSpec.BooleanValue ENABLE_PIP_SCOPES;
    public static final ForgeConfigSpec.BooleanValue ENABLE_PHYSICAL_ITEM_DROPS;

    public static final ForgeConfigSpec.BooleanValue ENABLE_POST_SPRINT_SWAY;
    public static final ForgeConfigSpec.DoubleValue POST_SPRINT_SWAY_STRENGTH;
    public static final ForgeConfigSpec.BooleanValue ENABLE_SUPPRESSION_TREMOR;
    public static final ForgeConfigSpec.DoubleValue SUPPRESSION_TREMOR_STRENGTH;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();

        builder.push("tacz");
        HIDE_TACZ_CROSSHAIR = builder
            .comment("Hide TaCZ hip-fire crosshair")
            .define("hideTaczCrosshair", true);
        HIDE_TACZ_HITMARKER = builder
            .comment("Hide TaCZ hitmarker and kill marker")
            .define("hideTaczHitmarker", true);
        HIDE_TACZ_KILLFEED = builder
            .comment("Hide TaCZ killfeed / kill counter overlay")
            .define("hideTaczKillfeed", true);
        builder.pop();

        builder.push("superbwarfare");
        HIDE_SBW_CROSSHAIR = builder
            .comment("Hide Superb Warfare gun crosshair")
            .define("hideSbwCrosshair", true);
        HIDE_SBW_HITMARKER = builder
            .comment("Hide Superb Warfare hitmarker, headshot marker, and kill marker")
            .define("hideSbwHitmarker", true);
        HIDE_SBW_KILLFEED = builder
            .comment("Hide Superb Warfare killfeed overlay")
            .define("hideSbwKillfeed", true);
        builder.pop();

        builder.push("tacz_overhaul");
        ENABLE_FIRST_PERSON_BODY = builder
            .comment("Enable TaCZ Overhaul first-person body rendering.")
            .define("enableFirstPersonBody", false);
        ENABLE_PIP_SCOPES = builder
            .comment("Enable TaCZ Overhaul PiP scopes.")
            .define("enablePipScopes", false);
        ENABLE_PHYSICAL_ITEM_DROPS = builder
            .comment("Enable TaCZ Overhaul physical item drops.")
            .define("enablePhysicalItemDrops", false);
        builder.pop();

        builder.push("sway_and_suppression");
        ENABLE_POST_SPRINT_SWAY = builder
            .comment("Enable temporary weapon sway penalty after sprinting.")
            .define("enablePostSprintSway", true);
        POST_SPRINT_SWAY_STRENGTH = builder
            .comment("Strength multiplier for post-sprint weapon sway.")
            .defineInRange("postSprintSwayStrength", 1.0, 0.0, 4.0);
        ENABLE_SUPPRESSION_TREMOR = builder
            .comment("Enable aim tremor while suppressed (integrated with Suppression Mod).")
            .define("enableSuppressionTremor", true);
        SUPPRESSION_TREMOR_STRENGTH = builder
            .comment("Strength multiplier for suppression aim tremor.")
            .defineInRange("suppressionTremorStrength", 1.0, 0.0, 4.0);
        builder.pop();

        SPEC = builder.build();
    }

    private TweaksConfig() {}
}
