package dev.steelpact.tweaks.compat;

public final class TaczGunTimeCompat {
    private TaczGunTimeCompat() {}

    public static long nowMillis() {
        return System.currentTimeMillis();
    }

    public static long epoch() {
        return 0L;
    }

    public static boolean shouldTick() {
        return true;
    }
}
