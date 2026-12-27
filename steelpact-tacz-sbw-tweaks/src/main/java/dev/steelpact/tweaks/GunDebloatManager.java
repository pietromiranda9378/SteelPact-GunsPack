package dev.steelpact.tweaks;

import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.client.resource.ClientIndexManager;
import com.tacz.guns.resource.CommonAssetsManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.loading.FMLEnvironment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;
import java.util.Set;

/**
 * Purges exact duplicate gun IDs at runtime (regardless of tacz_default_gun files
 * or Arcana caches), keeping distinct variants and unique TaCZ 1.2.0 weapons intact.
 */
public final class GunDebloatManager {
    private static final Logger LOGGER = LoggerFactory.getLogger(GunDebloatManager.class);

    public static final Set<String> REMOVED_GUN_IDS = Set.of(
        // Previously removed exact duplicates + user-requested removals
        "tacz:rpg7",
        "tacz:ak12",
        "rainforest:at4",
        "daffas_arsenal:m79sohrt",
        "cib:nova",
        "newpack:m1903",
        // Exact duplicates reintroduced by tacz_default_gun 1.2.0
        "tacz:aa12",
        "tacz:ai_awp",
        "tacz:ak47",
        "tacz:ak74m",
        "tacz:cz75",
        "tacz:db_long",
        "tacz:db_short",
        "tacz:fn_fal",
        "tacz:g36k",
        "tacz:glock_17",
        "tacz:hk_mk23",
        "tacz:hk_mp5a5",
        "tacz:hk_mp7a1",
        "tacz:kar98",
        "tacz:m16a1",
        "tacz:m1897",
        "tacz:m249",
        "tacz:m4a1",
        "tacz:minigun",
        "tacz:mk18",
        "tacz:p90",
        "tacz:qbz_191",
        "tacz:qbz_95",
        "tacz:spas_12",
        "tacz:svd",
        "tacz:tec_9",
        "tacz:ump45",
        "tacz:uzi",
        "tacz:vector45",
        // Unrealistic / fictional / meme guns removed per user request (cib:error & newpack:hl2_9mm kept)
        "maxstuff:z80",
        "maxstuff:nailgun",
        "maxstuff:potassium_power",
        "wyyc1991:emak",
        "wyyc1991:emak_burst",
        "wyyc1991:m41a",
        "wyyc1991:m41s",
        "wyyc1991:dc56",
        "wyyc1991:p50",
        "tacz:lonetrail"
    );

    public static final Map<String, ResourceLocation> TAB_ICON_REMAPS = Map.of(
        "tacz:m249", new ResourceLocation("rfp", "m249_t"),
        "tacz:rpg7", new ResourceLocation("murasamet", "rpg7_pg7heat"),
        "tacz:hk_mp5a5", new ResourceLocation("eft", "mp5"),
        "tacz:db_short", new ResourceLocation("suffuse", "spas12"),
        "tacz:ak47", new ResourceLocation("daffas_arsenal", "ak47"),
        "tacz:ai_awp", new ResourceLocation("maxstuff", "ai_awp"),
        "tacz:glock_17", new ResourceLocation("eft", "mp443")
    );

    private static long lastLoggedCommonRev = -1;
    private static long lastClientRevision = -1;

    private GunDebloatManager() {}

    public static boolean isRemovedGun(ResourceLocation gunId) {
        return gunId != null && REMOVED_GUN_IDS.contains(gunId.toString());
    }

    public static ResourceLocation remapTabIcon(ResourceLocation gunId) {
        if (gunId == null) return null;
        return TAB_ICON_REMAPS.get(gunId.toString());
    }

    public static String remapTabIcon(String gunId) {
        if (gunId == null) return null;
        ResourceLocation mapped = TAB_ICON_REMAPS.get(gunId);
        return mapped != null ? mapped.toString() : null;
    }

    public static int purgeCommonMap() {
        try {
            var allGuns = CommonAssetsManager.get().getAllGuns();
            if (allGuns == null || allGuns.isEmpty()) return 0;
            int before = allGuns.size();
            allGuns.removeIf(e -> isRemovedGun(e.getKey()));
            int removed = before - allGuns.size();
            if (removed > 0) {
                LOGGER.info("[SteelPact Tweaks] Purged {} duplicate gun IDs from CommonAssetsManager", removed);
            }
            return removed;
        } catch (Throwable t) {
            return 0;
        }
    }

    public static int purgeClientMap() {
        if (FMLEnvironment.dist != Dist.CLIENT) return 0;
        try {
            if (ClientIndexManager.GUN_INDEX.isEmpty()) return 0;
            int before = ClientIndexManager.GUN_INDEX.size();
            ClientIndexManager.GUN_INDEX.keySet().removeIf(GunDebloatManager::isRemovedGun);
            int removed = before - ClientIndexManager.GUN_INDEX.size();
            if (removed > 0) {
                LOGGER.info("[SteelPact Tweaks] Purged {} duplicate gun IDs from ClientIndexManager", removed);
            }
            return removed;
        } catch (Throwable t) {
            return 0;
        }
    }

    public static void ensureApplied() {
        try {
            if (!TimelessAPI.getAllCommonGunIndex().isEmpty()) {
                int removed = purgeCommonMap();
                if (removed > 0 && lastLoggedCommonRev == -1) {
                    lastLoggedCommonRev = 1;
                }
            }
        } catch (Throwable ignored) {
        }

        if (FMLEnvironment.dist == Dist.CLIENT) {
            try {
                long rev = ClientIndexManager.resourceRevision();
                if (!ClientIndexManager.GUN_INDEX.isEmpty() && (rev != lastClientRevision || ClientIndexManager.GUN_INDEX.containsKey(new ResourceLocation("tacz", "ak47")))) {
                    purgeClientMap();
                    lastClientRevision = rev;
                }
            } catch (Throwable ignored) {
            }
        }
    }
}
