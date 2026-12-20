package dev.steelpact.tweaks;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.fml.loading.FMLPaths;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * Runtime visibility filter for debloated/duplicate/junk attachments.
 *
 * IMPORTANT: Backing models remain registered in TaCZ's ATTACHMENT_INDEX so
 * HostAttachmentVariantManager can swap to them seamlessly and existing world
 * saves with legacy attachment NBT never break.
 */
public final class AttachmentDebloatManager {
    private static final Logger LOGGER = LoggerFactory.getLogger(AttachmentDebloatManager.class);
    private static final String RESOURCE_PATH = "/assets/steelpact_tweaks/steelpact_hidden_attachments.json";
    private static final String CONFIG_NAME = "steelpact_hidden_attachments.json";

    private static volatile Set<String> hiddenIds = null;

    private AttachmentDebloatManager() {
    }

    public static Set<String> getHiddenIds() {
        Set<String> cur = hiddenIds;
        if (cur == null) {
            synchronized (AttachmentDebloatManager.class) {
                cur = hiddenIds;
                if (cur == null) {
                    cur = load();
                    hiddenIds = cur;
                }
            }
        }
        return cur;
    }

    public static void reload() {
        synchronized (AttachmentDebloatManager.class) {
            hiddenIds = load();
        }
    }

    public static boolean isHiddenAttachment(ResourceLocation id) {
        return id != null && getHiddenIds().contains(id.toString());
    }

    private static Set<String> load() {
        Set<String> ids = new HashSet<>();
        // 1. Load bundled list
        try (InputStream is = AttachmentDebloatManager.class.getResourceAsStream(RESOURCE_PATH)) {
            if (is != null) {
                parseInto(new InputStreamReader(is, StandardCharsets.UTF_8), ids);
            }
        } catch (Throwable t) {
            LOGGER.warn("[SteelPact Tweaks] Failed to load bundled hidden attachments list", t);
        }
        // 2. Optional config override (additive)
        try {
            Path cfg = FMLPaths.CONFIGDIR.get().resolve(CONFIG_NAME);
            if (Files.exists(cfg)) {
                try (var reader = Files.newBufferedReader(cfg, StandardCharsets.UTF_8)) {
                    parseInto(reader, ids);
                }
            }
        } catch (Throwable t) {
            LOGGER.warn("[SteelPact Tweaks] Failed to load config override {}", CONFIG_NAME, t);
        }
        LOGGER.info("[SteelPact Tweaks] Loaded {} hidden/debloated attachment IDs", ids.size());
        return Collections.unmodifiableSet(ids);
    }

    private static void parseInto(java.io.Reader reader, Set<String> out) {
        JsonElement root = JsonParser.parseReader(reader);
        if (root != null && root.isJsonArray()) {
            JsonArray arr = root.getAsJsonArray();
            for (JsonElement el : arr) {
                if (el != null && el.isJsonPrimitive()) {
                    String s = el.getAsString().trim();
                    if (!s.isEmpty()) out.add(s);
                }
            }
        }
    }
}
