package dev.steelpact.tweaks;

import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.resource.index.CommonGunIndex;
import net.minecraft.resources.ResourceLocation;

import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Unifies TaCZ Overhaul's per-gun magazines into shared real-world magazine families
 * (e.g., all SVDs share 1 SVD magazine, all M4A1/HK416/SCAR-L share STANAG 5.56, etc.).
 */
public final class MagazineFamilyRegistry {
    public enum Family {
        STANAG_556("STANAG 5.56x45mm"),
        AK_545("AK-74 5.45x39mm"),
        AK_762("AKM 7.62x39mm"),
        SVD_54R("SVD 7.62x54mmR"),
        SR25_762("SR-25 / AR-10 7.62x51mm"),
        FAL_762("FN FAL 7.62x51mm"),
        G3_762("HK G3 7.62x51mm"),
        GLOCK_9MM("Glock 9x19mm"),
        MP5_9MM("HK MP5 9x19mm"),
        VAL_9X39("AS VAL / VSS 9x39mm"),
        P90_57("FN P90 5.7x28mm"),
        MP7_46("HK MP7 4.6x30mm");

        public final String displayName;

        Family(String displayName) {
            this.displayName = displayName;
        }
    }

    private static final Map<ResourceLocation, Family> GUN_TO_FAMILY = new ConcurrentHashMap<>();
    private static final Map<Family, ResourceLocation> CANONICAL_GUN = new EnumMap<>(Family.class);

    private MagazineFamilyRegistry() {}

    public static Family getFamily(ResourceLocation gunId) {
        if (gunId == null) return null;
        return GUN_TO_FAMILY.computeIfAbsent(gunId, MagazineFamilyRegistry::classify);
    }

    public static ResourceLocation canonicalize(ResourceLocation gunId) {
        if (gunId == null) return null;
        Family fam = getFamily(gunId);
        if (fam == null) return gunId;
        ResourceLocation canon = CANONICAL_GUN.get(fam);
        if (canon != null && TimelessAPI.getCommonGunIndex(canon).isPresent()) {
            return canon;
        }
        // Pick first matching loaded gun as canonical representative
        for (Map.Entry<ResourceLocation, CommonGunIndex> entry : TimelessAPI.getAllCommonGunIndex()) {
            if (getFamily(entry.getKey()) == fam) {
                CANONICAL_GUN.put(fam, entry.getKey());
                return entry.getKey();
            }
        }
        CANONICAL_GUN.putIfAbsent(fam, gunId);
        return CANONICAL_GUN.get(fam);
    }

    private static Family classify(ResourceLocation gunId) {
        String p = gunId.getPath().toLowerCase(Locale.ROOT);
        String ammo = TimelessAPI.getCommonGunIndex(gunId)
            .map(idx -> idx.getGunData().getAmmoId())
            .map(id -> id.getPath().toLowerCase(Locale.ROOT))
            .orElse("");

        // SVD / Dragunov
        if (p.contains("svd") || p.contains("svds") || p.contains("svdk")) {
            return Family.SVD_54R;
        }
        // AS VAL / VSS
        if (p.contains("asval") || p.contains("as_val") || p.contains("vss") || ammo.contains("9x39")) {
            return Family.VAL_9X39;
        }
        // P90 / MP7
        if (p.contains("p90")) return Family.P90_57;
        if (p.contains("mp7")) return Family.MP7_46;
        // MP5
        if (p.contains("mp5")) return Family.MP5_9MM;
        // Glock
        if (p.contains("glock") || p.matches(".*\\bg1[789]\\b.*") || p.startsWith("g17") || p.startsWith("g18") || p.startsWith("g19")) {
            if (ammo.contains("9mm") || ammo.contains("9x19") || ammo.isEmpty()) {
                return Family.GLOCK_9MM;
            }
        }
        // FAL / G3 / SR-25
        if (p.contains("fal") && (ammo.contains("762x51") || ammo.contains("308") || ammo.isEmpty())) return Family.FAL_762;
        if ((p.contains("hk_g3") || p.contains("g3a3") || p.contains("g3sg1")) && (ammo.contains("762x51") || ammo.contains("308") || ammo.isEmpty())) return Family.G3_762;
        if (p.contains("sr25") || p.contains("m110") || p.contains("ar10") || p.contains("rsass")) return Family.SR25_762;

        // AK-74 / AK-12 (5.45x39)
        if ((p.contains("ak74") || p.contains("ak_74") || p.contains("aks74") || p.contains("ak12") || p.contains("ak_12") || p.contains("ak105"))
            && (ammo.contains("545") || ammo.isEmpty())) {
            return Family.AK_545;
        }
        // AKM / AK-47 / AK-103 (7.62x39)
        if ((p.contains("akm") || p.contains("ak47") || p.contains("ak_47") || p.contains("ak103") || p.contains("ak104"))
            && (ammo.contains("762x39") || ammo.isEmpty())) {
            return Family.AK_762;
        }
        // STANAG 5.56x45mm rifles
        if ((ammo.contains("556") || ammo.contains("223") || ammo.isEmpty())
            && (p.contains("m4a1") || p.contains("m4_") || p.equals("m4") || p.contains("hk416") || p.contains("m16")
                || p.contains("scarl") || p.contains("scar_l") || p.contains("f2000") || p.contains("l85")
                || p.contains("sa80") || p.contains("ar15") || p.contains("mk18") || p.contains("spr15")
                || p.contains("sig556") || p.contains("cz805") || p.contains("acr"))) {
            return Family.STANAG_556;
        }
        return null;
    }
}
