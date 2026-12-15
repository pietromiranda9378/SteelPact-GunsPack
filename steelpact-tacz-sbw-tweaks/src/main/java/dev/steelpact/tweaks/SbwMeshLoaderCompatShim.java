package dev.steelpact.tweaks;

import net.minecraftforge.fml.common.Mod;

/**
 * Compatibility mod ID alias for {@code sbwmeshloader}.
 * <p>
 * {@code sbw-optimized-1.0.0.jar} ({@code sbwoptimized}) replaces {@code sbwmeshloader},
 * while {@code BVP-CORE} still declares a mandatory {@code sbwmeshloader >= 0.1.1} dependency.
 */
@Mod("sbwmeshloader")
public class SbwMeshLoaderCompatShim {
    public SbwMeshLoaderCompatShim() {
    }
}
