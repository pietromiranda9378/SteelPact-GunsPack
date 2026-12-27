package dev.steelpact.tweaks;

import net.minecraftforge.fml.loading.FMLPaths;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Installs curated SteelPact default configuration files (Tweaks, TaCZ, TaCZ Additions,
 * TACZOP, TaCZ Overhaul, SBW, BVP, Voxy/VSS, Suppression, HBM, etc.) and non-keybind
 * options.txt defaults on FIRST install ONLY.
 *
 * Strictly NON-forced: never overwrites any file that already exists, and never
 * touches player keybinds (key_* lines are excluded from default_options.txt).
 */
public final class DefaultConfigInstaller {
    private static final Logger LOGGER = LoggerFactory.getLogger(DefaultConfigInstaller.class);
    private static final String CONFIG_BASE = "/assets/steelpact_tweaks/default_configs/";
    private static final String MANIFEST_PATH = CONFIG_BASE + "MANIFEST.txt";
    private static final String DEFAULT_OPTIONS_PATH = "/assets/steelpact_tweaks/default_options.txt";

    private DefaultConfigInstaller() {}

    public static void install() {
        Path gameDir = FMLPaths.GAMEDIR.get();
        installConfigs(gameDir.resolve("config"));
        if (net.minecraftforge.fml.loading.FMLEnvironment.dist == net.minecraftforge.api.distmarker.Dist.CLIENT) {
            installDefaultOptions(gameDir.resolve("options.txt"));
        }
    }

    private static void installConfigs(Path configDir) {
        try {
            Files.createDirectories(configDir);
            List<String> files = readManifest();
            int copied = 0;
            for (String name : files) {
                if (name.isBlank() || name.contains("..") || name.contains("/") || name.contains("\\")) {
                    continue;
                }
                Path dest = configDir.resolve(name);
                if (Files.exists(dest)) {
                    continue; // Strictly non-forced: respect existing user config
                }
                try (InputStream in = DefaultConfigInstaller.class.getResourceAsStream(CONFIG_BASE + name)) {
                    if (in == null) continue;
                    Files.copy(in, dest);
                    copied++;
                }
            }
            if (copied > 0) {
                LOGGER.info("[SteelPact Tweaks] Installed {} default config file(s) (non-forced first run).", copied);
            }
        } catch (Throwable t) {
            LOGGER.warn("[SteelPact Tweaks] Failed to install default configs", t);
        }
    }

    private static void installDefaultOptions(Path optionsPath) {
        try {
            if (Files.exists(optionsPath)) {
                return; // Strictly non-forced: never overwrite player options or keybinds
            }
            try (InputStream in = DefaultConfigInstaller.class.getResourceAsStream(DEFAULT_OPTIONS_PATH)) {
                if (in == null) return;
                Files.copy(in, optionsPath);
                LOGGER.info("[SteelPact Tweaks] Installed non-keybind default options.txt (first run).");
            }
        } catch (Throwable t) {
            LOGGER.warn("[SteelPact Tweaks] Failed to install default options.txt", t);
        }
    }

    private static List<String> readManifest() {
        List<String> out = new ArrayList<>();
        try (InputStream in = DefaultConfigInstaller.class.getResourceAsStream(MANIFEST_PATH)) {
            if (in == null) return out;
            try (BufferedReader br = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
                String line;
                while ((line = br.readLine()) != null) {
                    String trimmed = line.trim();
                    if (!trimmed.isEmpty() && !trimmed.startsWith("#")) {
                        out.add(trimmed);
                    }
                }
            }
        } catch (Throwable ignored) {}
        return out;
    }
}
