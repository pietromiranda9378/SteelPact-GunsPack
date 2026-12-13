package dev.steelpact.tweaks;

import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.client.resource.ClientIndexManager;
import com.tacz.guns.client.resource.index.ClientGunIndex;
import com.tacz.guns.resource.CommonAssetsManager;
import com.tacz.guns.resource.index.CommonAmmoIndex;
import com.tacz.guns.resource.index.CommonGunIndex;
import com.tacz.guns.resource.pojo.data.gun.GunData;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.loading.FMLEnvironment;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Enforces global ammo deduplication & EFT debloat at runtime so even encrypted
 * packs loaded by Arcana (recursion/taczpack.dat) cannot re-introduce removed ammo IDs.
 */
public final class AmmoDebloatManager {
    private static final Set<String> EFT_KEEP_AMMO = Set.of(
        "9x21_sp10", "9x21_sp11",
        "366_ap", "366_tkm_eko", "366_tkm_fmj", "366_tkm_shotshell"
    );

    private static final Set<String> OTHER_REMOVE_AMMO = Set.of(
        "newpack:22lr", "tacz:22wmr", "tacz:545x39", "arpi:473mm",
        "cib:127x108", "rfp:127x108", "rfp:nm338", "cib:35mm",
        "wyyc1991:3006", "daffas_arsenal:acp45", "daffas_arsenal:daffas_40mm",
        "daffas_arsenal:500", "rfp:762x54r", "newpack:china762mm",
        "ww:8mm", "hamster:12g_buckshot", "newpack:9x39mm",
        "wyyc1991:184", "wyyc1991:32acp", "newpack:32acp",
        "wyyc1991:65x50", "newpack:6.5x50mm", "ww:65a", "newpack:9x18mm",
        "daffas_arsenal:water"
    );

    private static Field ammoIdField;
    private static boolean fieldLookupFailed = false;

    private AmmoDebloatManager() {
    }

    public static boolean isRemovedAmmo(ResourceLocation id) {
        if (id == null) return false;
        if ("eft".equals(id.getNamespace())) {
            return !EFT_KEEP_AMMO.contains(id.getPath());
        }
        if ("hamster".equals(id.getNamespace())) {
            String p = id.getPath();
            if (p.startsWith("compact_ammo") || p.startsWith("medium_ammo") || p.startsWith("long_ammo")) {
                return true;
            }
        }
        return OTHER_REMOVE_AMMO.contains(id.toString());
    }

    public static ResourceLocation remapHamsterGunAmmo(ResourceLocation gunId) {
        if (gunId == null || !"hamster".equals(gunId.getNamespace())) return null;
        return switch (gunId.getPath()) {
            case "sks" -> new ResourceLocation("tacz", "762x39");
            case "berthier", "lebel1886", "mosin91", "martinihenry" -> new ResourceLocation("tacz", "762x54");
            case "gew98", "mg1417", "madsen", "luger1906", "type4", "type99" -> new ResourceLocation("tacz", "792x57");
            case "gras1874", "krag", "m1903", "m1garand", "p17", "sharps", "win1894" -> new ResourceLocation("tacz", "30_06");
            case "smle_mk3" -> new ResourceLocation("ww", "303");
            case "hellriegelm1915", "lugerp08", "mp18", "smg0818" -> new ResourceLocation("tacz", "9mm");
            case "makarov" -> new ResourceLocation("wyyc1991", "9x18");
            case "annihilator", "colt1873", "m1879revolver", "remington1875", "remington1890",
                 "sw_mk2", "sw_mk2_41", "webley" -> new ResourceLocation("tacz", "45acp");
            case "coltm1851", "coltm1892", "coltm1892pair", "nagantcarbine", "nagantm1895",
                 "pedersendevicegun", "win1873" -> new ResourceLocation("tacz", "357mag");
            case "bergman1896" -> new ResourceLocation("tacz", "762x25");
            default -> null;
        };
    }

    public static ResourceLocation remapAmmo(ResourceLocation id) {
        if (id == null) return null;
        String s = id.toString();
        if ("eft".equals(id.getNamespace())) {
            String p = id.getPath();
            if (p.startsWith("9x19_")) return new ResourceLocation("tacz", "9mm");
            if (p.startsWith("45acp_")) return new ResourceLocation("tacz", "45acp");
            if (p.startsWith("50ae_")) return new ResourceLocation("tacz", "50ae");
            if (p.startsWith("46x30_")) return new ResourceLocation("tacz", "46x30");
            if (p.startsWith("57x28_")) return new ResourceLocation("tacz", "57x28");
            if (p.startsWith("545x39_")) return new ResourceLocation("suffuse", "545x39");
            if (p.startsWith("556x45_")) return new ResourceLocation("tacz", "556x45");
            if (p.startsWith("58x42_")) return new ResourceLocation("tacz", "58x42");
            if (p.startsWith("762x39_")) return new ResourceLocation("tacz", "762x39");
            if (p.startsWith("762x51_")) return new ResourceLocation("tacz", "308");
            if (p.startsWith("762x54r_")) return new ResourceLocation("tacz", "762x54");
            if (p.startsWith("9x39_")) return new ResourceLocation("cib", "9x39mm");
            if (p.startsWith("127x55_") || p.startsWith("127x54_")) return new ResourceLocation("suffuse", "12.7x55");
            if (p.startsWith("127x99_")) return new ResourceLocation("tacz", "50bmg");
            if (p.startsWith("12g_")) return new ResourceLocation("tacz", "12g");
            if (p.startsWith("eft_m")) return new ResourceLocation("tacz", "40mm");
            if ("22lr".equals(p)) return new ResourceLocation("suffuse", ".22lr");
            if (p.startsWith("2070_")) return new ResourceLocation("wyyc1991", "20g");
            return null;
        }
        return switch (s) {
            case "newpack:22lr" -> new ResourceLocation("suffuse", ".22lr");
            case "tacz:22wmr" -> new ResourceLocation("suffuse", ".22wmr");
            case "tacz:545x39" -> new ResourceLocation("suffuse", "545x39");
            case "arpi:473mm" -> new ResourceLocation("suffuse", "4.73x33mm");
            case "cib:127x108", "rfp:127x108" -> new ResourceLocation("suffuse", "12.7x108mm");
            case "rfp:nm338" -> new ResourceLocation("suffuse", "338nm");
            case "cib:35mm" -> new ResourceLocation("suffuse", "35x32mm");
            case "wyyc1991:3006" -> new ResourceLocation("tacz", "30_06");
            case "daffas_arsenal:acp45" -> new ResourceLocation("tacz", "45acp");
            case "daffas_arsenal:daffas_40mm" -> new ResourceLocation("tacz", "40mm");
            case "daffas_arsenal:500" -> new ResourceLocation("tacz", "500mag");
            case "rfp:762x54r" -> new ResourceLocation("tacz", "762x54");
            case "newpack:china762mm" -> new ResourceLocation("tacz", "762x39");
            case "ww:8mm" -> new ResourceLocation("cib", "8x22");
            case "hamster:12g_buckshot" -> new ResourceLocation("tacz", "12g");
            case "newpack:9x39mm" -> new ResourceLocation("cib", "9x39mm");
            case "wyyc1991:184" -> new ResourceLocation("cib", "18.4");
            case "wyyc1991:32acp", "newpack:32acp" -> new ResourceLocation("cib", "32acp");
            case "wyyc1991:65x50", "newpack:6.5x50mm", "ww:65a" -> new ResourceLocation("cib", "65x50");
            case "newpack:9x18mm" -> new ResourceLocation("wyyc1991", "9x18");
            default -> null;
        };
    }

    public static void ensureApplied() {
        purgeCommonAmmo();
        remapCommonGuns();
        if (FMLEnvironment.dist == Dist.CLIENT) {
            purgeClientAmmoAndRemapGuns();
        }
    }

    private static void purgeCommonAmmo() {
        try {
            Set<Map.Entry<ResourceLocation, CommonAmmoIndex>> all = CommonAssetsManager.get().getAllAmmos();
            if (all == null || all.isEmpty()) return;
            List<ResourceLocation> toRemove = null;
            for (Map.Entry<ResourceLocation, CommonAmmoIndex> e : all) {
                if (isRemovedAmmo(e.getKey())) {
                    if (toRemove == null) toRemove = new ArrayList<>();
                    toRemove.add(e.getKey());
                }
            }
            if (toRemove != null) {
                Iterator<Map.Entry<ResourceLocation, CommonAmmoIndex>> it = all.iterator();
                while (it.hasNext()) {
                    if (isRemovedAmmo(it.next().getKey())) {
                        it.remove();
                    }
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static void remapCommonGuns() {
        try {
            for (Map.Entry<ResourceLocation, CommonGunIndex> entry : TimelessAPI.getAllCommonGunIndex()) {
                remapGunData(entry.getKey(), entry.getValue().getGunData());
            }
        } catch (Throwable ignored) {
        }
    }

    private static void purgeClientAmmoAndRemapGuns() {
        try {
            ClientIndexManager.AMMO_INDEX.keySet().removeIf(AmmoDebloatManager::isRemovedAmmo);
            for (Map.Entry<ResourceLocation, ClientGunIndex> entry : ClientIndexManager.getAllGuns()) {
                remapGunData(entry.getKey(), entry.getValue().getGunData());
            }
        } catch (Throwable ignored) {
        }
    }

    private static void remapGunData(ResourceLocation gunId, GunData data) {
        if (data == null) return;
        ResourceLocation cur = data.getAmmoId();
        ResourceLocation mapped = remapHamsterGunAmmo(gunId);
        if (mapped == null) {
            mapped = remapAmmo(cur);
        }
        if (mapped == null || mapped.equals(cur)) return;
        if (ammoIdField == null && !fieldLookupFailed) {
            try {
                ammoIdField = GunData.class.getDeclaredField("ammoId");
                ammoIdField.setAccessible(true);
            } catch (Throwable t) {
                fieldLookupFailed = true;
                return;
            }
        }
        if (ammoIdField != null) {
            try {
                ammoIdField.set(data, mapped);
            } catch (Throwable ignored) {
            }
        }
    }
}
