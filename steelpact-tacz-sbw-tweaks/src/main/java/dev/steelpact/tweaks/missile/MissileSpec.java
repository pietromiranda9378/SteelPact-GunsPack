package dev.steelpact.tweaks.missile;

import net.minecraft.resources.ResourceLocation;

import java.util.HashMap;
import java.util.Map;

/**
 * Specification for TaCZ guided launchers (MANPADS & ATGMs) using extras.missile semantics.
 */
public record MissileSpec(
    ResourceLocation gunId,
    boolean isManpads,
    FlightProfile flightProfile,
    double navigationGain,
    double maxSpeed,
    double thrust,
    int fuelTicks,
    double accelerationLimit,
    double proximityFuzeRange,
    boolean offTheGroundOnly,
    boolean mustLock,
    int lockingTimeTicks,
    double maxLockingDistance,
    double maxOffAxisAngleLockingDeg,
    double maxOffAxisAngleGuidanceDeg,
    float explosionDamage,
    float explosionRadius
) {
    public enum FlightProfile {
        PROPORTIONAL_NAVIGATION,
        TOP_ATTACK
    }

    private static final Map<ResourceLocation, MissileSpec> REGISTRY = new HashMap<>();

    static {
        // ts:fim92 (FIM-92 Stinger MANPADS)
        register(new MissileSpec(
            new ResourceLocation("ts", "fim92"),
            true,
            FlightProfile.PROPORTIONAL_NAVIGATION,
            1.15,
            5.0,
            0.45,
            550,
            1.6,
            5.5,
            true,
            true,
            24,
            2000.0,
            22.0,
            135.0,
            220.0f,
            6.0f
        ));

        // ts:fgm172 (FGM-172 SRAW Predator ATGM)
        register(new MissileSpec(
            new ResourceLocation("ts", "fgm172"),
            false,
            FlightProfile.TOP_ATTACK,
            1.25,
            4.5,
            0.30,
            120,
            1.1,
            0.0,
            false,
            false,
            24,
            1024.0,
            16.0,
            135.0,
            180.0f,
            5.0f
        ));
    }

    private static void register(MissileSpec spec) {
        REGISTRY.put(spec.gunId(), spec);
    }

    public static MissileSpec get(ResourceLocation gunId) {
        return gunId == null ? null : REGISTRY.get(gunId);
    }
}
