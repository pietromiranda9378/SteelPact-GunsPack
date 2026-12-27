package dev.steelpact.tweaks;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fml.loading.FMLPaths;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Installs curated SteelPact default configuration files (flat + subdirectories)
 * and curated options.txt defaults (including keybinds).
 *
 * Uses a version marker (config/.steelpact_defaults_version) on clients so that
 * existing installs receive the updated defaults ONCE (with backups), and all
 * subsequent player edits are preserved. Dedicated servers remain strictly non-forced.
 */
public final class DefaultConfigInstaller {
    private static final Logger LOGGER = LoggerFactory.getLogger(DefaultConfigInstaller.class);
    private static final String DEFAULTS_VERSION = "2";
    private static final String MARKER_FILE = ".steelpact_defaults_version";
    private static final String BACKUP_DIR = ".steelpact_backup_v1";
    private static final String CONFIG_BASE = "/assets/steelpact_tweaks/default_configs/";
    private static final String MANIFEST_PATH = CONFIG_BASE + "MANIFEST.txt";
    private static final String DEFAULT_OPTIONS_PATH = "/assets/steelpact_tweaks/default_options.txt";

    private static final Set<String> SERVER_ONLY_CONFIGS = Set.of(
        "vss-server-config.json",
        "hbmConfig/hbmServer.json",
        "chunky/config.json"
    );

    private static final Set<String> PRESERVE_OPTION_KEYS = Set.of(
        "version",
        "lastServer",
        "lang",
        "resourcePacks",
        "incompatibleResourcePacks",
        "fullscreen",
        "gamma",
        "mouseSensitivity",
        "mouseWheelSensitivity",
        "rawMouseInput",
        "maxFps",
        "overrideWidth",
        "overrideHeight",
        "narrator",
        "tutorialStep",
        "skipMultiplayerWarning",
        "skipRealms32bitWarning",
        "allowServerListing",
        "onlyShowSecureChat",
        "pauseOnLostFocus"
    );

    private DefaultConfigInstaller() {}

    public static void install() {
        Path gameDir = FMLPaths.GAMEDIR.get();
        Path configDir = gameDir.resolve("config");
        boolean isClient = FMLEnvironment.dist == Dist.CLIENT;
        boolean migrate = false;
        if (isClient) {
            String current = readMarker(configDir);
            migrate = !DEFAULTS_VERSION.equals(current);
        }

        installConfigs(configDir, isClient && migrate);
        if (isClient) {
            installDefaultOptions(gameDir.resolve("options.txt"), migrate);
            if (migrate) {
                writeMarker(configDir, DEFAULTS_VERSION);
            }
        }
    }

    private static String readMarker(Path configDir) {
        try {
            Path marker = configDir.resolve(MARKER_FILE);
            if (!Files.exists(marker)) return "";
            return Files.readString(marker, StandardCharsets.UTF_8).trim();
        } catch (Throwable ignored) {
            return "";
        }
    }

    private static void writeMarker(Path configDir, String version) {
        try {
            Files.createDirectories(configDir);
            Files.writeString(configDir.resolve(MARKER_FILE), version + "\n", StandardCharsets.UTF_8);
        } catch (Throwable t) {
            LOGGER.warn("[SteelPact Tweaks] Failed to write defaults version marker", t);
        }
    }

    private static void installConfigs(Path configDir, boolean migrateClient) {
        try {
            Files.createDirectories(configDir);
            List<String> files = readManifest();
            int installed = 0;
            int updated = 0;
            Path backupRoot = configDir.resolve(BACKUP_DIR);

            for (String rel : files) {
                if (!isSafeRelativePath(rel)) {
                    continue;
                }
                Path dest = configDir.resolve(rel).normalize();
                if (!dest.startsWith(configDir.normalize())) {
                    continue;
                }
                boolean exists = Files.exists(dest);
                if (exists && (!migrateClient || SERVER_ONLY_CONFIGS.contains(rel))) {
                    continue;
                }
                try (InputStream in = DefaultConfigInstaller.class.getResourceAsStream(CONFIG_BASE + rel)) {
                    if (in == null) continue;
                    Files.createDirectories(dest.getParent());
                    if (exists) {
                        Path backup = backupRoot.resolve(rel).normalize();
                        if (backup.startsWith(backupRoot.normalize()) && !Files.exists(backup)) {
                            Files.createDirectories(backup.getParent());
                            Files.copy(dest, backup, StandardCopyOption.COPY_ATTRIBUTES);
                        }
                        Files.copy(in, dest, StandardCopyOption.REPLACE_EXISTING);
                        updated++;
                    } else {
                        Files.copy(in, dest);
                        installed++;
                    }
                }
            }
            if (installed > 0 || updated > 0) {
                LOGGER.info(
                    "[SteelPact Tweaks] Defaults v{}: installed {} new config file(s), updated {} existing config file(s) (backups in config/{}).",
                    DEFAULTS_VERSION, installed, updated, BACKUP_DIR
                );
            }
        } catch (Throwable t) {
            LOGGER.warn("[SteelPact Tweaks] Failed to install default configs", t);
        }
    }

    private static boolean isSafeRelativePath(String rel) {
        if (rel == null || rel.isBlank()) return false;
        if (rel.contains("\\") || rel.startsWith("/") || rel.contains(":")) return false;
        for (String part : rel.split("/")) {
            if (part.isEmpty() || ".".equals(part) || "..".equals(part)) return false;
        }
        return true;
    }

    private static void installDefaultOptions(Path optionsPath, boolean migrate) {
        try {
            if (!Files.exists(optionsPath)) {
                try (InputStream in = DefaultConfigInstaller.class.getResourceAsStream(DEFAULT_OPTIONS_PATH)) {
                    if (in == null) return;
                    Files.copy(in, optionsPath);
                    LOGGER.info("[SteelPact Tweaks] Installed curated default options.txt (with keybinds, first run).");
                }
                return;
            }
            if (!migrate) {
                return; // Respect player options & keybinds after migration marker is set
            }

            List<String> defaultLines = readResourceLines(DEFAULT_OPTIONS_PATH);
            if (defaultLines.isEmpty()) {
                return;
            }

            Map<String, String> defaultMap = new LinkedHashMap<>();
            for (String line : defaultLines) {
                int idx = line.indexOf(':');
                if (idx <= 0) continue;
                String key = line.substring(0, idx);
                if (shouldPreserveKey(key)) continue;
                defaultMap.put(key, line);
            }

            Path backup = optionsPath.resolveSibling("options.txt.pre-steelpact-v" + DEFAULTS_VERSION + ".bak");
            if (!Files.exists(backup)) {
                Files.copy(optionsPath, backup, StandardCopyOption.COPY_ATTRIBUTES);
            }

            List<String> existingLines = Files.readAllLines(optionsPath, StandardCharsets.UTF_8);
            List<String> merged = new ArrayList<>(existingLines.size() + 32);
            Set<String> writtenKeys = new LinkedHashSet<>();
            int changed = 0;

            for (String line : existingLines) {
                int idx = line.indexOf(':');
                if (idx <= 0) {
                    merged.add(line);
                    continue;
                }
                String key = line.substring(0, idx);
                String replacement = defaultMap.get(key);
                if (replacement != null) {
                    merged.add(replacement);
                    writtenKeys.add(key);
                    if (!replacement.equals(line)) changed++;
                } else {
                    merged.add(line);
                }
            }

            for (Map.Entry<String, String> entry : defaultMap.entrySet()) {
                if (!writtenKeys.contains(entry.getKey())) {
                    merged.add(entry.getValue());
                    changed++;
                }
            }

            Files.write(optionsPath, merged, StandardCharsets.UTF_8);
            LOGGER.info(
                "[SteelPact Tweaks] Migrated options.txt to defaults v{} ({} keybind/option entries updated, backup saved to {}).",
                DEFAULTS_VERSION, changed, backup.getFileName()
            );
        } catch (Throwable t) {
            LOGGER.warn("[SteelPact Tweaks] Failed to install/migrate default options.txt", t);
        }
    }

    private static boolean shouldPreserveKey(String key) {
        return PRESERVE_OPTION_KEYS.contains(key)
            || key.startsWith("soundCategory_")
            || key.startsWith("modelPart_");
    }

    private static List<String> readResourceLines(String resourcePath) {
        List<String> out = new ArrayList<>();
        try (InputStream in = DefaultConfigInstaller.class.getResourceAsStream(resourcePath)) {
            if (in == null) return out;
            try (BufferedReader br = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
                String line;
                while ((line = br.readLine()) != null) {
                    if (!line.isBlank()) {
                        out.add(line.trim());
                    }
                }
            }
        } catch (Throwable ignored) {}
        return out;
    }

    private static List<String> readManifest() {
        List<String> out = new ArrayList<>();
        for (String line : readResourceLines(MANIFEST_PATH)) {
            if (!line.startsWith("#")) {
                out.add(line);
            }
        }
        return out;
    }
}
