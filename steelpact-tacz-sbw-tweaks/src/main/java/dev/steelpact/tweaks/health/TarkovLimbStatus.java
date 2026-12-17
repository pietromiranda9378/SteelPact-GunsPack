package dev.steelpact.tweaks.health;

import net.minecraft.nbt.CompoundTag;
import vn.taczdof.limb.LimbState;

/**
 * Per-player Tarkov-style medical status layered on top of TaCZ Overhaul's 6-part LimbState:
 * 0 = HEAD, 1 = BODY (Thorax), 2 = LEFT_ARM, 3 = RIGHT_ARM, 4 = LEFT_LEG, 5 = RIGHT_LEG.
 */
public final class TarkovLimbStatus {
    public static final int LIMB_COUNT = 6;
    public static final int HEAD = 0;
    public static final int BODY = 1;
    public static final int LEFT_ARM = 2;
    public static final int RIGHT_ARM = 3;
    public static final int LEFT_LEG = 4;
    public static final int RIGHT_LEG = 5;

    public final int[] hp = new int[LIMB_COUNT];
    public final int[] maxHp = new int[LIMB_COUNT];

    public int lightBleedMask;
    public int heavyBleedMask;
    public int fractureMask;
    public int freshWoundMask;

    public int painkillerTicks;
    public int concussionTicks;
    public int bleedImmunityTicks;
    public int stimRegenTicks;
    public int bleedTickCounter;

    public TarkovLimbStatus() {
        reset();
    }

    public void reset() {
        for (int i = 0; i < LIMB_COUNT; i++) {
            int base = baseMaxHp(i);
            hp[i] = base;
            maxHp[i] = base;
        }
        lightBleedMask = 0;
        heavyBleedMask = 0;
        fractureMask = 0;
        freshWoundMask = 0;
        painkillerTicks = 0;
        concussionTicks = 0;
        bleedImmunityTicks = 0;
        stimRegenTicks = 0;
        bleedTickCounter = 0;
    }

    public static int baseMaxHp(int limb) {
        return limb == BODY ? 200 : 100;
    }

    public boolean hasLightBleed(int limb) {
        return limb >= 0 && limb < LIMB_COUNT && (lightBleedMask & (1 << limb)) != 0;
    }

    public boolean hasHeavyBleed(int limb) {
        return limb >= 0 && limb < LIMB_COUNT && (heavyBleedMask & (1 << limb)) != 0;
    }

    public boolean hasFracture(int limb) {
        return limb >= 0 && limb < LIMB_COUNT && (fractureMask & (1 << limb)) != 0;
    }

    public boolean hasFreshWound(int limb) {
        return limb >= 0 && limb < LIMB_COUNT && (freshWoundMask & (1 << limb)) != 0;
    }

    public void setLightBleed(int limb, boolean active) {
        if (limb < 0 || limb >= LIMB_COUNT) return;
        if (active) {
            lightBleedMask |= (1 << limb);
            freshWoundMask &= ~(1 << limb);
        } else {
            lightBleedMask &= ~(1 << limb);
        }
    }

    public void setHeavyBleed(int limb, boolean active) {
        if (limb < 0 || limb >= LIMB_COUNT) return;
        if (active) {
            heavyBleedMask |= (1 << limb);
            lightBleedMask &= ~(1 << limb);
            freshWoundMask &= ~(1 << limb);
        } else {
            heavyBleedMask &= ~(1 << limb);
        }
    }

    public void setFracture(int limb, boolean active) {
        if (limb < 0 || limb >= LIMB_COUNT) return;
        if (active) {
            fractureMask |= (1 << limb);
        } else {
            fractureMask &= ~(1 << limb);
        }
    }

    public void setFreshWound(int limb, boolean active) {
        if (limb < 0 || limb >= LIMB_COUNT) return;
        if (active) {
            freshWoundMask |= (1 << limb);
        } else {
            freshWoundMask &= ~(1 << limb);
        }
    }

    public boolean isBlacked(int limb) {
        return limb >= 0 && limb < LIMB_COUNT && hp[limb] <= 0;
    }

    public boolean hasAnyLegFractureOrBlacked() {
        return hasFracture(LEFT_LEG) || hasFracture(RIGHT_LEG) || isBlacked(LEFT_LEG) || isBlacked(RIGHT_LEG);
    }

    public boolean hasAnyArmFractureOrBlacked() {
        return hasFracture(LEFT_ARM) || hasFracture(RIGHT_ARM) || isBlacked(LEFT_ARM) || isBlacked(RIGHT_ARM);
    }

    public boolean isPainActive() {
        return painkillerTicks <= 0 && (fractureMask != 0 || lightBleedMask != 0 || heavyBleedMask != 0 || hasBlackedLimb());
    }

    public boolean hasBlackedLimb() {
        for (int i = 0; i < LIMB_COUNT; i++) {
            if (hp[i] <= 0) return true;
        }
        return false;
    }

    public int countLightBleeds() {
        return Integer.bitCount(lightBleedMask & 0x3F);
    }

    public int countHeavyBleeds() {
        return Integer.bitCount(heavyBleedMask & 0x3F);
    }

    public int countFractures() {
        return Integer.bitCount(fractureMask & 0x3F);
    }

    public int countFreshWounds() {
        return Integer.bitCount(freshWoundMask & 0x3F);
    }

    public void syncFromLimbState(LimbState state) {
        if (state == null || state.hp == null) return;
        for (int i = 0; i < LIMB_COUNT; i++) {
            int cap = Math.max(20, Math.min(baseMaxHp(i), maxHp[i]));
            maxHp[i] = cap;
            if (state.hp[i] > cap) {
                state.hp[i] = cap;
            }
            hp[i] = Math.max(0, state.hp[i]);
        }
    }

    public CompoundTag saveTag() {
        CompoundTag tag = new CompoundTag();
        tag.putIntArray("hp", hp.clone());
        tag.putIntArray("maxHp", maxHp.clone());
        tag.putInt("lightBleed", lightBleedMask);
        tag.putInt("heavyBleed", heavyBleedMask);
        tag.putInt("fracture", fractureMask);
        tag.putInt("freshWound", freshWoundMask);
        tag.putInt("painkiller", painkillerTicks);
        tag.putInt("concussion", concussionTicks);
        tag.putInt("bleedImmunity", bleedImmunityTicks);
        tag.putInt("stimRegen", stimRegenTicks);
        return tag;
    }

    public void loadTag(CompoundTag tag) {
        if (tag == null) return;
        int[] savedHp = tag.getIntArray("hp");
        int[] savedMax = tag.getIntArray("maxHp");
        for (int i = 0; i < LIMB_COUNT; i++) {
            int base = baseMaxHp(i);
            maxHp[i] = (savedMax.length == LIMB_COUNT && savedMax[i] > 0) ? Math.min(base, savedMax[i]) : base;
            hp[i] = (savedHp.length == LIMB_COUNT) ? Math.max(0, Math.min(maxHp[i], savedHp[i])) : maxHp[i];
        }
        lightBleedMask = tag.getInt("lightBleed") & 0x3F;
        heavyBleedMask = tag.getInt("heavyBleed") & 0x3F;
        fractureMask = tag.getInt("fracture") & 0x3F;
        freshWoundMask = tag.getInt("freshWound") & 0x3F;
        painkillerTicks = Math.max(0, tag.getInt("painkiller"));
        concussionTicks = Math.max(0, tag.getInt("concussion"));
        bleedImmunityTicks = Math.max(0, tag.getInt("bleedImmunity"));
        stimRegenTicks = Math.max(0, tag.getInt("stimRegen"));
    }

    public TarkovLimbStatus copy() {
        TarkovLimbStatus c = new TarkovLimbStatus();
        System.arraycopy(hp, 0, c.hp, 0, LIMB_COUNT);
        System.arraycopy(maxHp, 0, c.maxHp, 0, LIMB_COUNT);
        c.lightBleedMask = lightBleedMask;
        c.heavyBleedMask = heavyBleedMask;
        c.fractureMask = fractureMask;
        c.freshWoundMask = freshWoundMask;
        c.painkillerTicks = painkillerTicks;
        c.concussionTicks = concussionTicks;
        c.bleedImmunityTicks = bleedImmunityTicks;
        c.stimRegenTicks = stimRegenTicks;
        return c;
    }
}
