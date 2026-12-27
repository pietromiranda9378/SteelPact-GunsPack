package dev.steelpact.tweaks;

import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.api.entity.IGunOperator;
import dev.steelpact.tweaks.health.SuppressionCompatHandler;
import dev.steelpact.tweaks.health.VehicleBlackoutClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.event.TickEvent;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Adds tactical post-sprint weapon sway penalty and live suppression aim tremor
 * (reading Suppression Mod's BulletSuppressionHandler.getSuppressionRatio() via reflection,
 * respecting Cigarette immunity and Painkiller scaling).
 */
@OnlyIn(Dist.CLIENT)
public final class TacticalSwayClient {

    private static float postSprintFatigue = 0.0F;
    private static float phase = 0.0F;
    private static float cachedSupRatio = 0.0F;

    private static volatile boolean supChecked = false;
    private static Field overlayHandlerField = null;
    private static Method handlerRatioMethod = null;

    private TacticalSwayClient() {}

    private static void ensureSuppressionReflection() {
        if (supChecked) return;
        synchronized (TacticalSwayClient.class) {
            if (supChecked) return;
            try {
                Class<?> ov = Class.forName("ru.liko.suppressionmod.SuppressionOverlay");
                overlayHandlerField = ov.getDeclaredField("handler");
                overlayHandlerField.setAccessible(true);
                Class<?> h = Class.forName("ru.liko.suppressionmod.BulletSuppressionHandler");
                handlerRatioMethod = h.getMethod("getSuppressionRatio");
            } catch (Throwable ignored) {
                overlayHandlerField = null;
                handlerRatioMethod = null;
            }
            supChecked = true;
        }
    }

    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.isPaused()) return;
        LocalPlayer player = mc.player;
        if (player == null || !player.isAlive()) {
            postSprintFatigue = 0.0F;
            cachedSupRatio = 0.0F;
            return;
        }

        // 1) Post-sprint fatigue accumulation & decay
        if (player.isSprinting()) {
            postSprintFatigue = Math.min(1.0F, postSprintFatigue + 0.024F); // full ~2.1s sprint
        } else {
            float decay = 0.014F; // ~3.6s recovery standing
            if (player.isCrouching()) decay = 0.024F;
            if (player.isVisuallyCrawling()) decay = 0.032F;
            postSprintFatigue = Math.max(0.0F, postSprintFatigue - decay);
        }

        // 2) Live suppression ratio from embedded suppressionmod-1.1.1.jar
        ensureSuppressionReflection();
        float rawRatio = 0.0F;
        if (overlayHandlerField != null && handlerRatioMethod != null) {
            try {
                Object handler = overlayHandlerField.get(null);
                if (handler != null) {
                    Object val = handlerRatioMethod.invoke(handler);
                    if (val instanceof Number num) {
                        rawRatio = Mth.clamp(num.floatValue(), 0.0F, 1.0F);
                    }
                }
            } catch (Throwable ignored) {}
        }
        float scale = VehicleBlackoutClient.isBlackedOut() ? 0.0F : SuppressionCompatHandler.getSuppressionScale();
        cachedSupRatio = rawRatio * scale;
    }

    public static void onComputeCameraAngles(ViewportEvent.ComputeCameraAngles event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || mc.screen != null) return;
        if (VehicleBlackoutClient.isBlackedOut()) return;

        ItemStack held = player.getMainHandItem();
        IGun iGun = IGun.getIGunOrNull(held);
        if (iGun == null && cachedSupRatio <= 0.02F) return;

        float dt = (float) event.getPartialTick();
        float time = (player.tickCount + dt) * 0.05F;
        phase = time;

        boolean aiming = false;
        float weightFactor = 1.0F;
        if (iGun != null) {
            try {
                aiming = IGunOperator.fromLivingEntity(player).getSynAimingProgress() > 0.35F;
            } catch (Throwable ignored) {}
            weightFactor = getWeaponSwayFactor(iGun.getGunId(held));
        }

        float yawAdd = 0.0F;
        float pitchAdd = 0.0F;

        // Post-sprint breathing/fatigue figure-8 sway (only while holding a gun & not actively sprinting)
        if (iGun != null && !player.isSprinting()
                && TweaksConfig.ENABLE_POST_SPRINT_SWAY.get()
                && postSprintFatigue > 0.01F) {
            float strength = TweaksConfig.POST_SPRINT_SWAY_STRENGTH.get().floatValue();
            float stanceScale = player.isVisuallyCrawling() ? 0.45F : (player.isCrouching() ? 0.70F : 1.0F);
            float adsMult = aiming ? 1.25F : 0.70F;
            float amp = postSprintFatigue * strength * weightFactor * stanceScale * adsMult * 0.65F;
            yawAdd += (float) Math.sin(phase * 3.1F) * amp;
            pitchAdd += (float) Math.sin(phase * 6.2F + 0.7F) * amp * 0.72F;
        }

        // Suppression high-frequency tremor (stronger under ADS)
        if (TweaksConfig.ENABLE_SUPPRESSION_TREMOR.get() && cachedSupRatio > 0.02F) {
            float strength = TweaksConfig.SUPPRESSION_TREMOR_STRENGTH.get().floatValue();
            float adsMult = aiming ? 1.45F : 0.85F;
            float amp = cachedSupRatio * cachedSupRatio * strength * adsMult * 0.95F;
            yawAdd += (float) (Math.sin(phase * 17.3F) * 0.6 + Math.cos(phase * 29.1F) * 0.4) * amp;
            pitchAdd += (float) (Math.cos(phase * 19.7F) * 0.6 + Math.sin(phase * 31.4F) * 0.4) * amp;
        }

        if (yawAdd != 0.0F || pitchAdd != 0.0F) {
            event.setYaw(event.getYaw() + yawAdd);
            event.setPitch(event.getPitch() + pitchAdd);
        }
    }

    private static float getWeaponSwayFactor(ResourceLocation gunId) {
        if (gunId == null) return 1.0F;
        try {
            var opt = TimelessAPI.getCommonGunIndex(gunId);
            if (opt.isPresent()) {
                String t = opt.get().getType();
                if (t != null) {
                    return switch (t.toLowerCase(java.util.Locale.ROOT)) {
                        case "pistol" -> 0.65F;
                        case "smg" -> 0.80F;
                        case "shotgun" -> 1.05F;
                        case "mg" -> 1.45F;
                        case "sniper" -> 1.35F;
                        case "rpg" -> 1.50F;
                        default -> 1.0F;
                    };
                }
            }
        } catch (Throwable ignored) {}
        return 1.0F;
    }
}
