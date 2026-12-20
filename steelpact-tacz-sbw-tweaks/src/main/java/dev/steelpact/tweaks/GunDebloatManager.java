package dev.steelpact.tweaks;

import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.client.resource.ClientIndexManager;
import com.tacz.guns.resource.CommonAssetsManager;
import com.tacz.guns.resource.index.CommonGunIndex;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.Set;

/**
 * Purges exact duplicate gun IDs at runtime (even when Arcana caches taczpack.dat),
 * keeping slightly different variants and same-pack variants intact.
 */
public final class GunDebloatManager {
    private static final Logger LOGGER = LoggerFactory.getLogger(GunDebloatManager.class);
    private static boolean purgedCommon = false;
    private static boolean purgedClient = false;

    public static final Set<String> REMOVED_GUN_IDS = Set.of(
        "tacz:rpg7",
        "tacz:ak12",
        "rainforest:at4",
        "daffas_arsenal:m79sohrt",
        "cib:nova",
        "newpack:m1903"
    );

    private GunDebloatManager() {}

    public static boolean isRemovedGun(ResourceLocation gunId) {
        return gunId != null && REMOVED_GUN_IDS.contains(gunId.toString());
    }

    @SuppressWarnings("unchecked")
    public static void ensureApplied() {
        if (!purgedCommon) {
            try {
                Field f = CommonAssetsManager.class.getDeclaredField("gunIndex");
                f.setAccessible(true);
                Object mapObj = f.get(CommonAssetsManager.get());
                if (mapObj instanceof Map<?, ?> map && !map.isEmpty()) {
                    int removed = 0;
                    var it = ((Map<ResourceLocation, CommonGunIndex>) map).entrySet().iterator();
                    while (it.hasNext()) {
                        if (isRemovedGun(it.next().getKey())) {
                            it.remove();
                            removed++;
                        }
                    }
                    purgedCommon = true;
                    if (removed > 0) {
                        LOGGER.info("[SteelPact Tweaks] Purged {} duplicate gun IDs from CommonAssetsManager", removed);
                    }
                }
            } catch (Throwable ignored) {
                purgedCommon = true;
            }
        }

        if (!purgedClient) {
            try {
                if (!TimelessAPI.getAllClientGunIndex().isEmpty()) {
                    Field f = ClientIndexManager.class.getDeclaredField("GUN_INDEX");
                    f.setAccessible(true);
                    Object mapObj = f.get(null);
                    if (mapObj instanceof Map<?, ?> map) {
                        int removed = 0;
                        var it = ((Map<ResourceLocation, ?>) map).entrySet().iterator();
                        while (it.hasNext()) {
                            if (isRemovedGun(it.next().getKey())) {
                                it.remove();
                                removed++;
                            }
                        }
                        purgedClient = true;
                        if (removed > 0) {
                            LOGGER.info("[SteelPact Tweaks] Purged {} duplicate gun IDs from ClientIndexManager", removed);
                        }
                    }
                }
            } catch (Throwable ignored) {
                purgedClient = true;
            }
        }
    }
}
