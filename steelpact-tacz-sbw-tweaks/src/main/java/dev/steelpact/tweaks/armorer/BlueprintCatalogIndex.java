package dev.steelpact.tweaks.armorer;

import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.item.builder.GunItemBuilder;
import com.tacz.guns.resource.index.CommonGunIndex;
import com.tacz.guns.resource.pojo.data.gun.BulletData;
import com.tacz.guns.resource.pojo.data.gun.GunData;
import dev.steelpact.tweaks.GunDebloatManager;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Shared catalog index backing the free Blueprint Box (BlueprintCatalogScreen)
 * and server-side IssueCatalogBlueprintPacket validation.
 *
 * Automatically classifies all active TaCZ weapons and SBW/VehiclePack vehicles
 * by category, geopolitical bloc, country, tier, stats, and HBM Assembly cost.
 */
public final class BlueprintCatalogIndex {

    public static final Set<String> NON_CRAFTABLE_GUN_IDS = Set.of(
        "cib:error"
    );

    public static final Set<String> HIDDEN_SBW_VEHICLES = Set.of(
        // Duplicated by embedded vehicle pack (keeping superbwarfare:type_63)
        "superbwarfare:a_10a", "superbwarfare:ah_6", "superbwarfare:bmp_2",
        "superbwarfare:bradley", "superbwarfare:ju_87", "superbwarfare:lav_25",
        "superbwarfare:lav_ad", "superbwarfare:m_1a_2", "superbwarfare:mi_28",
        "superbwarfare:t_90a", "superbwarfare:tow", "superbwarfare:ztz_99a",
        // Futuristic / fictional / meme
        "superbwarfare:annihilator", "superbwarfare:kv_16", "superbwarfare:laser_tower",
        "superbwarfare:prism_tank", "superbwarfare:tom_6", "superbwarfare:waveforce_tower",
        "superbwarfare:wheel_chair", "superbwarfare:yx_100"
    );

    public static final class CatalogEntry {
        public final boolean isVehicle;
        public final ResourceLocation id;
        public final String name;
        public final String category;
        public final String bloc;
        public final String country;
        public final int tier;
        public final String caliberOrSub;
        public final String statsLine1;
        public final String statsLine2;
        public final String costLine;
        public final ItemStack displayStack;

        public CatalogEntry(boolean isVehicle, ResourceLocation id, String name, String category,
                            String bloc, String country, int tier, String caliberOrSub,
                            String statsLine1, String statsLine2, String costLine, ItemStack displayStack) {
            this.isVehicle = isVehicle;
            this.id = id;
            this.name = name;
            this.category = category;
            this.bloc = bloc;
            this.country = country;
            this.tier = tier;
            this.caliberOrSub = caliberOrSub;
            this.statsLine1 = statsLine1;
            this.statsLine2 = statsLine2;
            this.costLine = costLine;
            this.displayStack = displayStack;
        }
    }

    private static final Logger LOGGER = LoggerFactory.getLogger("steelpact_tweaks");

    private static volatile List<CatalogEntry> cachedGuns;
    private static volatile List<CatalogEntry> cachedVehicles;
    private static volatile Map<String, ItemStack> vehicleContainerMap;
    private static volatile Map<String, String> vehiclePackCategoryMap;

    private static volatile boolean steelPactTierResolved;
    private static volatile Method spResolveGunTierMethod;
    private static volatile Method spResolveVehicleTierMethod;

    private static void ensureSteelPactTierApi() {
        if (steelPactTierResolved) return;
        synchronized (BlueprintCatalogIndex.class) {
            if (steelPactTierResolved) return;
            try {
                Class<?> cls = Class.forName("steelpact.common.stock.equipment.EquipmentManager");
                spResolveGunTierMethod = cls.getMethod("resolveGunTier", String.class);
                spResolveVehicleTierMethod = cls.getMethod("resolveVehicleTier", String.class);
            } catch (Throwable ignored) {
                spResolveGunTierMethod = null;
                spResolveVehicleTierMethod = null;
            }
            steelPactTierResolved = true;
        }
    }

    private static int lookupSteelPactTier(boolean vehicle, String idStr) {
        if (idStr == null || idStr.isBlank()) return 0;
        ensureSteelPactTierApi();
        Method m = vehicle ? spResolveVehicleTierMethod : spResolveGunTierMethod;
        if (m == null) return 0;
        try {
            Object res = m.invoke(null, idStr);
            if (res instanceof Integer i && i >= 1 && i <= 5) {
                return i;
            }
        } catch (Throwable ignored) {
        }
        return 0;
    }

    private BlueprintCatalogIndex() {
    }

    public static void clearCache() {
        cachedGuns = null;
        cachedVehicles = null;
        vehicleContainerMap = null;
        vehiclePackCategoryMap = null;
        try {
            net.minecraftforge.fml.DistExecutor.unsafeRunWhenOn(
                net.minecraftforge.api.distmarker.Dist.CLIENT,
                () -> HbmRecipeCostBridge::clearCache
            );
        } catch (Throwable ignored) {
        }
    }

    public static boolean isAllowedGun(ResourceLocation id) {
        if (id == null) return false;
        String s = id.toString();
        if (NON_CRAFTABLE_GUN_IDS.contains(s)) return false;
        if (GunDebloatManager.REMOVED_GUN_IDS.contains(s)) return false;
        return TimelessAPI.getCommonGunIndex(id).isPresent();
    }

    public static boolean isAllowedVehicle(ResourceLocation id) {
        if (id == null) return false;
        String s = id.toString();
        if (HIDDEN_SBW_VEHICLES.contains(s)) return false;
        return !findVehicleContainer(s).isEmpty();
    }

    public static List<CatalogEntry> getGuns() {
        List<CatalogEntry> cur = cachedGuns;
        if (cur != null && !cur.isEmpty()) return cur;
        List<CatalogEntry> list = new ArrayList<>();
        try {
            for (Map.Entry<ResourceLocation, CommonGunIndex> e : TimelessAPI.getAllCommonGunIndex()) {
                ResourceLocation id = e.getKey();
                if (id == null) continue;
                String idStr = id.toString();
                if (NON_CRAFTABLE_GUN_IDS.contains(idStr) || GunDebloatManager.REMOVED_GUN_IDS.contains(idStr)) {
                    continue;
                }
                CommonGunIndex idx = e.getValue();
                if (idx == null) continue;
                String rawName = idx.getPojo() != null ? idx.getPojo().getName() : idStr;
                String name = Component.translatable(rawName).getString();
                if (name == null || name.isBlank()) name = idStr;

                String typeRaw = idx.getType() != null ? idx.getType().toLowerCase(Locale.ROOT) : "rifle";
                String category = classifyGunCategory(typeRaw, idStr);
                String[] bc = classifyBlocAndCountry(idStr + " " + name);
                int tier = classifyGunTier(idStr, typeRaw);

                GunData gd = idx.getGunData();
                String caliber = "";
                float dmg = 0f;
                int rpm = 0;
                float speed = 0f;
                float weight = 0f;
                if (gd != null) {
                    if (gd.getAmmoId() != null) {
                        caliber = gd.getAmmoId().getPath().replace('_', ' ').toUpperCase(Locale.ROOT);
                    }
                    BulletData bd = gd.getBulletData();
                    if (bd != null) {
                        dmg = bd.getDamageAmount();
                        speed = bd.getSpeed();
                    }
                    rpm = gd.getRoundsPerMinute();
                    weight = gd.getWeight();
                }

                ItemStack display = GunItemBuilder.create().setId(id).build();
                String s1 = String.format(Locale.ROOT, "Dano: %.1f  |  RPM: %d", dmg, rpm);
                String s2 = String.format(Locale.ROOT, "Vel: %.0f m/s  |  Peso: %.1f kg", speed * 2f, weight);
                String cost = gunCostSummary(tier, category);
                list.add(new CatalogEntry(false, id, name, category, bc[0], bc[1], tier, caliber, s1, s2, cost, display));
            }
            list.sort(Comparator.comparing(a -> a.name.toLowerCase(Locale.ROOT)));
        } catch (Throwable ignored) {
        }
        cachedGuns = list;
        return list;
    }

    public static List<CatalogEntry> getVehicles() {
        List<CatalogEntry> cur = cachedVehicles;
        if (cur != null && !cur.isEmpty()) return cur;
        ensureVehicleMap();
        List<CatalogEntry> list = new ArrayList<>();
        if (vehicleContainerMap != null) {
            for (Map.Entry<String, ItemStack> e : vehicleContainerMap.entrySet()) {
                String idStr = e.getKey();
                ResourceLocation id = ResourceLocation.tryParse(idStr);
                if (id == null) continue;
                ItemStack stack = e.getValue().copy();
                String name = formatVehicleName(id, stack);
                String category = classifyVehicleCategory(idStr);
                String[] bc = classifyBlocAndCountry(idStr + " " + name);
                int tier = classifyVehicleTier(idStr, category);
                String sub = id.getPath().replace('_', ' ');
                String s1 = "Tipo: " + category + "  |  Tier " + tier;
                String s2 = "Bloco: " + bc[0] + "  |  Pa\u00eds: " + bc[1];
                String cost = vehicleCostSummary(tier);
                list.add(new CatalogEntry(true, id, name, category, bc[0], bc[1], tier, sub, s1, s2, cost, stack));
            }
            list.sort(Comparator.comparing(a -> a.name.toLowerCase(Locale.ROOT)));
        }
        cachedVehicles = list;
        return list;
    }

    public static ItemStack findVehicleContainer(String entityId) {
        if (entityId == null || entityId.isEmpty()) return ItemStack.EMPTY;
        ensureVehicleMap();
        if (vehicleContainerMap == null) return ItemStack.EMPTY;
        ItemStack st = vehicleContainerMap.get(entityId);
        return st != null ? st.copy() : ItemStack.EMPTY;
    }

    public static int getVehicleTier(ResourceLocation vehicleId) {
        if (vehicleId == null) return 2;
        String idStr = vehicleId.toString();
        return classifyVehicleTier(idStr, classifyVehicleCategory(idStr));
    }

    public static String getCountryLabel(ResourceLocation id) {
        if (id == null) return "Independente";
        return classifyBlocAndCountry(id.toString())[1];
    }

    private static synchronized void ensureVehicleMap() {
        if (vehicleContainerMap != null && !vehicleContainerMap.isEmpty()) return;
        Map<String, ItemStack> map = new HashMap<>();
        Map<String, String> packCats = new HashMap<>();
        Set<String> seen = new HashSet<>();

        // 1) Native SuperbWarfare vehicle containers
        try {
            Class<?> evtCls = Class.forName("com.atsuishio.superbwarfare.api.event.RegisterContainersEvent");
            Field f = evtCls.getField("CONTAINERS");
            Object val = f.get(null);
            if (val instanceof List<?> rawList) {
                for (Object obj : rawList) {
                    if (!(obj instanceof ItemStack st) || st.isEmpty()) continue;
                    CompoundTag tag = st.getTag();
                    if (tag == null) continue;
                    String entityType = tag.getCompound("BlockEntityTag").getString("EntityType");
                    if (entityType == null || entityType.isEmpty()) continue;
                    if (HIDDEN_SBW_VEHICLES.contains(entityType)) continue;
                    if (seen.add(entityType)) {
                        ItemStack copy = st.copy();
                        copy.setCount(1);
                        map.put(entityType, copy);
                    }
                }
            }
        } catch (Throwable t) {
            LOGGER.warn("Failed to read SuperbWarfare RegisterContainersEvent.CONTAINERS: {}", t.toString());
        }

        // 2) Embedded SteelPact Vehicle Pack (uses BvpCreativeCatalog + BvpVehicleItem, NOT RegisterContainersEvent)
        try {
            Class<?> catCls = Class.forName("com.yourname.berts_vehicle_pack.init.BvpCreativeCatalog");
            Class<?> recCls = Class.forName("com.yourname.berts_vehicle_pack.init.BvpCreativeCatalog$Category");
            Class<?> disCls = Class.forName("com.yourname.berts_vehicle_pack.init.BvpDisabledVehicles");
            Class<?> itemCls = Class.forName("com.yourname.berts_vehicle_pack.item.BvpVehicleItem");

            Method categoriesM = catCls.getMethod("categories");
            Method idM = recCls.getMethod("id");
            Method vehicleIdsM = recCls.getMethod("vehicleIds");
            Method isDisabledM = disCls.getMethod("isDisabled", String.class);
            Method createM = itemCls.getMethod("create", EntityType.class);

            Object rawMap = categoriesM.invoke(null);
            if (rawMap instanceof Map<?, ?> catMap) {
                for (Object catObj : catMap.values()) {
                    if (catObj == null) continue;
                    String catId = String.valueOf(idM.invoke(catObj));
                    Object idsObj = vehicleIdsM.invoke(catObj);
                    if (!(idsObj instanceof List<?> rawIds)) continue;
                    for (Object rawIdObj : rawIds) {
                        if (rawIdObj == null) continue;
                        String rawId = rawIdObj.toString().trim();
                        if (rawId.isEmpty()) continue;
                        if (Boolean.TRUE.equals(isDisabledM.invoke(null, rawId))) continue;

                        ResourceLocation rl = rawId.contains(":")
                            ? ResourceLocation.tryParse(rawId)
                            : new ResourceLocation("berts_vehicle_pack", rawId);
                        if (rl == null || !ForgeRegistries.ENTITY_TYPES.containsKey(rl)) continue;
                        EntityType<?> et = ForgeRegistries.ENTITY_TYPES.getValue(rl);
                        if (et == null) continue;

                        String fullId = rl.toString();
                        if (!seen.add(fullId)) continue;
                        Object stackObj = createM.invoke(null, et);
                        if (stackObj instanceof ItemStack vpStack && !vpStack.isEmpty()) {
                            vpStack.setCount(1);
                            map.put(fullId, vpStack);
                            packCats.put(fullId, catId);
                        }
                    }
                }
            }
        } catch (ClassNotFoundException ignored) {
            // Embedded vehicle pack not present
        } catch (Throwable t) {
            LOGGER.warn("Failed to index embedded SteelPact Vehicle Pack catalog: {}", t.toString());
        }

        vehicleContainerMap = map;
        vehiclePackCategoryMap = packCats;
        LOGGER.info("BlueprintCatalogIndex loaded {} vehicles ({} from embedded vehicle pack).", map.size(), packCats.size());
    }

    private static String formatVehicleName(ResourceLocation id, ItemStack containerStack) {
        String key = "entity." + id.getNamespace() + "." + id.getPath();
        String translated = Component.translatable(key).getString();
        if (translated != null && !translated.equals(key) && !translated.isBlank()) {
            return translated;
        }
        if (containerStack != null && !containerStack.isEmpty()) {
            String hover = containerStack.getHoverName().getString();
            if (hover != null && !hover.isBlank() && !hover.equals(key) && !hover.equalsIgnoreCase("Vehicle")) {
                return hover;
            }
        }
        String fallback = id.getPath().replace("heli_", "").replace('_', ' ').trim();
        return fallback.toUpperCase(Locale.ROOT);
    }

    private static String classifyGunCategory(String type, String idStr) {
        String p = idStr.toLowerCase(Locale.ROOT);
        if (containsAny(p, "javelin", "igla", "stinger", "fim92", "fgm172", "fgm148", "kornet", "konkurs", "rpg", "at4", "m72", "law", "panzer")) {
            return "AT / MANPADS";
        }
        return switch (type) {
            case "pistol" -> "Pistola";
            case "smg" -> "SMG";
            case "shotgun" -> "Escopeta";
            case "mg" -> "LMG / MG";
            case "sniper" -> "DMR / Sniper";
            case "rpg" -> "AT / MANPADS";
            default -> "Fuzil / AR";
        };
    }

    public static int classifyGunTier(String idStr, String type) {
        int spTier = lookupSteelPactTier(false, idStr);
        if (spTier >= 1 && spTier <= 5) return spTier;
        String p = idStr.toLowerCase(Locale.ROOT);
        if (containsAny(p, "javelin", "igla", "stinger", "fim92", "fgm172", "fgm148", "kornet", "konkurs", "metis", "nlaw", "tow", "starstreak")) return 3;
        if (containsAny(p, "awp", "awm", "m82", "barrett", "bfg", "ak50", "m200", "cheytac", "ntw", "ptrs", "ptrd", "dvl", "t5000", "sv98", "ax50", "m95", "vssk", "m107")) return 3;
        if (containsAny(p, "ak12", "ak15", "ak19", "mk18", "mcx", "spear", "mp7", "p90", "vector", "ash12", "ks23", "qbz191", "cz805", "bren2", "acr", "hk416", "hk417", "g28", "sa58", "scar", "mpx", "sig_", "rpk16", "m17", "m18")) return 3;
        if ("pistol".equals(type) || containsAny(p, "mosin", "m9130", "kar98", "k98", "lee", "enfield", "sks", "garand", "m1_", "m1903", "m1911", "tt33", "makarov", "ppsh", "mp40", "sten", "sterling", "thompson", "luger", "p38", "nagant", "tokarev", "m1897", "m870", "toz", "svt", "avt", "mg42", "dp28", "bren", "type99", "arisaka", "mp443", "92g")) return 1;
        return 2;
    }

    private static String classifyVehicleCategory(String idStr) {
        String p = idStr.toLowerCase(Locale.ROOT);
        Map<String, String> packCats = vehiclePackCategoryMap;
        String packCat = packCats != null ? packCats.get(idStr) : null;
        if (packCat != null) {
            switch (packCat) {
                case "helicopters": return "Helic\u00f3ptero";
                case "jets":
                case "prop_aircraft": return "Avi\u00e3o";
                case "watercraft": return "Naval";
                case "stationary": return "Defesa";
                case "light_vehicles":
                    if (containsAny(p, "tunguska", "gepard", "zsu", "shilka", "avenger", "lav_ad", "vads", "strela", "pgz_95", "hq_6", "type_87_spaa", "type_93_sam", "vodnik_aa", "btr_zd", "amx_30_dca", "zu23", "m142_mml")) return "SPAA / AA";
                    if (containsAny(p, "m109", "2s19", "pzh_2000", "himars", "grad", "smerch", "lars", "kooryong", "tos_1a", "scud", "type_63_mlrs", "fh70", "bl_55")) return "Artilharia";
                    return "Carro / Transp.";
                case "ifv_apc":
                    if (containsAny(p, "tunguska", "gepard", "zsu", "shilka", "avenger", "lav_ad", "vads", "strela", "pgz_95", "hq_6", "type_87_spaa", "type_93_sam", "vodnik_aa", "btr_zd", "amx_30_dca", "zu23", "m142_mml")) return "SPAA / AA";
                    return "IFV / APC";
                case "tanks":
                    if (containsAny(p, "tunguska", "gepard", "zsu", "shilka", "avenger", "lav_ad", "vads", "strela", "pgz_95", "hq_6", "type_87_spaa", "type_93_sam", "vodnik_aa", "btr_zd", "amx_30_dca", "zu23", "m142_mml")) return "SPAA / AA";
                    if (containsAny(p, "m109", "2s19", "pzh_2000", "himars", "grad", "smerch", "lars", "kooryong", "tos_1a", "scud", "type_63_mlrs", "fh70", "bl_55")) return "Artilharia";
                    return "Tanque / MBT";
                default: break;
            }
        }
        if (containsAny(p, "heli_", "ah_1", "ah_6", "ah_64", "apache", "uh_1", "uh_60", "ch_47", "ch_53", "mi_4", "mi_6", "mi_8", "mi_17", "mi_24", "mi_26", "mi_28", "mi_35", "ka_27", "ka_29", "ka_31", "ka_50", "ka_52", "ka_60", "z_8", "z_9", "z_10", "z_11", "z_19", "z_20", "nh90", "oh_1", "as350", "ec135", "aw101", "bo_105", "sa_330", "sa_342", "wildcat", "lch", "tiger_", "cv_22", "rah_66", "mh_53", "mh_60", "md_500")) return "Helic\u00f3ptero";
        if (containsAny(p, "f_14", "f_15", "f_16", "f_18", "f_22", "f_35", "f_4", "f_5", "f_8", "f_10", "f_11", "f2h", "f3h", "f8f", "f9f", "fa_18", "a_10", "a_4", "a_7", "harrier", "tornado", "typhoon", "rafale", "gripen", "mirage", "su_9", "su_15", "su_17", "su_22", "su_24", "su_25", "su_27", "su_30", "su_33", "su_34", "su_35", "su_37", "su_39", "su_57", "mig_", "j_2", "j_5", "j_7", "j_8", "j_10", "j_11", "j_15", "j_16", "j_20", "jh_7", "fc_1", "fc_31", "q_5", "h_6", "h_20", "hy_6", "tu_", "il_", "an_12", "yak_", "b_1", "b_21", "b_47", "b_52", "c_130", "ac_130", "ea_", "alpha_jet", "hawk", "l_39", "buccaneer", "vulcan", "ju_87", "p_51", "spitfire", "me_262", "ho_229", "meteor", "sabre", "saab", "kfir", "g_91", "md_11", "757", "f_ck_1", "y_8")) return "Avi\u00e3o";
        if (containsAny(p, "essex", "kiev", "lcac", "dv15", "rhib", "boat")) return "Naval";
        if (containsAny(p, "tunguska", "gepard", "zsu", "shilka", "avenger", "lav_ad", "vads", "strela", "pgz_95", "hq_6", "type_87_spaa", "type_93_sam", "vodnik_aa", "btr_zd", "amx_30_dca", "zu23", "m142_mml")) return "SPAA / AA";
        if (containsAny(p, "m109", "2s19", "pzh_2000", "himars", "grad", "smerch", "lars", "kooryong", "tos_1a", "scud", "type_63_mlrs", "fh70", "bl_55")) return "Artilharia";
        if (containsAny(p, "tripod", "ags_30", "kord", "nsv", "dshk", "spg9", "milan_tripod", "tow_tripod")) return "Defesa";
        if (containsAny(p, "truck", "humvee", "hmmwv", "jltv", "uaz", "ural", "kamaz", "toyota", "m35", "gbc_8kt", "cougar", "wolf", "csk131", "tigr")) return "Carro / Transp.";
        if (containsAny(p, "bmp", "bmd", "btr", "bradley", "puma", "lynx", "boxer", "stryker", "lav_", "cv90", "marder", "warrior", "vbci", "zbd", "zsl", "zfb", "wz_501", "brdm", "mt_lb", "aav7", "m113", "fennek", "fox", "bumerang", "namer", "boragh", "amx_13", "anders", "qn_506")) return "IFV / APC";
        return "Tanque / MBT";
    }

    private static int classifyVehicleTier(String idStr, String cat) {
        int spTier = lookupSteelPactTier(true, idStr);
        if (spTier >= 1 && spTier <= 5) return spTier;
        String p = idStr.toLowerCase(Locale.ROOT);
        if ("Helic\u00f3ptero".equals(cat) || "Avi\u00e3o".equals(cat)) return 4;
        if (containsAny(p, "m1a", "m_1a", "abrams", "t_90", "t90", "t_80u", "t80u", "t80bvm", "t_14", "t14", "t15", "leopard_2", "leo2a6", "challenger", "leclerc", "merkava_mk4", "k2a1", "k1a1", "type_10", "type_90", "ztz_99", "ztz99", "vt_4", "vt5", "altay", "kf51", "bradley", "bmp2m", "bmp3m", "bmd_3", "bmd_4", "bmpt", "puma", "cv90", "boxer", "namer", "tunguska", "avenger", "lav_ad", "himars", "2s19", "pzh_2000", "qn_506", "bumerang")) return 3;
        if ("Carro / Transp.".equals(cat) || "Naval".equals(cat) || "Defesa".equals(cat) || containsAny(p, "m113", "brdm", "btr_60", "mortar", "type_63")) return 1;
        return 2;
    }

    private static String[] classifyBlocAndCountry(String raw) {
        String p = raw.toLowerCase(Locale.ROOT);
        if (containsAny(p, "ztz", "zbd", "zbl", "ztl", "zsl", "zfb", "ztd", "vt_4", "vt5", "pgz", "hq_6", "qbz", "qjz", "qn_506", "wz_", "type56", "type_56", "type_63", "type81", "type_81", "type99", "z_10", "z_19", "z_20", "z_11", "z_9", "z_8", "j_10", "j_11", "j_15", "j_16", "j_20", "jh_7", "fc_1", "fc_31", "q_5", "h_6", "h_20", "y_8", "ptz_89", "hj_8")) {
            return new String[]{"China / \u00c1sia", "China"};
        }
        if (containsAny(p, "type_10", "type_90", "type_89", "type_87", "type_16", "type_93", "oh_1", "type20")) {
            return new String[]{"OTAN / Ocidente", "Jap\u00e3o"};
        }
        if (containsAny(p, "k1a", "k2a", "k136", "cheonma", "k2_")) {
            return new String[]{"OTAN / Ocidente", "Coreia do Sul"};
        }
        if (containsAny(p, "ak", "rpk", "pkm", "pkp", "svd", "vss", "val", "groza", "pp19", "saiga", "vpo", "mosin", "m9130", "sks", "tt33", "makarov", "mp443", "sv98", "dvl", "t5000", "ash12", "ks23", "igla", "rpg", "kornet", "konkurs", "bmp", "bmd", "btr", "brdm", "t55", "t_55", "t62", "t_62", "t64", "t_64", "t72", "t_72", "t80", "t_80", "t90", "t_90", "t14", "t15", "bmpt", "2s19", "2s25", "tunguska", "shilka", "zsu", "pt76", "mt_lb", "tigr", "ural", "kamaz", "uaz", "bm_21", "bm_30", "tos_1a", "scud", "strela", "mi_", "ka_", "su_", "mig_", "tu_", "il_", "an_12", "yak_", "bumerang", "kiev")) {
            return new String[]{"Oriental / RU", "R\u00fassia / URSS"};
        }
        if (containsAny(p, "leopard", "leo2", "marder", "puma", "lynx", "boxer", "fennek", "gepard", "pzh_2000", "begleit", "lars", "hk416", "hk417", "g36", "g28", "g3", "mp5", "mp7", "ump", "mg3", "mg42", "kar98", "k98", "luger", "p38", "bo_105", "tiger_uht", "kf51")) {
            return new String[]{"OTAN / Ocidente", "Alemanha"};
        }
        if (containsAny(p, "challenger", "warrior", "fox", "scorpion", "spitfire", "harrier", "vulcan", "buccaneer", "hawk", "wildcat", "l85", "awp", "awm", "sten", "bren", "enfield", "apache_ah1")) {
            return new String[]{"OTAN / Ocidente", "Reino Unido"};
        }
        if (containsAny(p, "leclerc", "amx_", "vbci", "famas", "mirage", "rafale", "sa_330", "sa_342", "as350", "tiger_hac", "milan", "vbl")) {
            return new String[]{"OTAN / Ocidente", "Fran\u00e7a"};
        }
        if (containsAny(p, "merkava", "namer", "tiran", "ti_67", "kfir", "galil", "uz", "negev", "deagle", "tavor")) {
            return new String[]{"Independente", "Israel"};
        }
        if (containsAny(p, "strv", "cv90", "saab", "gripen", "viggen", "draken", "at4", "ak5")) {
            return new String[]{"OTAN / Ocidente", "Su\u00e9cia"};
        }
        if (containsAny(p, "m1a", "m_1a", "abrams", "bradley", "stryker", "lav_", "m113", "m109", "m142", "himars", "m163", "avenger", "m48", "m551", "m60", "m8_ags", "m901", "humvee", "hmmwv", "jltv", "m1114", "m1116", "m35", "cougar", "aav7", "f_14", "f_15", "f_16", "f_18", "f_22", "f_35", "f_4", "f_5", "a_10", "b_1", "b_21", "b_47", "b_52", "c_130", "ac_130", "ah_1", "ah_6", "ah_64", "uh_1", "uh_60", "mh_53", "mh_60", "ch_53", "rah_66", "cv_22", "m4", "m16", "mk18", "m249", "m240", "m60", "m82", "barrett", "sr25", "m110", "mk14", "m1911", "m870", "javelin", "stinger", "fim92", "fgm172", "tow", "essex")) {
            return new String[]{"OTAN / Ocidente", "EUA"};
        }
        return new String[]{"Independente", "Multinacional"};
    }

    private static String gunCostSummary(int tier, String category) {
        if ("AT / MANPADS".equals(category)) {
            return tier >= 3
                ? "16 Ti  •  12 Polím.  •  4 Circ.Av.  •  2 Ctrl."
                : "14 Aço  •  4 Tung.  •  4 Polím.  •  1 Circ.An.";
        }
        return switch (tier) {
            case 1 -> "6–8 Aço  •  2 Cobre  (Barato / T1)";
            case 3 -> "14 Aço  •  8 Ti  •  10 Polím.  •  2 Circ.Bás.";
            default -> "10–16 Aço  •  4–6 Polím.  •  2 Cobre";
        };
    }

    private static String vehicleCostSummary(int tier) {
        return switch (tier) {
            case 1 -> "48 Aço  •  16 Al  •  12 Polím.  •  1 Motor";
            case 3 -> "192 Aço  •  48 Ti  •  24 Tung.  •  6 Circ.Av.";
            case 4 -> "128 Al  •  64 Ti  •  48 Polím.  •  4 Ctrl.Av.";
            default -> "128 Aço  •  32 Al  •  24 Polím.  •  4 Circ.Bás.";
        };
    }

    private static boolean containsAny(String s, String... tokens) {
        for (String t : tokens) {
            if (s.contains(t)) return true;
        }
        return false;
    }
}
