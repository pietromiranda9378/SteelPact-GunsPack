package dev.steelpact.tweaks.armor;

import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.event.common.EntityHurtByGunEvent;
import com.tacz.guns.resource.index.CommonGunIndex;
import dev.steelpact.tweaks.health.TarkovHealthHandler;
import dev.steelpact.tweaks.health.TarkovHealthNet;
import dev.steelpact.tweaks.health.TarkovLimbStatus;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotResult;

import java.util.Locale;
import java.util.Optional;
import java.util.Random;
import java.util.regex.Pattern;

/**
 * Handles ballistic protection rules:
 * 1. Ganesha clothes/vests provide 0 ballistic defense; protection comes from Curios Ballistic Plates (thorax only).
 * 2. Arms and legs are always exposed (never protected by plates).
 * 3. Helmets use ricochet (55% <9x18, 45% small, 35% medium), blunt + concussion on tank, and Altyn rules
 *    (tanks 3 pistol / 1 rifle hit, dies on 2nd rifle hit).
 */
public final class BallisticArmorHandler {
    private static final Random RNG = new Random();
    private static final Pattern AESTHETIC_HELMET = Pattern.compile(
        "\\b(tsh4|tsh-4|hat|beret|boina|cap|kepi|shako|tricorne|bicorne|fez|turban|chechia|ushanka|hair|wig|hood|liripipe|bandana|glasses|headset|goggle|goggles|tankhelmet)\\b|hat$|cap$|beret$|kepi$|shako$|hair$|wig$",
        Pattern.CASE_INSENSITIVE
    );

    private enum HelmetCaliberClass {
        SUB_9X18,
        SMALL,
        MEDIUM,
        HEAVY,
        ANTI_MAT
    }

    private BallisticArmorHandler() {}

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onEntityHurtByGunPre(EntityHurtByGunEvent.Pre event) {
        if (!event.getLogicalSide().isServer()) return;
        if (!(event.getHurtEntity() instanceof ServerPlayer player)) return;

        ResourceLocation gunId = event.getGunId();
        String gunType = "rifle";
        ResourceLocation ammoId = null;
        if (gunId != null) {
            Optional<CommonGunIndex> idx = TimelessAPI.getCommonGunIndex(gunId);
            if (idx.isPresent()) {
                gunType = idx.get().getType() == null ? "rifle" : idx.get().getType().toLowerCase(Locale.ROOT);
                ammoId = idx.get().getGunData().getAmmoId();
            }
        }

        int penTier = resolvePenetrationTier(ammoId, gunType);

        if (event.isHeadShot()) {
            handleHelmetHit(event, player, penTier, resolveHelmetClass(ammoId, gunType));
            return;
        }

        // Non-headshot: check if hit landed on Thorax (BODY) vs Arms/Legs
        if (isTorsoHit(player, event.getBullet())) {
            handleThoraxPlate(event, player, penTier);
        }
    }

    private static void handleHelmetHit(EntityHurtByGunEvent.Pre event, ServerPlayer player, int penTier, HelmetCaliberClass calClass) {
        ItemStack helmet = player.getItemBySlot(EquipmentSlot.HEAD);
        if (helmet.isEmpty() || isAestheticHelmet(helmet)) {
            return; // Unprotected head
        }

        ResourceLocation itemId = ForgeRegistries.ITEMS.getKey(helmet.getItem());
        boolean isAltyn = itemId != null && itemId.getPath().toLowerCase(Locale.ROOT).contains("altyn");

        float ricochetChance = switch (calClass) {
            case SUB_9X18 -> 0.55f;
            case SMALL -> 0.45f;
            case MEDIUM -> 0.35f;
            case HEAVY, ANTI_MAT -> 0.0f;
        };

        if (ricochetChance > 0.0f && RNG.nextFloat() < ricochetChance) {
            // Ricochet: 0 damage + concussion
            event.setCanceled(true);
            applyConcussion(player, 90);
            player.level().playSound(null, player.blockPosition(), SoundEvents.ANVIL_PLACE, SoundSource.PLAYERS, 0.7f, 1.85f);
            if (helmet.isDamageableItem()) {
                helmet.hurtAndBreak(15, player, p -> p.broadcastBreakEvent(EquipmentSlot.HEAD));
            }
            return;
        }

        // Check absorption capacity (when it did not ricochet)
        if (calClass == HelmetCaliberClass.ANTI_MAT || penTier >= 6) {
            // .300 WM / .338 / .50 BMG penetrates all helmets directly
            return;
        }

        CompoundTag tag = helmet.getOrCreateTag();
        boolean absorbed = false;
        float blunt = 1.5f;

        if (calClass == HelmetCaliberClass.SUB_9X18) {
            int max = isAltyn ? 6 : 2;
            int hits = tag.getInt("steelpact_sub_hits");
            if (hits < max) {
                tag.putInt("steelpact_sub_hits", hits + 1);
                absorbed = true;
                blunt = 1.0f;
            }
        } else if (calClass == HelmetCaliberClass.SMALL) {
            int max = isAltyn ? 3 : 1;
            int hits = tag.getInt("steelpact_small_hits");
            if (hits < max) {
                tag.putInt("steelpact_small_hits", hits + 1);
                absorbed = true;
                blunt = 1.5f;
            }
        } else {
            // MEDIUM (5.56/5.45/7.62x39) or HEAVY standard rifle (7.62x51/54R):
            // Standard helmet tanks 0; Altyn tanks 1 (dies on 2nd rifle hit)
            if (isAltyn) {
                int hits = tag.getInt("steelpact_rifle_hits");
                if (hits < 1) {
                    tag.putInt("steelpact_rifle_hits", hits + 1);
                    absorbed = true;
                    blunt = 3.5f;
                }
            }
        }

        if (absorbed) {
            event.setBaseAmount(blunt);
            event.setHeadshotMultiplier(1.0f);
            applyConcussion(player, 110);
            player.level().playSound(null, player.blockPosition(), SoundEvents.SHIELD_BLOCK, SoundSource.PLAYERS, 0.9f, 0.8f);
            if (helmet.isDamageableItem()) {
                helmet.hurtAndBreak(calClass == HelmetCaliberClass.SMALL || calClass == HelmetCaliberClass.SUB_9X18 ? 120 : 450,
                    player, p -> p.broadcastBreakEvent(EquipmentSlot.HEAD));
            }
        }
    }

    private static void handleThoraxPlate(EntityHurtByGunEvent.Pre event, ServerPlayer player, int penTier) {
        Optional<SlotResult> found = CuriosApi.getCuriosInventory(player)
            .resolve()
            .flatMap(handler -> handler.findFirstCurio(s -> s.getItem() instanceof BallisticPlateItem));
        if (found.isEmpty()) return;

        ItemStack plateStack = found.get().stack();
        if (plateStack.isEmpty() || !(plateStack.getItem() instanceof BallisticPlateItem plateItem)) return;
        if (plateStack.getMaxDamage() > 0 && plateStack.getDamageValue() >= plateStack.getMaxDamage()) return;

        BallisticPlateTier tier = plateItem.getTier();
        float rawDmg = Math.max(0.5f, event.getBaseAmount());

        if (penTier <= tier.maxCaliberTier) {
            // Plate stops the round -> durability wear + blunt trauma only
            int wear = Math.max(1, Math.round(rawDmg));
            plateStack.hurtAndBreak(wear, player, p -> {});
            event.setBaseAmount((float) (rawDmg * tier.getBluntFraction()));
            player.level().playSound(null, player.blockPosition(), SoundEvents.ARMOR_EQUIP_IRON, SoundSource.PLAYERS, 0.85f, 0.7f);
        } else {
            // Bullet penetrates the plate -> heavy wear + slight energy loss on rigid plates
            int wear = Math.max(2, Math.round(rawDmg * 0.75f));
            plateStack.hurtAndBreak(wear, player, p -> {});
            float energyLoss = (tier == BallisticPlateTier.NIJ_3 || tier == BallisticPlateTier.NIJ_4) ? 0.90f : 0.95f;
            event.setBaseAmount(rawDmg * energyLoss);
        }
    }

    private static boolean isTorsoHit(ServerPlayer player, Entity bullet) {
        if (bullet == null) return true;
        double relY = bullet.getY() - player.getY();
        double eyeH = Math.max(0.5, player.getEyeHeight());
        // Legs are below ~44% of eye height -> unprotected
        if (relY < eyeH * 0.44) {
            return false;
        }
        // Outer lateral offset from player center -> arms -> unprotected
        double dx = bullet.getX() - player.getX();
        double dz = bullet.getZ() - player.getZ();
        double horizDist = Math.hypot(dx, dz);
        return horizDist <= 0.24;
    }

    private static void applyConcussion(ServerPlayer player, int ticks) {
        if (!TarkovHealthHandler.isEnabled()) return;
        TarkovLimbStatus status = TarkovHealthHandler.getOrCreate(player);
        status.concussionTicks = Math.max(status.concussionTicks, ticks);
        TarkovHealthNet.sendToPlayer(player, status);
    }

    private static boolean isAestheticHelmet(ItemStack helmet) {
        ResourceLocation id = ForgeRegistries.ITEMS.getKey(helmet.getItem());
        if (id == null) return true;
        String path = id.getPath().toLowerCase(Locale.ROOT);
        if (path.contains("tsh4") || path.contains("tsh-4")) return true;
        return AESTHETIC_HELMET.matcher(path).find();
    }

    private static HelmetCaliberClass resolveHelmetClass(ResourceLocation ammoId, String type) {
        String p = ammoId == null ? "" : ammoId.getPath().toLowerCase(Locale.ROOT);
        if (p.contains("22lr") || p.contains("25acp") || p.contains("32acp")) return HelmetCaliberClass.SUB_9X18;
        if (p.contains("9x18") || p.contains("9mm") || p.contains("9x19") || p.contains("45acp")
            || p.contains("40sw") || p.contains("357") || p.contains("44mag") || p.contains("50ae")
            || p.contains("57x28") || p.contains("46x30") || p.contains("9x21") || p.contains("762x25")
            || p.contains("12g") || p.contains("20g") || p.contains("10g")) {
            return HelmetCaliberClass.SMALL;
        }
        if (p.contains("556") || p.contains("223") || p.contains("545") || p.contains("762x39")
            || p.contains("300blk") || p.contains("9x39") || p.contains("58x42") || p.contains("792x33")) {
            return HelmetCaliberClass.MEDIUM;
        }
        if (p.contains("338") || p.contains("408") || p.contains("50bmg") || p.contains("127x99")
            || p.contains("127x108") || p.contains("145x114") || p.contains("20x") || p.contains("20mm")
            || p.contains("rpg") || p.contains("40mm")) {
            return HelmetCaliberClass.ANTI_MAT;
        }
        if (p.contains("762x51") || p.contains("308") || p.contains("762x54") || p.contains("3006")
            || p.contains("65") || p.contains("68x51") || p.contains("300wm") || p.contains("792x57")) {
            return HelmetCaliberClass.HEAVY;
        }
        return switch (type) {
            case "pistol", "smg", "shotgun" -> HelmetCaliberClass.SMALL;
            case "sniper" -> HelmetCaliberClass.HEAVY;
            case "rpg" -> HelmetCaliberClass.ANTI_MAT;
            default -> HelmetCaliberClass.MEDIUM;
        };
    }

    private static int resolvePenetrationTier(ResourceLocation ammoId, String type) {
        String p = ammoId == null ? "" : ammoId.getPath().toLowerCase(Locale.ROOT);
        if (p.contains("22lr") || p.contains("25acp") || p.contains("32acp")) return 0;
        if (p.contains("9x18") || p.contains("45acp") || p.contains("40sw") || p.contains("12g") || p.contains("20g")) return 1;
        if (p.contains("9mm") || p.contains("9x19") || p.contains("762x25") || p.contains("357")) return 2;
        if (p.contains("57x28") || p.contains("46x30") || p.contains("44mag") || p.contains("50ae") || p.contains("9x21") || p.contains("23x75")) return 3;
        if (p.contains("556") || p.contains("223") || p.contains("545") || p.contains("762x39")
            || p.contains("300blk") || p.contains("9x39") || p.contains("58x42")) return 4;
        if (p.contains("762x51") || p.contains("308") || p.contains("762x54") || p.contains("792x57")) return 5;
        if (p.contains("3006") || p.contains("68x51") || p.contains("65") || p.contains("300wm") || p.contains("40mm")) return 6;
        if (p.contains("338") || p.contains("408") || p.contains("50bmg") || p.contains("127x99")
            || p.contains("127x108") || p.contains("145x114") || p.contains("20x") || p.contains("20mm")) return 7;
        if (p.contains("rpg")) return 8;
        return switch (type) {
            case "pistol", "shotgun" -> 1;
            case "smg" -> 2;
            case "sniper" -> 6;
            case "rpg" -> 8;
            default -> 4;
        };
    }
}
