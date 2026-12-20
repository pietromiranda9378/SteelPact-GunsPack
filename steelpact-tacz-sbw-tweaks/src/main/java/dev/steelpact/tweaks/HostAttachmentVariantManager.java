package dev.steelpact.tweaks;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.resource.index.CommonGunIndex;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fml.loading.FMLPaths;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Automatic per-host-gun polymorphic attachment remapping ("1 item -> best compatible model per gun").
 *
 * When a canonical attachment (e.g., eft:pso1, eft:okp7dt, murasamet:scope_mosin_pu,
 * tacz:scope_retro_2x, huinuo:pk06) is mounted on a host gun whose geometry/scope_pos requires
 * another duplicate's model/zoom/ocular, client rendering, ADS camera, zoom/FOV, sensitivity,
 * and TACZOP PiP seamlessly resolve the backing attachment's ClientAttachmentIndex.
 */
public final class HostAttachmentVariantManager {
    private static final Logger LOGGER = LoggerFactory.getLogger(HostAttachmentVariantManager.class);
    private static final String RESOURCE_PATH = "/assets/steelpact_tweaks/steelpact_host_variants.json";
    private static final String CONFIG_NAME = "steelpact_host_variants.json";

    public record VariantTarget(ResourceLocation renderId, float[] offset) {
    }

    private record Rule(String gunTypeFilter, String attachmentId, VariantTarget target, Set<String> excludeGuns) {
        boolean matches(String gunIdStr, String gunType, String attIdStr) {
            if (!attachmentId.equals(attIdStr)) return false;
            if (excludeGuns.contains(gunIdStr)) return false;
            if ("*".equals(gunTypeFilter)) return true;
            if ("not_pistol".equals(gunTypeFilter)) return !"pistol".equals(gunType);
            return gunTypeFilter.equals(gunType);
        }
    }

    private static volatile Map<String, Map<String, VariantTarget>> perGun = null;
    private static volatile List<Rule> rules = null;
    private static final Map<ResourceLocation, String> GUN_TYPE_CACHE = new ConcurrentHashMap<>();

    private static final ThreadLocal<Deque<ResourceLocation>> HOST_STACK = ThreadLocal.withInitial(ArrayDeque::new);
    private static final ThreadLocal<Boolean> RESOLVING = ThreadLocal.withInitial(() -> Boolean.FALSE);

    private HostAttachmentVariantManager() {
    }

    private static void ensureLoaded() {
        if (perGun != null && rules != null) return;
        synchronized (HostAttachmentVariantManager.class) {
            if (perGun != null && rules != null) return;
            Map<String, Map<String, VariantTarget>> gunMap = new HashMap<>();
            List<Rule> ruleList = new ArrayList<>();
            // 1. Bundled defaults
            try (InputStream is = HostAttachmentVariantManager.class.getResourceAsStream(RESOURCE_PATH)) {
                if (is != null) {
                    parseInto(new InputStreamReader(is, StandardCharsets.UTF_8), gunMap, ruleList);
                }
            } catch (Throwable t) {
                LOGGER.warn("[SteelPact Tweaks] Failed to load bundled host variants", t);
            }
            // 2. Optional config override (merges/overrides per gun)
            try {
                Path cfg = FMLPaths.CONFIGDIR.get().resolve(CONFIG_NAME);
                if (Files.exists(cfg)) {
                    try (Reader r = Files.newBufferedReader(cfg, StandardCharsets.UTF_8)) {
                        parseInto(r, gunMap, ruleList);
                    }
                }
            } catch (Throwable t) {
                LOGGER.warn("[SteelPact Tweaks] Failed to load config override {}", CONFIG_NAME, t);
            }
            perGun = Collections.unmodifiableMap(gunMap);
            rules = Collections.unmodifiableList(ruleList);
            LOGGER.info("[SteelPact Tweaks] Loaded {} host-variant gun overrides and {} rules", perGun.size(), rules.size());
        }
    }

    public static void reload() {
        synchronized (HostAttachmentVariantManager.class) {
            perGun = null;
            rules = null;
            GUN_TYPE_CACHE.clear();
            ensureLoaded();
        }
    }

    public static void pushHostGun(ItemStack gunStack) {
        if (gunStack == null || gunStack.isEmpty()) {
            HOST_STACK.get().push(NO_GUN);
            return;
        }
        IGun iGun = IGun.getIGunOrNull(gunStack);
        ResourceLocation gunId = iGun != null ? iGun.getGunId(gunStack) : null;
        HOST_STACK.get().push(gunId != null ? gunId : NO_GUN);
    }

    public static void pushHostGun(ResourceLocation gunId) {
        HOST_STACK.get().push(gunId != null ? gunId : NO_GUN);
    }

    public static void popHostGun() {
        Deque<ResourceLocation> stack = HOST_STACK.get();
        if (!stack.isEmpty()) {
            stack.pop();
        }
    }

    private static final ResourceLocation NO_GUN = new ResourceLocation("steelpact_tweaks", "none");

    public static ResourceLocation currentHostGun() {
        Deque<ResourceLocation> stack = HOST_STACK.get();
        if (stack.isEmpty()) return null;
        ResourceLocation top = stack.peek();
        return top == NO_GUN ? null : top;
    }

    public static boolean isResolving() {
        return Boolean.TRUE.equals(RESOLVING.get());
    }

    public static void setResolving(boolean value) {
        RESOLVING.set(value);
    }

    public static VariantTarget resolveTarget(ResourceLocation hostGun, ResourceLocation attachmentId) {
        if (hostGun == null || attachmentId == null) return null;
        ensureLoaded();
        String hostStr = hostGun.toString();
        String attStr = attachmentId.toString();

        Map<String, VariantTarget> exact = perGun.get(hostStr);
        if (exact != null) {
            VariantTarget vt = exact.get(attStr);
            if (vt != null) return vt;
        }

        if (!rules.isEmpty()) {
            String gunType = lookupGunType(hostGun);
            for (Rule r : rules) {
                if (r.matches(hostStr, gunType, attStr)) {
                    return r.target();
                }
            }
        }
        return null;
    }

    public static ResourceLocation resolveId(ResourceLocation hostGun, ResourceLocation attachmentId) {
        VariantTarget vt = resolveTarget(hostGun, attachmentId);
        return vt != null ? vt.renderId() : attachmentId;
    }

    public static float[] resolveOffset(ResourceLocation hostGun, ResourceLocation attachmentId) {
        VariantTarget vt = resolveTarget(hostGun, attachmentId);
        return vt != null ? vt.offset() : null;
    }

    private static String lookupGunType(ResourceLocation gunId) {
        String cached = GUN_TYPE_CACHE.get(gunId);
        if (cached != null) return cached;
        try {
            Optional<CommonGunIndex> opt = TimelessAPI.getCommonGunIndex(gunId);
            if (opt.isPresent() && opt.get().getType() != null) {
                String t = opt.get().getType();
                GUN_TYPE_CACHE.put(gunId, t);
                return t;
            }
        } catch (Throwable ignored) {
        }
        return "";
    }

    private static void parseInto(Reader reader, Map<String, Map<String, VariantTarget>> gunMap, List<Rule> ruleList) {
        JsonElement rootEl = JsonParser.parseReader(reader);
        if (rootEl == null || !rootEl.isJsonObject()) return;
        JsonObject root = rootEl.getAsJsonObject();

        if (root.has("guns") && root.get("guns").isJsonObject()) {
            JsonObject gunsObj = root.getAsJsonObject("guns");
            for (Map.Entry<String, JsonElement> ge : gunsObj.entrySet()) {
                if (!ge.getValue().isJsonObject()) continue;
                Map<String, VariantTarget> m = gunMap.computeIfAbsent(ge.getKey(), k -> new HashMap<>());
                for (Map.Entry<String, JsonElement> ae : ge.getValue().getAsJsonObject().entrySet()) {
                    VariantTarget vt = parseTarget(ae.getValue());
                    if (vt != null) m.put(ae.getKey(), vt);
                }
            }
        }

        if (root.has("rules") && root.get("rules").isJsonArray()) {
            JsonArray arr = root.getAsJsonArray("rules");
            for (JsonElement el : arr) {
                if (!el.isJsonObject()) continue;
                JsonObject ro = el.getAsJsonObject();
                String gtf = ro.has("gun_type") ? ro.get("gun_type").getAsString() : "*";
                String att = ro.has("attachment") ? ro.get("attachment").getAsString() : "";
                VariantTarget vt = parseTarget(ro);
                if (att.isEmpty() || vt == null) continue;
                Set<String> excludes = new HashSet<>();
                if (ro.has("exclude_guns") && ro.get("exclude_guns").isJsonArray()) {
                    for (JsonElement ex : ro.getAsJsonArray("exclude_guns")) {
                        excludes.add(ex.getAsString());
                    }
                }
                ruleList.add(new Rule(gtf, att, vt, Collections.unmodifiableSet(excludes)));
            }
        }
    }

    private static VariantTarget parseTarget(JsonElement el) {
        if (el == null || !el.isJsonObject()) return null;
        JsonObject o = el.getAsJsonObject();
        if (!o.has("render")) return null;
        ResourceLocation rl = ResourceLocation.tryParse(o.get("render").getAsString());
        if (rl == null) return null;
        float[] offset = null;
        if (o.has("offset") && o.get("offset").isJsonArray()) {
            JsonArray arr = o.getAsJsonArray("offset");
            if (arr.size() == 3) {
                float ox = arr.get(0).getAsFloat();
                float oy = arr.get(1).getAsFloat();
                float oz = arr.get(2).getAsFloat();
                if (ox != 0f || oy != 0f || oz != 0f) {
                    offset = new float[]{ox, oy, oz};
                }
            }
        }
        return new VariantTarget(rl, offset);
    }
}
