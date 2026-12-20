package dev.steelpact.tweaks;

import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.resource.index.CommonGunIndex;
import com.tacz.guns.resource.pojo.data.gun.Bolt;
import com.tacz.guns.resource.pojo.data.gun.GunData;
import com.tacz.guns.resource.pojo.data.gun.GunRecoil;
import com.tacz.guns.resource.pojo.data.gun.GunRecoilKeyFrame;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Standardizes TaCZ gun recoil curves across modern weapons to match the EFT
 * (Escape from Tarkov) pack recoil pattern by weapon category, while preserving
 * bolt-action rifles and WWII-or-earlier firearms.
 */
public final class TarkovRecoilStandardizer {
    private static final Logger LOGGER = LoggerFactory.getLogger(TarkovRecoilStandardizer.class);
    private static final Set<GunData> PATCHED = Collections.newSetFromMap(new IdentityHashMap<>());

    private static final Set<String> LEGACY_NAMESPACES = Set.of("antiques", "ww");
    private static final List<String> LEGACY_KEYWORDS = List.of(
        "kar98", "m1garand", "garand", "mosin", "enfield", "mp40", "thompson",
        "ppsh", "sten", "stg44", "fg42", "m1_carbine", "m1carbine", "m1903",
        "m1905", "m1918", "m1919", "m2hb", "bren", "arisaka", "type_99",
        "type_100", "svt", "dp27", "dp28", "nagant", "luger", "tt33", "webley",
        "panzerfaust", "bazooka", "panzerschreck", "chauchat", "lewis", "gewehr",
        "springfield", "mauser", "welrod", "grease_gun", "mg42", "mg34", "ptrs",
        "ptrd", "chsrg", "gras74", "gew71", "werndl", "beaum71", "kar71",
        "swiss78", "reichs79", "vtterli"
    );

    private static final Map<String, ResourceLocation> EFT_TEMPLATES = Map.of(
        "rifle", new ResourceLocation("eft", "ak74m"),
        "mg", new ResourceLocation("eft", "ak74m"),
        "smg", new ResourceLocation("eft", "mp5"),
        "pistol", new ResourceLocation("eft", "92g"),
        "shotgun", new ResourceLocation("eft", "mp153"),
        "sniper", new ResourceLocation("eft", "ak50"),
        "rpg", new ResourceLocation("eft", "gl40")
    );

    private TarkovRecoilStandardizer() {
    }

    public static void ensureApplied() {
        Set<Map.Entry<ResourceLocation, CommonGunIndex>> all = TimelessAPI.getAllCommonGunIndex();
        if (all.isEmpty()) {
            return;
        }
        boolean needsPass = false;
        for (Map.Entry<ResourceLocation, CommonGunIndex> entry : all) {
            GunData data = entry.getValue().getGunData();
            if (data != null && !PATCHED.contains(data)) {
                needsPass = true;
                break;
            }
        }
        if (!needsPass) {
            return;
        }

        int applied = 0;
        for (Map.Entry<ResourceLocation, CommonGunIndex> entry : all) {
            ResourceLocation gunId = entry.getKey();
            CommonGunIndex index = entry.getValue();
            GunData data = index.getGunData();
            if (data == null || PATCHED.contains(data)) {
                continue;
            }
            PATCHED.add(data);

            if (isExcluded(gunId, data)) {
                continue;
            }

            GunRecoil target = data.getRecoil();
            if (target == null) {
                continue;
            }

            GunRecoil template = resolveTemplate(index.getType());
            if (template != null) {
                String type = index.getType() == null ? "" : index.getType().toLowerCase(Locale.ROOT);
                String path = gunId.getPath().toLowerCase(Locale.ROOT);
                float scale = 1.0f;
                if (path.contains("fal")) {
                    scale = 0.62f;
                } else if ("mg".equals(type)) {
                    // LMGs (RPK-16, RPK-74, M249, PKM, etc.) kick noticeably harder standing;
                    // HeavyWeaponAndPoseHandler strongly reduces recoil when crouched/prone/resting.
                    scale = 1.55f;
                }
                target.setPitch(copyFrames(template.getPitch(), scale));
                target.setYaw(copyFrames(template.getYaw(), scale));
                applied++;
            }
        }
        if (applied > 0) {
            LOGGER.info("[SteelPact Tweaks] Standardized recoil to EFT pattern for {} weapons", applied);
        }
    }

    private static boolean isExcluded(ResourceLocation gunId, GunData data) {
        if ("eft".equals(gunId.getNamespace())) {
            return true;
        }
        if (data.getBolt() == Bolt.MANUAL_ACTION) {
            return true;
        }
        String ns = gunId.getNamespace().toLowerCase(Locale.ROOT);
        if (LEGACY_NAMESPACES.contains(ns)) {
            return true;
        }
        String path = gunId.getPath().toLowerCase(Locale.ROOT);
        for (String kw : LEGACY_KEYWORDS) {
            if (path.contains(kw)) {
                return true;
            }
        }
        return false;
    }

    private static GunRecoil resolveTemplate(String type) {
        String key = type == null ? "rifle" : type.toLowerCase(Locale.ROOT);
        ResourceLocation templateId = EFT_TEMPLATES.getOrDefault(key, EFT_TEMPLATES.get("rifle"));
        GunRecoil live = TimelessAPI.getCommonGunIndex(templateId)
            .map(idx -> idx.getGunData().getRecoil())
            .orElse(null);
        if (live != null && live.getPitch() != null && live.getYaw() != null) {
            return live;
        }
        return buildFallback(key);
    }

    private static GunRecoil buildFallback(String type) {
        GunRecoil recoil = new GunRecoil();
        switch (type) {
            case "smg" -> {
                recoil.setPitch(new GunRecoilKeyFrame[] {
                    kf(0f, 0.4f, 0.4f),
                    kf(0.2f, 0.2f, 0.2f),
                    kf(0.4f, -0.2f, -0.2f),
                    kf(0.55f, 0f, 0f)
                });
                recoil.setYaw(new GunRecoilKeyFrame[] {
                    kf(0f, -0.2f, 0.25f),
                    kf(0.35f, 0f, 0f)
                });
            }
            case "pistol" -> {
                recoil.setPitch(new GunRecoilKeyFrame[] {
                    kf(0f, 1.0f, 1.0f),
                    kf(0.2f, 0.3f, 0.3f),
                    kf(0.35f, -0.15f, -0.15f),
                    kf(0.5f, 0f, 0f)
                });
                recoil.setYaw(new GunRecoilKeyFrame[] {
                    kf(0f, -0.2f, 0.2f),
                    kf(0.3f, 0f, 0f)
                });
            }
            case "shotgun" -> {
                recoil.setPitch(new GunRecoilKeyFrame[] {
                    kf(0f, 2.4f, 2.4f),
                    kf(0.3f, 0.2f, 0.2f),
                    kf(0.5f, -0.05f, -0.05f),
                    kf(0.65f, 0f, 0f)
                });
                recoil.setYaw(new GunRecoilKeyFrame[] {
                    kf(0f, -0.3f, 0.34f),
                    kf(0.35f, 0f, 0f)
                });
            }
            case "sniper" -> {
                recoil.setPitch(new GunRecoilKeyFrame[] {
                    kf(0f, 2.0f, 2.0f),
                    kf(0.15f, 5.4f, 5.4f),
                    kf(0.5f, 0.5f, 0.5f),
                    kf(0.6f, 0f, 0f)
                });
                recoil.setYaw(new GunRecoilKeyFrame[] {
                    kf(0f, -0.8f, 0.7f),
                    kf(0.35f, 0f, 0f)
                });
            }
            case "rpg" -> {
                recoil.setPitch(new GunRecoilKeyFrame[] {
                    kf(0f, 2.5f, 2.5f),
                    kf(0.3f, 2.0f, 2.0f),
                    kf(0.55f, 0f, 0f)
                });
                recoil.setYaw(new GunRecoilKeyFrame[] {
                    kf(0f, -0.25f, 0.25f),
                    kf(0.35f, 0f, 0f)
                });
            }
            default -> {
                recoil.setPitch(new GunRecoilKeyFrame[] {
                    kf(0f, 0.85f, 0.85f),
                    kf(0.2f, 0.35f, 0.35f),
                    kf(0.4f, -0.2f, -0.2f),
                    kf(0.55f, 0f, 0f)
                });
                recoil.setYaw(new GunRecoilKeyFrame[] {
                    kf(0f, -0.27f, 0.30f),
                    kf(0.35f, 0f, 0f)
                });
            }
        }
        return recoil;
    }

    private static GunRecoilKeyFrame[] copyFrames(GunRecoilKeyFrame[] src, float scale) {
        if (src == null) {
            return new GunRecoilKeyFrame[0];
        }
        GunRecoilKeyFrame[] copy = new GunRecoilKeyFrame[src.length];
        for (int i = 0; i < src.length; i++) {
            float[] val = src[i].getValue();
            copy[i] = kf(
                src[i].getTime(),
                val != null && val.length > 0 ? val[0] * scale : 0f,
                val != null && val.length > 1 ? val[1] * scale : 0f
            );
        }
        return copy;
    }

    private static GunRecoilKeyFrame kf(float time, float min, float max) {
        GunRecoilKeyFrame frame = new GunRecoilKeyFrame();
        frame.setTime(time);
        frame.setValue(new float[] { min, max });
        return frame;
    }
}
