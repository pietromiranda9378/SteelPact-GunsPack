package dev.steelpact.tweaks.ammo;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.steelpact.tweaks.SteelPactTweaksMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Data-driven registry for all curated SteelPact vehicle ammunition items generated from
 * active SuperbWarfare / VehiclePack vehicles and TAP Ganesha assets.
 */
public final class AmmoCatalogRegistry {
    private static final Logger LOG = LoggerFactory.getLogger("SteelPactAmmo");
    public static final DeferredRegister<Item> ITEMS =
        DeferredRegister.create(ForgeRegistries.ITEMS, SteelPactTweaksMod.MOD_ID);
    public static final DeferredRegister<CreativeModeTab> TABS =
        DeferredRegister.create(Registries.CREATIVE_MODE_TAB, SteelPactTweaksMod.MOD_ID);

    private static final Map<String, AmmoEntry> BY_ID = new LinkedHashMap<>();
    private static final Map<String, AmmoEntry> BY_REGISTRY_ID = new LinkedHashMap<>();
    private static final Map<String, RegistryObject<VehicleAmmoItem>> REGISTERED = new LinkedHashMap<>();
    private static final Map<String, String> REMAP_ROUND = new LinkedHashMap<>();
    private static final Map<String, String> REMAP_STORE = new LinkedHashMap<>();
    private static boolean loaded = false;

    public static final RegistryObject<CreativeModeTab> VEHICLE_AMMO_TAB =
        TABS.register("vehicle_ammo", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.steelpact_tweaks.vehicle_ammo"))
            .icon(() -> {
                RegistryObject<VehicleAmmoItem> icon = REGISTERED.get("3bm60_125mm");
                if (icon == null && !REGISTERED.isEmpty()) {
                    icon = REGISTERED.values().iterator().next();
                }
                return icon != null ? new ItemStack(icon.get()) : ItemStack.EMPTY;
            })
            .displayItems((params, output) -> {
                for (RegistryObject<VehicleAmmoItem> ro : REGISTERED.values()) {
                    output.accept(ro.get());
                }
            })
            .build());

    private AmmoCatalogRegistry() {}

    public static void ensureLoadedAndRegister(IEventBus modBus) {
        if (!loaded) {
            loadCatalog();
        }
        ITEMS.register(modBus);
        TABS.register(modBus);
    }

    private static void loadCatalog() {
        loaded = true;
        try (InputStream is = AmmoCatalogRegistry.class.getResourceAsStream("/data/steelpact_tweaks/ammo/ammo_registry.json")) {
            if (is == null) {
                LOG.error("Missing /data/steelpact_tweaks/ammo/ammo_registry.json!");
                return;
            }
            JsonObject root = new Gson().fromJson(new InputStreamReader(is, StandardCharsets.UTF_8), JsonObject.class);
            JsonArray arr = root.getAsJsonArray("items");
            if (arr != null) {
                for (JsonElement el : arr) {
                    if (!el.isJsonObject()) continue;
                    AmmoEntry entry = AmmoEntry.fromJson(el.getAsJsonObject());
                    BY_ID.put(entry.id, entry);
                    BY_REGISTRY_ID.put(entry.registryId, entry);
                    String path = "ammo_" + entry.id;
                    RegistryObject<VehicleAmmoItem> ro = ITEMS.register(path, () -> new VehicleAmmoItem(entry));
                    REGISTERED.put(entry.id, ro);
                }
            }
            if (root.has("remapRound") && root.get("remapRound").isJsonObject()) {
                for (Map.Entry<String, JsonElement> e : root.getAsJsonObject("remapRound").entrySet()) {
                    if (e.getValue().isJsonPrimitive()) {
                        REMAP_ROUND.put(e.getKey().toLowerCase(Locale.ROOT), e.getValue().getAsString());
                    }
                }
            }
            if (root.has("remapStore") && root.get("remapStore").isJsonObject()) {
                for (Map.Entry<String, JsonElement> e : root.getAsJsonObject("remapStore").entrySet()) {
                    if (e.getValue().isJsonPrimitive()) {
                        REMAP_STORE.put(e.getKey().toLowerCase(Locale.ROOT), e.getValue().getAsString());
                    }
                }
            }
            LOG.info("Registered {} specific vehicle ammo items ({} round remaps, {} store remaps).",
                BY_ID.size(), REMAP_ROUND.size(), REMAP_STORE.size());
        } catch (Exception e) {
            LOG.error("Failed loading ammo_registry.json", e);
        }
    }

    public static Map<String, AmmoEntry> allByRegistryId() {
        return Collections.unmodifiableMap(BY_REGISTRY_ID);
    }

    public static AmmoEntry byRegistryId(String regId) {
        return regId == null ? null : BY_REGISTRY_ID.get(regId);
    }

    public static AmmoEntry byItem(Item item) {
        if (item instanceof VehicleAmmoItem vai) return vai.getEntry();
        ResourceLocation key = ForgeRegistries.ITEMS.getKey(item);
        return key == null ? null : BY_REGISTRY_ID.get(key.toString());
    }

    public static AmmoEntry resolveByRoundId(String roundId) {
        if (roundId == null || roundId.isEmpty()) return null;
        String clean = roundId.toLowerCase(Locale.ROOT);
        int colon = clean.indexOf(':');
        if (colon >= 0) clean = clean.substring(colon + 1);
        String mapped = REMAP_ROUND.get(clean);
        if (mapped != null) return BY_REGISTRY_ID.get(mapped);
        // Substring fallback matching known ammo IDs
        for (Map.Entry<String, AmmoEntry> e : BY_ID.entrySet()) {
            String token = e.getKey().split("_")[0];
            if (token.length() >= 4 && clean.contains(token)) {
                return e.getValue();
            }
        }
        return null;
    }

    public static double lookupPressureCoeff(String roundOrClass) {
        AmmoEntry e = resolveByRoundId(roundOrClass);
        return e != null ? e.pressureCoeff : 0.0;
    }

    public static String remapRound(String roundId) {
        if (roundId == null) return null;
        String clean = roundId.toLowerCase(Locale.ROOT);
        int colon = clean.indexOf(':');
        if (colon >= 0) clean = clean.substring(colon + 1);
        return REMAP_ROUND.get(clean);
    }

    public static String remapStore(String storeId) {
        if (storeId == null) return null;
        return REMAP_STORE.get(storeId.toLowerCase(Locale.ROOT));
    }

    public static final class AmmoEntry {
        public final String id;
        public final String registryId;
        public final String label;
        public final String category;
        public final String shellType;
        public final double caliberMm;
        public final int tier;
        public final boolean du;
        public final boolean tandem;
        public final boolean guided;
        public final String seeker;
        public final double penMm;
        public final Double pen1000Mm;
        public final double[] penCurveDist;
        public final double[] penCurveMm;
        public final double ricochet50Deg;
        public final int directDamage;
        public final int hullDamage;
        public final int moduleDamage;
        public final int blastDamage;
        public final double blastRadius;
        public final double pressureCoeff;
        public final int velocityMs;
        public final String velocityNote;
        public final double tntKg;
        public final int massKg;
        public final Integer minRangeM;
        public final Integer maxRangeM;
        public final int loadAmount;
        public final int maxStack;
        public final int costIndex;
        public final List<String> platforms;

        private AmmoEntry(String id, String registryId, String label, String category, String shellType,
                          double caliberMm, int tier, boolean du, boolean tandem, boolean guided, String seeker,
                          double penMm, Double pen1000Mm, double[] penCurveDist, double[] penCurveMm, double ricochet50Deg,
                          int directDamage, int hullDamage, int moduleDamage, int blastDamage, double blastRadius,
                          double pressureCoeff, int velocityMs, String velocityNote, double tntKg, int massKg,
                          Integer minRangeM, Integer maxRangeM, int loadAmount, int maxStack, int costIndex,
                          List<String> platforms) {
            this.id = id;
            this.registryId = registryId;
            this.label = label;
            this.category = category;
            this.shellType = shellType;
            this.caliberMm = caliberMm;
            this.tier = tier;
            this.du = du;
            this.tandem = tandem;
            this.guided = guided;
            this.seeker = seeker;
            this.penMm = penMm;
            this.pen1000Mm = pen1000Mm;
            this.penCurveDist = penCurveDist;
            this.penCurveMm = penCurveMm;
            this.ricochet50Deg = ricochet50Deg;
            this.directDamage = directDamage;
            this.hullDamage = hullDamage;
            this.moduleDamage = moduleDamage;
            this.blastDamage = blastDamage;
            this.blastRadius = blastRadius;
            this.pressureCoeff = pressureCoeff;
            this.velocityMs = velocityMs;
            this.velocityNote = velocityNote;
            this.tntKg = tntKg;
            this.massKg = massKg;
            this.minRangeM = minRangeM;
            this.maxRangeM = maxRangeM;
            this.loadAmount = loadAmount;
            this.maxStack = maxStack;
            this.costIndex = costIndex;
            this.platforms = platforms;
        }

        static AmmoEntry fromJson(JsonObject o) {
            double[] dists = null, pens = null;
            if (o.has("penCurve") && o.get("penCurve").isJsonObject()) {
                JsonObject pc = o.getAsJsonObject("penCurve");
                if (pc.has("DistancesMetres") && pc.has("PenetrationMm")) {
                    JsonArray da = pc.getAsJsonArray("DistancesMetres");
                    JsonArray pa = pc.getAsJsonArray("PenetrationMm");
                    int n = Math.min(da.size(), pa.size());
                    dists = new double[n];
                    pens = new double[n];
                    for (int i = 0; i < n; i++) {
                        dists[i] = da.get(i).getAsDouble();
                        pens[i] = pa.get(i).getAsDouble();
                    }
                }
            }
            double ric50 = 0.0;
            if (o.has("ricochetCurve") && o.get("ricochetCurve").isJsonObject()) {
                JsonObject rc = o.getAsJsonObject("ricochetCurve");
                if (rc.has("IncidenceAnglesDegrees") && rc.has("Probability")) {
                    JsonArray aa = rc.getAsJsonArray("IncidenceAnglesDegrees");
                    JsonArray pr = rc.getAsJsonArray("Probability");
                    for (int i = 0; i < Math.min(aa.size(), pr.size()); i++) {
                        if (pr.get(i).getAsDouble() >= 0.5) {
                            ric50 = aa.get(i).getAsDouble();
                            break;
                        }
                    }
                }
            }
            List<String> plats = new ArrayList<>();
            if (o.has("platforms") && o.get("platforms").isJsonArray()) {
                for (JsonElement pe : o.getAsJsonArray("platforms")) plats.add(pe.getAsString());
            }
            return new AmmoEntry(
                str(o, "id", ""),
                str(o, "registryId", ""),
                str(o, "label", ""),
                str(o, "category", "TANK_SHELL"),
                str(o, "shellType", "AP"),
                dbl(o, "caliberMm", 0.0),
                num(o, "tier", 0),
                bool(o, "du"),
                bool(o, "tandem"),
                bool(o, "guided"),
                strOrNull(o, "seeker"),
                dbl(o, "penMm", 0.0),
                optDbl(o, "pen1000Mm"),
                dists, pens, ric50,
                num(o, "directDamage", 0),
                num(o, "hullDamage", 0),
                num(o, "moduleDamage", 0),
                num(o, "blastDamage", 0),
                dbl(o, "blastRadius", 0.0),
                dbl(o, "pressureCoeff", 0.0),
                num(o, "velocityMs", 0),
                strOrNull(o, "velocityNote"),
                dbl(o, "tntKg", 0.0),
                num(o, "massKg", 0),
                optInt(o, "minRangeM"),
                optInt(o, "maxRangeM"),
                Math.max(1, num(o, "loadAmount", 1)),
                Math.max(1, Math.min(64, num(o, "maxStack", 16))),
                num(o, "costIndex", 0),
                Collections.unmodifiableList(plats)
            );
        }

        private static String str(JsonObject o, String k, String d) {
            return o.has(k) && o.get(k).isJsonPrimitive() ? o.get(k).getAsString() : d;
        }
        private static String strOrNull(JsonObject o, String k) {
            return o.has(k) && !o.get(k).isJsonNull() && o.get(k).isJsonPrimitive() ? o.get(k).getAsString() : null;
        }
        private static double dbl(JsonObject o, String k, double d) {
            return o.has(k) && !o.get(k).isJsonNull() ? o.get(k).getAsDouble() : d;
        }
        private static Double optDbl(JsonObject o, String k) {
            return o.has(k) && !o.get(k).isJsonNull() ? o.get(k).getAsDouble() : null;
        }
        private static int num(JsonObject o, String k, int d) {
            return o.has(k) && !o.get(k).isJsonNull() ? o.get(k).getAsInt() : d;
        }
        private static Integer optInt(JsonObject o, String k) {
            return o.has(k) && !o.get(k).isJsonNull() ? o.get(k).getAsInt() : null;
        }
        private static boolean bool(JsonObject o, String k) {
            return o.has(k) && !o.get(k).isJsonNull() && o.get(k).getAsBoolean();
        }
    }
}
