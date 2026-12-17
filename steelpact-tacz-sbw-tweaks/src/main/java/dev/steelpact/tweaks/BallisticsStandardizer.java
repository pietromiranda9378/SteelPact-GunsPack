package dev.steelpact.tweaks;

import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.resource.index.CommonGunIndex;
import com.tacz.guns.resource.pojo.data.gun.BulletData;
import com.tacz.guns.resource.pojo.data.gun.ExtraDamage;
import com.tacz.guns.resource.pojo.data.gun.GunData;
import com.tacz.guns.resource.pojo.data.gun.InaccuracyType;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Normalizes TaCZ bullet velocity (to real-world m/s accounting for GlobalBulletSpeedModifier=2.0),
 * realistic gravity (0.0245 blocks/tick^2), and excessive ADS/hipfire inaccuracy,
 * while leaving RPG launchers untouched.
 */
public final class BallisticsStandardizer {
    private static final Logger LOGGER = LoggerFactory.getLogger(BallisticsStandardizer.class);
    private static final Set<GunData> PATCHED = Collections.newSetFromMap(new IdentityHashMap<>());
    private static final float REAL_GRAVITY = 0.0245f;
    private static final Field SPEED_FIELD;
    private static final Field GRAVITY_FIELD;
    private static final Field DAMAGE_FIELD;
    private static final Field ARMOR_IGNORE_FIELD;

    static {
        try {
            SPEED_FIELD = BulletData.class.getDeclaredField("speed");
            SPEED_FIELD.setAccessible(true);
            GRAVITY_FIELD = BulletData.class.getDeclaredField("gravity");
            GRAVITY_FIELD.setAccessible(true);
            DAMAGE_FIELD = BulletData.class.getDeclaredField("damageAmount");
            DAMAGE_FIELD.setAccessible(true);
            ARMOR_IGNORE_FIELD = ExtraDamage.class.getDeclaredField("armorIgnore");
            ARMOR_IGNORE_FIELD.setAccessible(true);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Failed to access BulletData/ExtraDamage fields", e);
        }
    }

    private BallisticsStandardizer() {}

    public static void ensureApplied() {
        Set<Map.Entry<ResourceLocation, CommonGunIndex>> all = TimelessAPI.getAllCommonGunIndex();
        if (all.isEmpty()) return;

        boolean needsPass = false;
        for (Map.Entry<ResourceLocation, CommonGunIndex> entry : all) {
            GunData data = entry.getValue().getGunData();
            if (data != null && !PATCHED.contains(data)) {
                needsPass = true;
                break;
            }
        }
        if (!needsPass) return;

        int updated = 0;
        for (Map.Entry<ResourceLocation, CommonGunIndex> entry : all) {
            CommonGunIndex index = entry.getValue();
            GunData data = index.getGunData();
            if (data == null || PATCHED.contains(data)) continue;
            PATCHED.add(data);

            String type = index.getType() == null ? "rifle" : index.getType().toLowerCase(Locale.ROOT);
            if ("rpg".equals(type)) {
                continue; // Never touch RPG launchers
            }

            BulletData bullet = data.getBulletData();
            if (bullet != null) {
                try {
                    float targetSpeed = resolveRealJsonSpeed(data.getAmmoId(), type);
                    SPEED_FIELD.setFloat(bullet, targetSpeed);
                    GRAVITY_FIELD.setFloat(bullet, "shotgun".equals(type) ? 0.030f : REAL_GRAVITY);
                    normalizeDamageAndArmorIgnore(entry.getKey(), data.getAmmoId(), type, bullet);
                } catch (IllegalAccessException ignored) {
                }
            }

            Map<InaccuracyType, Float> inacc = data.getInaccuracy();
            if (inacc != null) {
                ensureInaccuracyKeys(inacc, type);
                boolean isBuckshot = "shotgun".equals(type) && bullet != null && bullet.getBulletAmount() > 1;
                if (isBuckshot) {
                    clampMinMax(inacc, InaccuracyType.AIM, 1.85f, 3.20f);
                    clampMinMax(inacc, InaccuracyType.STAND, 2.60f, 4.20f);
                    clampMinMax(inacc, InaccuracyType.MOVE, 3.00f, 4.60f);
                    clampMinMax(inacc, InaccuracyType.SNEAK, 2.20f, 3.60f);
                    clampMinMax(inacc, InaccuracyType.LIE, 1.90f, 3.20f);
                } else {
                    float maxAim = switch (type) {
                        case "sniper" -> 0.004f;
                        case "rifle" -> 0.012f;
                        case "mg" -> 0.020f;
                        case "smg" -> 0.030f;
                        case "pistol" -> 0.045f;
                        case "shotgun" -> 0.080f;
                        default -> 0.015f;
                    };
                    clampMax(inacc, InaccuracyType.AIM, maxAim);
                    clampMax(inacc, InaccuracyType.STAND, "shotgun".equals(type) ? 1.4f : 0.75f);
                    clampMax(inacc, InaccuracyType.MOVE, "shotgun".equals(type) ? 1.6f : 0.90f);
                    clampMax(inacc, InaccuracyType.SNEAK, "shotgun".equals(type) ? 1.1f : 0.45f);
                    clampMax(inacc, InaccuracyType.LIE, "shotgun".equals(type) ? 0.8f : 0.15f);
                    if ("mg".equals(type) || "rifle".equals(type) || "sniper".equals(type)) {
                        Float lie = inacc.get(InaccuracyType.LIE);
                        if (lie != null) {
                            inacc.put(InaccuracyType.LIE, Math.max(0.002f, lie * 0.45f));
                        }
                    }
                }
            }
            updated++;
        }

        if (updated > 0) {
            LOGGER.info("[SteelPact Tweaks] Normalized ballistics (real speed, gravity=0.0245, ADS accuracy) for {} firearms", updated);
        }
    }

    private static void ensureInaccuracyKeys(Map<InaccuracyType, Float> map, String type) {
        map.putIfAbsent(InaccuracyType.AIM, 0.015f);
        map.putIfAbsent(InaccuracyType.STAND, "shotgun".equals(type) ? 1.4f : 0.75f);
        map.putIfAbsent(InaccuracyType.MOVE, "shotgun".equals(type) ? 1.6f : 0.90f);
        map.putIfAbsent(InaccuracyType.SNEAK, "shotgun".equals(type) ? 1.1f : 0.45f);
        map.putIfAbsent(InaccuracyType.LIE, "shotgun".equals(type) ? 0.8f : 0.15f);
    }

    private static void normalizeDamageAndArmorIgnore(ResourceLocation gunId, ResourceLocation ammoId, String type, BulletData bullet) throws IllegalAccessException {
        int pellets = Math.max(1, bullet.getBulletAmount());
        boolean isBuckshot = "shotgun".equals(type) && pellets > 1;
        String p = ammoId == null ? "" : ammoId.getPath().toLowerCase(Locale.ROOT);
        String g = gunId == null ? "" : gunId.toString().toLowerCase(Locale.ROOT);

        float targetDamage;
        float targetArmorIgnore;

        if (isBuckshot) {
            // Buckshot: lethal close-range / leg-meta, ZERO armor penetration against plates
            float maxTotal = p.contains("23x75") || p.contains("4g") ? 36.0f : 30.0f;
            targetDamage = Math.min(bullet.getDamageAmount(), maxTotal / pellets);
            if (targetDamage <= 0.5f) targetDamage = maxTotal / pellets;
            targetArmorIgnore = 0.0f;
        } else if ("shotgun".equals(type)) {
            targetDamage = 20.0f;
            targetArmorIgnore = 0.30f;
        } else if (p.contains("20x") || p.contains("20mm") || p.contains("145x114") || p.contains("14_5")) {
            targetDamage = 42.0f;
            targetArmorIgnore = 0.92f;
        } else if (p.contains("50bmg") || p.contains("127x99") || p.contains("50_bmg") || p.contains("127x108")) {
            targetDamage = 36.0f;
            targetArmorIgnore = 0.88f;
        } else if (p.contains("408") || p.contains("338") || p.contains("300wm") || p.contains("300_win")) {
            targetDamage = 25.0f;
            targetArmorIgnore = 0.78f;
        } else if (p.contains("127x55")) {
            targetDamage = 22.0f;
            targetArmorIgnore = 0.70f;
        } else if (p.contains("762x54") || p.contains("762x51") || p.contains("308") || p.contains("3006") || p.contains("30_06")
            || p.contains("792x57") || p.contains("68x51") || p.contains("65") || p.contains("creedmoor")) {
            targetDamage = "sniper".equals(type) ? 20.0f : 16.5f;
            targetArmorIgnore = 0.58f;
        } else if (p.contains("762x39") || p.contains("792x33") || p.contains("300blk") || p.contains("300_aac") || p.contains("9x39")) {
            targetDamage = 12.5f;
            targetArmorIgnore = 0.42f;
        } else if (p.contains("556") || p.contains("223") || p.contains("545") || p.contains("58x42")) {
            targetDamage = 11.0f;
            targetArmorIgnore = 0.40f;
        } else if (p.contains("57x28") || p.contains("46x30")) {
            targetDamage = 7.5f;
            targetArmorIgnore = 0.35f;
        } else if (p.contains("50ae") || p.contains("44mag") || p.contains("500")) {
            targetDamage = 12.0f;
            targetArmorIgnore = 0.28f;
        } else if (p.contains("357")) {
            targetDamage = 9.5f;
            targetArmorIgnore = 0.22f;
        } else if (p.contains("45acp") || p.contains("45_acp") || p.contains("40sw") || p.contains("9x21") || p.contains("762x25")) {
            targetDamage = 8.0f;
            targetArmorIgnore = 0.18f;
        } else if (p.contains("9mm") || p.contains("9x19") || p.contains("9x18") || p.contains("22lr")
            || g.contains("blicky") || g.contains("m1905") || g.contains("gerosa")) {
            targetDamage = p.contains("22lr") ? 5.0f : 7.0f;
            targetArmorIgnore = p.contains("22lr") ? 0.05f : 0.12f;
        } else {
            targetDamage = switch (type) {
                case "pistol" -> 7.0f;
                case "smg" -> 7.5f;
                case "mg" -> 14.0f;
                case "sniper" -> 22.0f;
                default -> 11.5f;
            };
            targetArmorIgnore = switch (type) {
                case "pistol", "smg" -> 0.15f;
                case "sniper" -> 0.70f;
                case "mg" -> 0.50f;
                default -> 0.40f;
            };
        }

        DAMAGE_FIELD.setFloat(bullet, targetDamage);
        ExtraDamage extra = bullet.getExtraDamage();
        if (extra != null) {
            ARMOR_IGNORE_FIELD.setFloat(extra, Math.max(0.0f, Math.min(0.95f, targetArmorIgnore)));
        }
    }

    private static void clampMinMax(Map<InaccuracyType, Float> map, InaccuracyType key, float minVal, float maxVal) {
        Float cur = map.get(key);
        float v = cur == null ? minVal : cur;
        if (v < minVal) v = minVal;
        if (v > maxVal) v = maxVal;
        map.put(key, v);
    }

    private static void clampMax(Map<InaccuracyType, Float> map, InaccuracyType key, float maxVal) {
        Float cur = map.get(key);
        if (cur != null && cur > maxVal) {
            map.put(key, maxVal);
        }
    }

    /**
     * Returns JSON bullet.speed = (Real Muzzle Velocity m/s) / 2.0 (GlobalBulletSpeedModifier = 2.0).
     */
    private static float resolveRealJsonSpeed(ResourceLocation ammoId, String type) {
        String p = ammoId == null ? "" : ammoId.getPath().toLowerCase(Locale.ROOT);
        // Rifle & intermediate calibers (700-960 m/s -> 350-480 JSON)
        if (p.contains("145x114") || p.contains("14_5")) return 500f;          // 1000 m/s
        if (p.contains("20x") || p.contains("20mm")) return 390f;               // 780 m/s
        if (p.contains("50bmg") || p.contains("127x99") || p.contains("50_bmg")) return 445f; // 890 m/s
        if (p.contains("127x108")) return 420f;                                 // 840 m/s
        if (p.contains("408")) return 457f;                                     // 914 m/s
        if (p.contains("338")) return 440f;                                     // 880 m/s
        if (p.contains("300wm") || p.contains("300_win")) return 460f;          // 920 m/s
        if (p.contains("68x51") || p.contains("277")) return 465f;              // 930 m/s
        if (p.contains("65") || p.contains("creedmoor")) return 425f;           // 850 m/s
        if (p.contains("3006") || p.contains("30_06")) return 432f;             // 865 m/s
        if (p.contains("762x54")) return 420f;                                  // 840 m/s
        if (p.contains("762x51") || p.contains("308")) return 418f;             // 836 m/s
        if (p.contains("556") || p.contains("223")) return 445f;                // 890 m/s
        if (p.contains("545")) return 445f;                                     // 890 m/s
        if (p.contains("58x42")) return 465f;                                   // 930 m/s
        if (p.contains("762x39")) return 362f;                                  // 724 m/s
        if (p.contains("792x33")) return 342f;                                  // 685 m/s
        if (p.contains("792x57")) return 395f;                                  // 790 m/s
        if (p.contains("300blk") || p.contains("300_aac")) return 335f;         // 670 m/s
        if (p.contains("9x39")) return 150f;                                    // 300 m/s subsonic
        if (p.contains("127x55")) return 150f;                                  // 300 m/s subsonic
        if (p.contains("366")) return 295f;                                     // 590 m/s
        // PDW / Pistol / Shotgun
        if (p.contains("57x28")) return "smg".equals(type) ? 355f : 325f;       // 650-710 m/s
        if (p.contains("46x30")) return 362f;                                   // 725 m/s
        if (p.contains("762x25")) return "smg".equals(type) ? 245f : 215f;      // 430-490 m/s
        if (p.contains("9x21")) return 210f;                                    // 420 m/s
        if (p.contains("9mm") || p.contains("9x19")) return "smg".equals(type) ? 205f : 180f; // 360-410 m/s
        if (p.contains("9x18")) return 158f;                                    // 315 m/s
        if (p.contains("45acp") || p.contains("45_acp")) return 135f;           // 270 m/s
        if (p.contains("40sw")) return 165f;                                    // 330 m/s
        if (p.contains("357")) return 205f;                                     // 410 m/s
        if (p.contains("44mag")) return 210f;                                   // 420 m/s
        if (p.contains("50ae")) return 225f;                                    // 450 m/s
        if (p.contains("22lr")) return 170f;                                    // 340 m/s
        if (p.contains("12g") || p.contains("20g") || p.contains("10g") || p.contains("23x75")) return 195f; // 390 m/s

        return switch (type) {
            case "pistol" -> 180f;   // 360 m/s
            case "smg" -> 205f;      // 410 m/s
            case "shotgun" -> 195f;  // 390 m/s
            case "mg" -> 420f;       // 840 m/s
            case "sniper" -> 445f;   // 890 m/s
            default -> 425f;         // 850 m/s (rifle)
        };
    }
}
