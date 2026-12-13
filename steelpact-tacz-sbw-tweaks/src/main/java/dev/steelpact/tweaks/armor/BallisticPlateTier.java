package dev.steelpact.tweaks.armor;

import dev.steelpact.tweaks.TweaksCommonConfig;
import net.minecraftforge.common.ForgeConfigSpec;

public enum BallisticPlateTier {
    NIJ_1(
        "ballistic_plate_nij_1",
        "Nível I (Obsoleto)",
        "Flexível (fora de uso)",
        "Calibres leves antigos (.22 LR, .380 ACP)",
        0,
        12,
        2.0,
        0.22,
        TweaksCommonConfig.PLATE_NIJ1_DURABILITY,
        TweaksCommonConfig.PLATE_NIJ1_MAX_RHA_MM,
        TweaksCommonConfig.PLATE_NIJ1_BLUNT_FRACTION
    ),
    NIJ_2A(
        "ballistic_plate_nij_2a",
        "Nível IIA (Obsoleto)",
        "Flexível (fora de uso)",
        "Munições de baixa velocidade (9mm, .40 S&W)",
        1,
        18,
        3.0,
        0.20,
        TweaksCommonConfig.PLATE_NIJ2A_DURABILITY,
        TweaksCommonConfig.PLATE_NIJ2A_MAX_RHA_MM,
        TweaksCommonConfig.PLATE_NIJ2A_BLUNT_FRACTION
    ),
    NIJ_2(
        "ballistic_plate_nij_2",
        "Nível II",
        "Flexível",
        "9mm de maior velocidade e .357 Magnum",
        2,
        25,
        5.5,
        0.18,
        TweaksCommonConfig.PLATE_NIJ2_DURABILITY,
        TweaksCommonConfig.PLATE_NIJ2_MAX_RHA_MM,
        TweaksCommonConfig.PLATE_NIJ2_BLUNT_FRACTION
    ),
    NIJ_3A(
        "ballistic_plate_nij_3a",
        "Nível IIIA",
        "Flexível (limite maleável)",
        "Pistolas potentes (9mm +P, .44 Magnum)",
        3,
        35,
        9.0,
        0.16,
        TweaksCommonConfig.PLATE_NIJ3A_DURABILITY,
        TweaksCommonConfig.PLATE_NIJ3A_MAX_RHA_MM,
        TweaksCommonConfig.PLATE_NIJ3A_BLUNT_FRACTION
    ),
    NIJ_3(
        "ballistic_plate_nij_3",
        "Nível III",
        "Placa rígida",
        "Fuzil padrão (7,62×51mm NATO M80 s/ AP)",
        5,
        55,
        15.5,
        0.10,
        TweaksCommonConfig.PLATE_NIJ3_DURABILITY,
        TweaksCommonConfig.PLATE_NIJ3_MAX_RHA_MM,
        TweaksCommonConfig.PLATE_NIJ3_BLUNT_FRACTION
    ),
    NIJ_4(
        "ballistic_plate_nij_4",
        "Nível IV",
        "Placa rígida",
        "Munições perfurantes de fuzil (.30-06 M2 AP)",
        6,
        80,
        24.0,
        0.08,
        TweaksCommonConfig.PLATE_NIJ4_DURABILITY,
        TweaksCommonConfig.PLATE_NIJ4_MAX_RHA_MM,
        TweaksCommonConfig.PLATE_NIJ4_BLUNT_FRACTION
    );

    public final String itemId;
    public final String nijLabel;
    public final String armorType;
    public final String protectsDesc;
    public final int maxCaliberTier;
    public final int defaultDurability;
    public final double defaultMaxRhaMm;
    public final double defaultBluntFraction;
    private final ForgeConfigSpec.IntValue cfgDurability;
    private final ForgeConfigSpec.DoubleValue cfgMaxRhaMm;
    private final ForgeConfigSpec.DoubleValue cfgBluntFraction;

    BallisticPlateTier(
        String itemId,
        String nijLabel,
        String armorType,
        String protectsDesc,
        int maxCaliberTier,
        int defaultDurability,
        double defaultMaxRhaMm,
        double defaultBluntFraction,
        ForgeConfigSpec.IntValue cfgDurability,
        ForgeConfigSpec.DoubleValue cfgMaxRhaMm,
        ForgeConfigSpec.DoubleValue cfgBluntFraction
    ) {
        this.itemId = itemId;
        this.nijLabel = nijLabel;
        this.armorType = armorType;
        this.protectsDesc = protectsDesc;
        this.maxCaliberTier = maxCaliberTier;
        this.defaultDurability = defaultDurability;
        this.defaultMaxRhaMm = defaultMaxRhaMm;
        this.defaultBluntFraction = defaultBluntFraction;
        this.cfgDurability = cfgDurability;
        this.cfgMaxRhaMm = cfgMaxRhaMm;
        this.cfgBluntFraction = cfgBluntFraction;
    }

    public int getDurability() {
        try {
            return cfgDurability.get();
        } catch (Exception ignored) {
            return defaultDurability;
        }
    }

    public double getMaxRhaMm() {
        try {
            return cfgMaxRhaMm.get();
        } catch (Exception ignored) {
            return defaultMaxRhaMm;
        }
    }

    public double getBluntFraction() {
        try {
            return cfgBluntFraction.get();
        } catch (Exception ignored) {
            return defaultBluntFraction;
        }
    }
}
