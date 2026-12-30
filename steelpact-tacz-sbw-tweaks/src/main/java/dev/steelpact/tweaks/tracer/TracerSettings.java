package dev.steelpact.tweaks.tracer;

import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.resource.index.CommonGunIndex;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * TaCZ tracer colors, patterns, nationality defaults, and per-shot evaluator.
 *
 * Defaults:
 *   - Russia / USSR / China (incl. AK, RPK, PKM, PKP, SVD, VSS, AS Val, QBZ, Type 56/81/95...) -> GREEN
 *   - USA / NATO / Brazil / Western / others -> RED
 *
 * Players can customize both color (5 options) and pattern (7 options) in the Z (GunRefitScreen) menu.
 */
public final class TracerSettings {

    public static final String NBT_COLOR = "SteelPactTracerColor";
    public static final String NBT_PATTERN = "SteelPactTracerPattern";

    public enum TracerColor {
        YELLOW("Amarelo", 0xFFE620),
        WHITE("Branco", 0xFFFFFF),
        GREEN("Verde", 0x20FF40),
        RED("Vermelho", 0xFF3030),
        ORANGE("Laranja", 0xFF7018);

        public final String label;
        public final int rgb;

        TracerColor(String label, int rgb) {
            this.label = label;
            this.rgb = rgb;
        }

        public float[] toFloatArray() {
            return rgbToFloats(rgb);
        }

        public static TracerColor byNameOrDefault(String name, TracerColor fallback) {
            if (name == null || name.isEmpty()) return fallback;
            for (TracerColor c : values()) {
                if (c.name().equalsIgnoreCase(name)) return c;
            }
            return fallback;
        }
    }

    public enum TracerPattern {
        FULL_TRACER("Full Tracer"),
        EVERY_3("1 a cada 3"),
        EVERY_5("1 a cada 5"),
        LAST_5("Últimos 5"),
        LAST_10("Últimos 10"),
        LAST_15("Últimos 15"),
        HALF_DOWN("50% abaixo"),
        NONE("Sem tracer");

        public final String label;

        TracerPattern(String label) {
            this.label = label;
        }

        public static TracerPattern byNameOrDefault(String name, TracerPattern fallback) {
            if (name == null || name.isEmpty()) return fallback;
            for (TracerPattern p : values()) {
                if (p.name().equalsIgnoreCase(name)) return p;
            }
            return fallback;
        }
    }

    public record ShotDecision(boolean isTracer, int rgb) {
        public static final ShotDecision NO_TRACER = new ShotDecision(false, -1);
    }

    private static final Map<UUID, Long> SHOT_COUNTERS = new ConcurrentHashMap<>();

    private TracerSettings() {}

    public static float[] rgbToFloats(int rgb) {
        float r = ((rgb >> 16) & 0xFF) / 255.0F;
        float g = ((rgb >> 8) & 0xFF) / 255.0F;
        float b = (rgb & 0xFF) / 255.0F;
        return new float[]{r, g, b, 1.0F};
    }

    public static TracerColor getDefaultColor(ResourceLocation gunId, ResourceLocation ammoId) {
        String g = gunId != null ? gunId.toString().toLowerCase(Locale.ROOT) : "";
        String a = ammoId != null ? ammoId.toString().toLowerCase(Locale.ROOT) : "";
        if (isEasternGreen(g) || isEasternGreen(a)) {
            return TracerColor.GREEN;
        }
        return TracerColor.RED;
    }

    private static boolean isEasternGreen(String s) {
        return containsAny(s,
            "ak", "rpk", "pkm", "pkp", "pk_", "svd", "dragunov", "vss", "as_val", "asval", "val_",
            "sks", "mosin", "m9130", "svt", "avt", "ppsh", "pps43", "pp19", "pp_19", "vityaz", "bizon",
            "saiga", "vpo", "vepr", "makarov", "pm_", "pmm", "tt33", "tokarev", "mp443", "grach", "gyurza",
            "sr1", "sr2", "sr3", "sv98", "dvl", "t5000", "orsis", "ksvk", "ash12", "ash_12", "groza",
            "an94", "an_94", "aek", "rpd", "dp28", "dp_28", "dshk", "kord", "nsv", "ks23", "ks_23",
            "toz", "mp153", "mp155", "mr133", "qbz", "qjz", "qbu", "qsw", "qsz", "qts", "qcw",
            "type56", "type_56", "type63", "type_63", "type81", "type_81", "type85", "type88", "type95",
            "type_95", "type03", "type191", "norinco", "cs_lr", "js9",
            "545x39", "5_45", "762x39", "7_62x39", "762x54", "7_62x54", "9x39", "9x18", "9x21", "762x25",
            "127x108", "145x114", "127x55", "366tkm", "366_tkm"
        );
    }

    private static boolean containsAny(String s, String... tokens) {
        if (s == null || s.isEmpty()) return false;
        for (String t : tokens) {
            if (s.contains(t)) return true;
        }
        return false;
    }

    public static TracerColor getColor(ItemStack gunStack, ResourceLocation gunId, ResourceLocation ammoId) {
        TracerColor def = getDefaultColor(gunId, ammoId);
        if (gunStack == null || gunStack.isEmpty() || !gunStack.hasTag()) return def;
        return TracerColor.byNameOrDefault(gunStack.getTag().getString(NBT_COLOR), def);
    }

    public static TracerPattern getPattern(ItemStack gunStack) {
        if (gunStack == null || gunStack.isEmpty() || !gunStack.hasTag()) return TracerPattern.FULL_TRACER;
        return TracerPattern.byNameOrDefault(gunStack.getTag().getString(NBT_PATTERN), TracerPattern.FULL_TRACER);
    }

    public static void setSettings(ItemStack gunStack, TracerColor color, TracerPattern pattern) {
        if (gunStack == null || gunStack.isEmpty()) return;
        CompoundTag tag = gunStack.getOrCreateTag();
        if (color != null) {
            tag.putString(NBT_COLOR, color.name());
        }
        if (pattern != null) {
            tag.putString(NBT_PATTERN, pattern.name());
        }
    }

    public static ShotDecision evaluateShot(Entity owner, ResourceLocation gunId, ResourceLocation ammoId) {
        if (!(owner instanceof LivingEntity living)) {
            return ShotDecision.NO_TRACER;
        }
        ItemStack gunStack = living.getMainHandItem();
        IGun iGun = IGun.getIGunOrNull(gunStack);
        if (iGun == null) {
            return ShotDecision.NO_TRACER;
        }

        // Skip shotguns / grenades / launchers from tracer streaks unless user explicitly picks non-default?
        // Still allow user override, just skip rocket/grenade ammo.
        String a = ammoId != null ? ammoId.toString().toLowerCase(Locale.ROOT) : "";
        if (containsAny(a, "rpg", "pg7", "og7", "40mm", "at4", "fim92", "fgm", "javelin", "stinger", "igla", "missile", "rocket", "grenade", "vog", "fuel", "flame")) {
            return ShotDecision.NO_TRACER;
        }

        TracerPattern pattern = getPattern(gunStack);
        if (pattern == TracerPattern.NONE) {
            return ShotDecision.NO_TRACER;
        }

        TracerColor color = getColor(gunStack, gunId, ammoId);
        long shotIdx = SHOT_COUNTERS.merge(living.getUUID(), 1L, Long::sum);

        int remaining = Math.max(0, iGun.getCurrentAmmoCount(gunStack));
        int maxAmmo = getMaxAmmo(gunId, gunStack);

        boolean tracer = switch (pattern) {
            case FULL_TRACER -> true;
            case EVERY_3 -> (shotIdx % 3L) == 0L;
            case EVERY_5 -> (shotIdx % 5L) == 0L;
            case LAST_5 -> remaining <= 5;
            case LAST_10 -> remaining <= 10;
            case LAST_15 -> remaining <= 15;
            case HALF_DOWN -> maxAmmo <= 0 || remaining <= (maxAmmo / 2);
            case NONE -> false;
        };

        return tracer ? new ShotDecision(true, color.rgb) : ShotDecision.NO_TRACER;
    }

    private static int getMaxAmmo(ResourceLocation gunId, ItemStack gunStack) {
        try {
            if (gunId != null) {
                var opt = TimelessAPI.getCommonGunIndex(gunId);
                if (opt.isPresent()) {
                    CommonGunIndex idx = opt.get();
                    if (idx.getGunData() != null) {
                        return Math.max(1, idx.getGunData().getAmmoAmount());
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return 30;
    }
}
