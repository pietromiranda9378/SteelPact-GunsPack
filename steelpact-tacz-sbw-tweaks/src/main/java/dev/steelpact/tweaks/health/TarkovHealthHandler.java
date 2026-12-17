package dev.steelpact.tweaks.health;

import com.tacz.guns.api.event.common.EntityHurtByGunEvent;
import dev.steelpact.tweaks.TweaksCommonConfig;
import me.xjqsh.lrtactical.item.index.ConsumableIndex;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import vn.taczdof.limb.LimbState;

import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class TarkovHealthHandler {
    private static final String NBT_KEY = "steelpact_tarkov_health";
    private static final ResourceLocation M870_LESS_LETHAL_ID = new ResourceLocation("kpp", "870ll");
    private static final Map<UUID, TarkovLimbStatus> STATUSES = new ConcurrentHashMap<>();
    private static final Map<UUID, Integer> PREFERRED_LIMB = new ConcurrentHashMap<>();
    private static final Map<UUID, Integer> FRESH_WOUND_TIMER = new ConcurrentHashMap<>();
    private static final Map<UUID, double[]> SPRINT_LAST_POS = new ConcurrentHashMap<>();
    private static final Map<UUID, Double> SPRINT_STEP_DIST = new ConcurrentHashMap<>();
    private static final Map<UUID, Integer> LAST_CAR_HEAL_COST = new ConcurrentHashMap<>();
    private static final Random RNG = new Random();

    private TarkovHealthHandler() {}

    public static boolean isEnabled() {
        try {
            return TweaksCommonConfig.OVERHAUL_HEALTH_SYSTEM.get();
        } catch (Exception ignored) {
            return true;
        }
    }

    public static boolean hasPainkiller(ServerPlayer player) {
        if (player == null || !isEnabled()) return false;
        return getOrCreate(player).painkillerTicks > 0;
    }

    public static int consumeLastCarHealCost(UUID playerId) {
        Integer cost = LAST_CAR_HEAL_COST.remove(playerId);
        return cost != null ? Math.max(0, cost) : 0;
    }

    public static TarkovLimbStatus getOrCreate(ServerPlayer player) {
        return STATUSES.computeIfAbsent(player.getUUID(), id -> {
            TarkovLimbStatus s = new TarkovLimbStatus();
            CompoundTag persist = player.getPersistentData();
            if (persist.contains(NBT_KEY)) {
                s.loadTag(persist.getCompound(NBT_KEY));
            }
            return s;
        });
    }

    public static void setPreferredLimb(ServerPlayer player, int limb) {
        if (limb >= 0 && limb < TarkovLimbStatus.LIMB_COUNT) {
            PREFERRED_LIMB.put(player.getUUID(), limb);
        } else {
            PREFERRED_LIMB.remove(player.getUUID());
        }
    }

    public static void onPlayerDeathOrRespawn(ServerPlayer player) {
        TarkovLimbStatus s = new TarkovLimbStatus();
        STATUSES.put(player.getUUID(), s);
        PREFERRED_LIMB.remove(player.getUUID());
        FRESH_WOUND_TIMER.remove(player.getUUID());
        SPRINT_LAST_POS.remove(player.getUUID());
        SPRINT_STEP_DIST.remove(player.getUUID());
        LAST_CAR_HEAL_COST.remove(player.getUUID());
        player.getPersistentData().put(NBT_KEY, s.saveTag());
        TarkovHealthNet.sendToPlayer(player, s);
    }

    public static void onPlayerLogout(ServerPlayer player) {
        TarkovLimbStatus s = STATUSES.remove(player.getUUID());
        PREFERRED_LIMB.remove(player.getUUID());
        FRESH_WOUND_TIMER.remove(player.getUUID());
        SPRINT_LAST_POS.remove(player.getUUID());
        SPRINT_STEP_DIST.remove(player.getUUID());
        LAST_CAR_HEAL_COST.remove(player.getUUID());
        if (s != null) {
            player.getPersistentData().put(NBT_KEY, s.saveTag());
        }
    }

    public static void onPlayerClone(ServerPlayer oldPlayer, ServerPlayer newPlayer, boolean wasDeath) {
        if (wasDeath) {
            onPlayerDeathOrRespawn(newPlayer);
            return;
        }
        TarkovLimbStatus oldStatus = getOrCreate(oldPlayer);
        TarkovLimbStatus copy = oldStatus.copy();
        STATUSES.put(newPlayer.getUUID(), copy);
        newPlayer.getPersistentData().put(NBT_KEY, copy.saveTag());
        TarkovHealthNet.sendToPlayer(newPlayer, copy);
    }

    public static void onLimbDamage(ServerPlayer player, LimbState state, DamageSource source, float amount, int region) {
        if (!isEnabled() || player == null || state == null || amount <= 0.1f) return;
        TarkovLimbStatus status = getOrCreate(player);
        status.syncFromLimbState(state);

        if (source.is(DamageTypes.FALL)) {
            if (amount >= 3.0f) {
                int leg = RNG.nextBoolean() ? TarkovLimbStatus.LEFT_LEG : TarkovLimbStatus.RIGHT_LEG;
                float chance = Math.min(0.95f, 0.30f + (amount - 3.0f) * 0.12f);
                if (RNG.nextFloat() < chance) {
                    status.setFracture(leg, true);
                }
                if (amount >= 7.0f && RNG.nextFloat() < 0.50f) {
                    int otherLeg = (leg == TarkovLimbStatus.LEFT_LEG) ? TarkovLimbStatus.RIGHT_LEG : TarkovLimbStatus.LEFT_LEG;
                    status.setFracture(otherLeg, true);
                }
            }
            saveAndSync(player, status);
            return;
        }

        // Ignore self-bleed / generic starvation / drowning for bleeds
        if (source.is(DamageTypes.STARVE) || source.is(DamageTypes.DROWN) || source.is(DamageTypes.FELL_OUT_OF_WORLD)) {
            saveAndSync(player, status);
            return;
        }

        int targetLimb = (region >= 0 && region < TarkovLimbStatus.LIMB_COUNT) ? region : TarkovLimbStatus.BODY;
        boolean explosive = source.is(DamageTypeTags.IS_EXPLOSION);

        if (status.bleedImmunityTicks <= 0) {
            // Light bleed chance
            if (!status.hasHeavyBleed(targetLimb)) {
                float lightChance = Math.min(0.45f, 0.10f + amount * 0.025f);
                if (RNG.nextFloat() < lightChance) {
                    status.setLightBleed(targetLimb, true);
                }
            }

            // Heavy bleed chance on significant hits
            if (amount >= 5.0f) {
                float heavyChance = Math.min(0.35f, 0.08f + (amount - 5.0f) * 0.025f);
                if (RNG.nextFloat() < heavyChance) {
                    status.setHeavyBleed(targetLimb, true);
                }
            }
        }

        // Fracture chance on arms/legs
        if (targetLimb >= TarkovLimbStatus.LEFT_ARM && amount >= 4.0f) {
            float fracChance = Math.min(0.40f, 0.12f + (amount - 4.0f) * 0.025f);
            if (RNG.nextFloat() < fracChance) {
                status.setFracture(targetLimb, true);
            }
        }

        // Concussion on Head hit or explosion
        if (targetLimb == TarkovLimbStatus.HEAD || (explosive && amount >= 4.0f)) {
            status.concussionTicks = Math.max(status.concussionTicks, 120);
        }

        saveAndSync(player, status);
    }

    public static void applyConcussion(ServerPlayer player, int ticks) {
        if (player == null || !player.isAlive() || ticks <= 0) return;
        if (isEnabled()) {
            TarkovLimbStatus status = getOrCreate(player);
            if (ticks > status.concussionTicks) {
                status.concussionTicks = ticks;
                saveAndSync(player, status);
            }
        }
        player.addEffect(new MobEffectInstance(MobEffects.CONFUSION, Math.max(45, ticks), 0, false, false, false));
    }

    public static void onEntityHurtByGun(EntityHurtByGunEvent.Post event) {
        if (event.getLogicalSide().isClient()) return;
        ResourceLocation gunId = event.getGunId();
        if (!M870_LESS_LETHAL_ID.equals(gunId)) return;
        Entity hurt = event.getHurtEntity();
        if (hurt instanceof ServerPlayer targetPlayer) {
            applyConcussion(targetPlayer, 120);
        } else if (hurt instanceof LivingEntity living && living.isAlive()) {
            living.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 120, 0, false, false, false));
        }
    }

    public static void onServerTick(ServerPlayer player, LimbState state) {
        if (!isEnabled() || player == null || state == null || !player.isAlive()) return;
        TarkovLimbStatus status = getOrCreate(player);
        status.syncFromLimbState(state);

        boolean changed = false;

        if (status.painkillerTicks > 0) {
            status.painkillerTicks--;
            state.stumble = 0;
            state.collapseTicks = 0;
            state.stumbleMoving = false;
            player.setForcedPose(null);
            if (player.hasEffect(MobEffects.MOVEMENT_SLOWDOWN)) {
                player.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
            }
            if (status.hasAnyLegFractureOrBlacked() && player.isSprinting() && player.onGround()) {
                double[] last = SPRINT_LAST_POS.get(player.getUUID());
                double cx = player.getX();
                double cz = player.getZ();
                if (last != null) {
                    double step = Math.hypot(cx - last[0], cz - last[1]);
                    if (step > 0.001 && step < 5.0) {
                        double total = SPRINT_STEP_DIST.getOrDefault(player.getUUID(), 0.0) + step;
                        while (total >= 2.0) {
                            total -= 2.0;
                            applySprintLegDamage(player, state, status);
                            changed = true;
                        }
                        SPRINT_STEP_DIST.put(player.getUUID(), total);
                    }
                }
                SPRINT_LAST_POS.put(player.getUUID(), new double[]{cx, cz});
            } else {
                SPRINT_LAST_POS.remove(player.getUUID());
            }
            if (status.painkillerTicks == 0) changed = true;
        } else {
            SPRINT_LAST_POS.remove(player.getUUID());
            SPRINT_STEP_DIST.remove(player.getUUID());
        }

        if (status.concussionTicks > 0) {
            status.concussionTicks--;
            if (status.concussionTicks > 20 && player.tickCount % 20 == 0) {
                player.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 45, 0, false, false, false));
            }
            if (status.concussionTicks == 0) changed = true;
        }

        if (status.bleedImmunityTicks > 0) {
            status.bleedImmunityTicks--;
            if (status.bleedImmunityTicks == 0) changed = true;
        }

        if (status.stimRegenTicks > 0) {
            status.stimRegenTicks--;
            if (status.stimRegenTicks % 40 == 0) {
                int healed = healLimbs(state, status, -1, 1);
                if (healed > 0) changed = true;
            }
            if (status.stimRegenTicks == 0) changed = true;
        }

        if (status.freshWoundMask != 0) {
            int rem = FRESH_WOUND_TIMER.getOrDefault(player.getUUID(), 0) - 1;
            if (rem <= 0) {
                status.freshWoundMask = 0;
                FRESH_WOUND_TIMER.remove(player.getUUID());
                changed = true;
            } else {
                FRESH_WOUND_TIMER.put(player.getUUID(), rem);
            }
        }

        // Bleed damage ticks
        status.bleedTickCounter++;
        if (status.lightBleedMask != 0 && status.bleedTickCounter % 60 == 0) {
            applyBleedTick(player, state, status, false);
            changed = true;
        }
        if (status.heavyBleedMask != 0 && status.bleedTickCounter % 40 == 0) {
            applyBleedTick(player, state, status, true);
            changed = true;
        }

        // Pain / Fracture movement & aim penalties when NOT on painkillers
        if (player.tickCount % 15 == 0) {
            if (status.painkillerTicks <= 0) {
                if (status.hasAnyLegFractureOrBlacked()) {
                    int amp = (status.hasFracture(TarkovLimbStatus.LEFT_LEG) && status.hasFracture(TarkovLimbStatus.RIGHT_LEG)) ? 1 : 0;
                    player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 25, amp, false, false, false));
                }
                if (status.hasAnyArmFractureOrBlacked()) {
                    player.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 25, 0, false, false, false));
                }
            }
        }

        if (changed || player.tickCount % 10 == 0) {
            saveAndSync(player, status);
        }
    }

    private static void applyBleedTick(ServerPlayer player, LimbState state, TarkovLimbStatus status, boolean heavy) {
        int dmg = heavy ? 2 : 1;
        for (int i = 0; i < TarkovLimbStatus.LIMB_COUNT; i++) {
            boolean active = heavy ? status.hasHeavyBleed(i) : status.hasLightBleed(i);
            if (!active) continue;

            if (state.hp[i] > 0) {
                state.hp[i] = Math.max(0, state.hp[i] - dmg);
            } else if (i != TarkovLimbStatus.BODY && i != TarkovLimbStatus.HEAD) {
                // Bleed on blacked limb drains Thorax
                state.hp[TarkovLimbStatus.BODY] = Math.max(0, state.hp[TarkovLimbStatus.BODY] - dmg);
            }
        }
        status.syncFromLimbState(state);

        // Small vanilla health drain so bleeding can kill when critical
        if (state.hp[TarkovLimbStatus.BODY] <= 0 || state.hp[TarkovLimbStatus.HEAD] <= 0) {
            player.hurt(player.damageSources().generic(), 1000.0f);
        } else if (player.getHealth() > 1.0f) {
            player.setHealth(Math.max(1.0f, player.getHealth() - (heavy ? 0.5f : 0.25f)));
        }
    }

    public static boolean handleLrMedical(ServerPlayer player, ConsumableIndex index, LimbState state) {
        if (!isEnabled() || player == null || index == null || state == null) return false;
        String id = index.getId().toString();
        TarkovLimbStatus status = getOrCreate(player);
        status.syncFromLimbState(state);

        int preferred = PREFERRED_LIMB.getOrDefault(player.getUUID(), -1);
        boolean handled = true;

        switch (id) {
            case "lrtactical:ai2" -> {
                boolean stopped = stopOneBleed(status, preferred, false, player);
                var useStack = player.getUseItem();
                if (useStack.isEmpty()) useStack = player.getMainHandItem();
                int remDur = useStack.getMaxDamage() > 0
                    ? Math.max(1, useStack.getMaxDamage() - useStack.getDamageValue())
                    : 60;
                int healed = healLimbs(state, status, preferred, Math.min(60, remDur));
                LAST_CAR_HEAL_COST.put(player.getUUID(), healed > 0 ? healed : (stopped ? 1 : 0));
            }
            case "lrtactical:carfak" -> {
                boolean stopped = stopOneBleed(status, preferred, true, player);
                for (int i = 0; i < TarkovLimbStatus.LIMB_COUNT; i++) {
                    if (status.hasLightBleed(i)) {
                        status.setLightBleed(i, false);
                        markFreshWound(player, status, i);
                        stopped = true;
                    }
                }
                var useStack = player.getUseItem();
                if (useStack.isEmpty()) useStack = player.getMainHandItem();
                int remDur = useStack.getMaxDamage() > 0
                    ? Math.max(1, useStack.getMaxDamage() - useStack.getDamageValue())
                    : 100;
                int healed = healLimbs(state, status, preferred, Math.min(100, remDur));
                LAST_CAR_HEAL_COST.put(player.getUUID(), healed > 0 ? healed : (stopped ? 1 : 0));
            }
            case "lrtactical:blood_pack" -> {
                // Transfusion: heal limbs + recover 50% of lost maxHp from surgery
                for (int i = 0; i < TarkovLimbStatus.LIMB_COUNT; i++) {
                    int base = TarkovLimbStatus.baseMaxHp(i);
                    if (status.maxHp[i] < base) {
                        int missingCap = base - status.maxHp[i];
                        status.maxHp[i] = Math.min(base, status.maxHp[i] + Math.max(1, missingCap / 2));
                    }
                }
                healLimbs(state, status, preferred, 50);
            }
            case "lrtactical:cms" -> {
                performSurgeryAndSplint(state, status, preferred, 25, 0.30f, 20);
            }
            case "lrtactical:surv12" -> {
                performSurgeryAndSplint(state, status, preferred, 40, 0.15f, 30);
            }
            case "lrtactical:goldenstar", "stimshot:golden_star" -> {
                status.painkillerTicks = Math.max(status.painkillerTicks, 12000); // 10 min
            }
            case "lrtactical:ibuprofen" -> {
                status.painkillerTicks = Math.max(status.painkillerTicks, 6000); // 5 min
            }
            case "lrtactical:vaseline" -> {
                status.painkillerTicks = Math.max(status.painkillerTicks, 3600); // 3 min
            }
            case "stimshot:adrenaline_stim" -> {
                status.lightBleedMask = 0;
                status.heavyBleedMask = 0;
                status.bleedImmunityTicks = Math.max(status.bleedImmunityTicks, 1200); // 1 min
                status.painkillerTicks = Math.max(status.painkillerTicks, 2400); // 2 min
                status.stimRegenTicks = Math.max(status.stimRegenTicks, 2400); // 2 min
                player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 2400, 0, false, false, true));
            }
            case "stimshot:cigars" -> {
                TarkovHealthNet.sendSuppressionImmunity(player, 60); // 3s
            }
            default -> handled = false;
        }

        if (handled) {
            PREFERRED_LIMB.remove(player.getUUID());
            status.syncFromLimbState(state);
            saveAndSync(player, status);
        }
        return handled;
    }

    private static void markFreshWound(ServerPlayer player, TarkovLimbStatus status, int limb) {
        status.setFreshWound(limb, true);
        FRESH_WOUND_TIMER.put(player.getUUID(), 200);
    }

    private static void applySprintLegDamage(ServerPlayer player, LimbState state, TarkovLimbStatus status) {
        int[] legs = {TarkovLimbStatus.LEFT_LEG, TarkovLimbStatus.RIGHT_LEG};
        for (int leg : legs) {
            boolean injured = state.hp[leg] <= 0 || status.hasFracture(leg);
            if (!injured) continue;
            if (state.hp[leg] > 0) {
                state.hp[leg] = Math.max(0, state.hp[leg] - 1);
            } else {
                state.hp[TarkovLimbStatus.BODY] = Math.max(0, state.hp[TarkovLimbStatus.BODY] - 1);
            }
            break;
        }
        status.syncFromLimbState(state);
        if (state.hp[TarkovLimbStatus.BODY] <= 0 || state.hp[TarkovLimbStatus.HEAD] <= 0) {
            player.hurt(player.damageSources().generic(), 1000.0f);
        } else if (player.getHealth() > 1.0f) {
            player.setHealth(Math.max(1.0f, player.getHealth() - 0.5f));
        }
    }

    private static boolean stopOneBleed(TarkovLimbStatus status, int preferred, boolean allowHeavy, ServerPlayer player) {
        if (preferred >= 0 && preferred < TarkovLimbStatus.LIMB_COUNT) {
            if (allowHeavy && status.hasHeavyBleed(preferred)) {
                status.setHeavyBleed(preferred, false);
                markFreshWound(player, status, preferred);
                return true;
            }
            if (status.hasLightBleed(preferred)) {
                status.setLightBleed(preferred, false);
                markFreshWound(player, status, preferred);
                return true;
            }
        }
        if (allowHeavy) {
            for (int i = 0; i < TarkovLimbStatus.LIMB_COUNT; i++) {
                if (status.hasHeavyBleed(i)) {
                    status.setHeavyBleed(i, false);
                    markFreshWound(player, status, i);
                    return true;
                }
            }
        }
        for (int i = 0; i < TarkovLimbStatus.LIMB_COUNT; i++) {
            if (status.hasLightBleed(i)) {
                status.setLightBleed(i, false);
                markFreshWound(player, status, i);
                return true;
            }
        }
        return false;
    }

    private static int healLimbs(LimbState state, TarkovLimbStatus status, int preferred, int budget) {
        int remaining = budget;
        if (preferred >= 0 && preferred < TarkovLimbStatus.LIMB_COUNT && state.hp[preferred] > 0) {
            int need = Math.max(0, status.maxHp[preferred] - state.hp[preferred]);
            int give = Math.min(remaining, need);
            state.hp[preferred] += give;
            remaining -= give;
        }
        // Heal most damaged non-blacked limbs first (prioritizing Head and Thorax if critical)
        while (remaining > 0) {
            int best = -1;
            float lowestRatio = 1.0f;
            for (int i = 0; i < TarkovLimbStatus.LIMB_COUNT; i++) {
                if (state.hp[i] <= 0) continue; // Cannot heal blacked-out limbs without surgery
                int cap = status.maxHp[i];
                if (state.hp[i] >= cap) continue;
                float ratio = (float) state.hp[i] / (float) cap;
                if (ratio < lowestRatio) {
                    lowestRatio = ratio;
                    best = i;
                }
            }
            if (best == -1) break;
            int need = status.maxHp[best] - state.hp[best];
            int give = Math.min(remaining, need);
            state.hp[best] += give;
            remaining -= give;
        }
        return budget - remaining;
    }

    private static void performSurgeryAndSplint(LimbState state, TarkovLimbStatus status, int preferred,
                                                int restoredHp, float maxHpPenaltyPct, int fallbackHeal) {
        // 1. Try surgery on preferred blacked limb, or any blacked peripheral limb (arms/legs)
        int targetBlacked = -1;
        if (preferred >= TarkovLimbStatus.LEFT_ARM && preferred < TarkovLimbStatus.LIMB_COUNT && state.hp[preferred] <= 0) {
            targetBlacked = preferred;
        } else {
            for (int i = TarkovLimbStatus.LEFT_ARM; i < TarkovLimbStatus.LIMB_COUNT; i++) {
                if (state.hp[i] <= 0) {
                    targetBlacked = i;
                    break;
                }
            }
        }

        if (targetBlacked != -1) {
            int base = TarkovLimbStatus.baseMaxHp(targetBlacked);
            int reduction = Math.round(base * maxHpPenaltyPct);
            status.maxHp[targetBlacked] = Math.max(30, status.maxHp[targetBlacked] - reduction);
            state.hp[targetBlacked] = Math.min(status.maxHp[targetBlacked], restoredHp);
            status.setFracture(targetBlacked, false);
            return;
        }

        // 2. Otherwise cure fracture (preferred first, then any fractured limb)
        int targetFracture = -1;
        if (preferred >= 0 && preferred < TarkovLimbStatus.LIMB_COUNT && status.hasFracture(preferred)) {
            targetFracture = preferred;
        } else {
            for (int i = 0; i < TarkovLimbStatus.LIMB_COUNT; i++) {
                if (status.hasFracture(i)) {
                    targetFracture = i;
                    break;
                }
            }
        }
        if (targetFracture != -1) {
            status.setFracture(targetFracture, false);
            if (state.hp[targetFracture] > 0) {
                state.hp[targetFracture] = Math.min(status.maxHp[targetFracture], state.hp[targetFracture] + fallbackHeal);
            }
            return;
        }

        // 3. Fallback: minor heal if nothing was blacked or fractured
        healLimbs(state, status, preferred, fallbackHeal);
    }

    private static void saveAndSync(ServerPlayer player, TarkovLimbStatus status) {
        player.getPersistentData().put(NBT_KEY, status.saveTag());
        TarkovHealthNet.sendToPlayer(player, status);
    }
}
