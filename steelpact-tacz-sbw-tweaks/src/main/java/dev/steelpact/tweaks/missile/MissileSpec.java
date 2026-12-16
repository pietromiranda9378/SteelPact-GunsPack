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
            0.65,
            4.5,
            0.35,
            550,
            1.2,
            4.0,
            true,
            true,
            35,
            2000.0,
            12.0,
            95.0,
            220.0f,
            6.0f
        ));

        // ts:fgm172 (FGM-172 SRAW Predator ATGM)
        register(new MissileSpec(
            new ResourceLocation("ts", "fgm172"),
            false,
            FlightProfile.TOP_ATTACK,
            1.0,
            4.5,
            0.25,
            110,
            0.8,
            0.0,
            false,
            false,
            24,
            1024.0,
            10.0,
            100.0,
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
