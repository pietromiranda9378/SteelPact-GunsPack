package dev.steelpact.tweaks;

import net.minecraftforge.fml.loading.FMLPaths;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/**
 * Installs embedded cleaned content packs (e.g. SteelPact Stims & Field Meds,
 * stripped of hopium/cheese/fists) into the tacz/ directory on startup.
 */
public final class EmbeddedPacksInstaller {
    private static final Logger LOGGER = LoggerFactory.getLogger(EmbeddedPacksInstaller.class);
    private static final String RESOURCE_PATH = "/assets/steelpact_tweaks/embedded_packs/steelpact_stims_pack.zip";
    private static final String TARGET_NAME = "steelpact_stims_pack.zip";

    private EmbeddedPacksInstaller() {}

    public static void install() {
        Path taczDir = FMLPaths.GAMEDIR.get().resolve("tacz");
        try {
            Files.createDirectories(taczDir);
            // Remove legacy uncleaned Stims and Stuffs zip if present
            try (DirectoryStream<Path> stream = Files.newDirectoryStream(taczDir, "Stims and Stuffs*.zip")) {
                for (Path old : stream) {
                    Files.deleteIfExists(old);
                    LOGGER.info("[SteelPact Tweaks] Removed legacy uncleaned pack: {}", old.getFileName());
                }
            } catch (IOException ignored) {}

            Path target = taczDir.resolve(TARGET_NAME);
            byte[] embeddedBytes;
            try (InputStream in = EmbeddedPacksInstaller.class.getResourceAsStream(RESOURCE_PATH)) {
                if (in == null) {
                    LOGGER.warn("[SteelPact Tweaks] Embedded pack resource not found: {}", RESOURCE_PATH);
                    return;
                }
                embeddedBytes = in.readAllBytes();
            }

            if (Files.exists(target) && Files.size(target) == embeddedBytes.length) {
                return;
            }
            Path tmp = taczDir.resolve(TARGET_NAME + ".tmp");
            Files.write(tmp, embeddedBytes);
            Files.move(tmp, target, StandardCopyOption.REPLACE_EXISTING);
            LOGGER.info("[SteelPact Tweaks] Installed embedded stims pack to {} ({} bytes)", target, embeddedBytes.length);
        } catch (Throwable t) {
            LOGGER.warn("[SteelPact Tweaks] Failed to install embedded stims pack", t);
        }
    }
}
