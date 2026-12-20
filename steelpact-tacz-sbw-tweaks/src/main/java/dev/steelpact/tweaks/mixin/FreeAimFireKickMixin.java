package dev.steelpact.tweaks.mixin;

import com.raiiiden.taczadditions.client.FreeAimHandler;
import com.raiiiden.taczadditions.client.GunRecoilHandler;
import com.raiiiden.taczadditions.config.TacZAdditionsConfig;
import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.client.gameplay.IClientPlayerGunOperator;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.resource.index.CommonGunIndex;
import com.tacz.guns.resource.pojo.data.gun.GunData;
import com.tacz.guns.resource.pojo.data.gun.GunRecoil;
import com.tacz.guns.resource.pojo.data.gun.GunRecoilKeyFrame;
import dev.steelpact.tweaks.HeavyWeaponAndPoseHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Locale;
import java.util.Random;

/**
 * Replaces TaCZ Additions' flat global fireKick with a dynamic recoil-driven Squad-style fire kick:
 *
 * - Reads the held weapon's configured GunRecoil keyframes (standardized by TarkovRecoilStandardizer:
 *   SMG, Pistol, Rifle, FAL 0.62x, MG 1.55x, Shotgun, Sniper, RPG, legacy/bolt untouched) plus
 *   TacZAdditionsConfig.COMMON recoil multipliers.
 * - Uses the F8 "Fire Kick" slider as the global intensity scale (default 2.5 = 1.0x).
 * - Stance curve (matches user specification):
 *     * Standing / Crouching Hipfire : HIGH (full hipKick, e.g. rifle ~3.4 deg, MG ~5.3 deg)
 *     * Prone Hipfire                : SAME as standing hipfire (full hipKick!)
 *     * Standing ADS                 : slightly lower (0.75x hipKick, e.g. rifle ~2.55 deg)
 *     * Crouched ADS                 : lower (0.65x hipKick, e.g. rifle ~2.21 deg)
 *     * Prone ADS / Low-Wall Rest    : settles close to ~1.0 deg (bipod/Squad-like stability)
 */
@Mixin(value = FreeAimHandler.class, remap = false)
public class FreeAimFireKickMixin {

    @Shadow
    @Final
    private static Random RANDOM;

    @Shadow
    private static float targetYaw;

    @Shadow
    private static float targetPitch;

    @Shadow
    private static long lastHandledRecoil;

    @Inject(method = "applyFireKick(F)V", at = @At("HEAD"), cancellable = true)
    private static void steelpact$applyDynamicRecoilFireKick(float scale, CallbackInfo ci) {
        ci.cancel();
        if (GunRecoilHandler.lastRecoilTime == lastHandledRecoil) {
            return;
        }
        lastHandledRecoil = GunRecoilHandler.lastRecoilTime;

        float baseSlider = TacZAdditionsConfig.CLIENT.freeAimFireKick.get().floatValue();
        float kickScale = (baseSlider / 2.5F) * scale;
        if (kickScale <= 0.0F) {
            return;
        }

        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null) {
            return;
        }

        ItemStack stack = player.getMainHandItem();
        IGun iGun = IGun.getIGunOrNull(stack);
        if (iGun == null) {
            return;
        }

        ResourceLocation gunId = iGun.getGunId(stack);
        CommonGunIndex index = gunId != null ? TimelessAPI.getCommonGunIndex(gunId).orElse(null) : null;
        String gunType = (index != null && index.getType() != null)
            ? index.getType().toLowerCase(Locale.ROOT)
            : "rifle";

        float pitchPeak = 0.85F;
        float yawPeak = 0.30F;
        if (index != null && index.getGunData() != null) {
            GunData data = index.getGunData();
            GunRecoil recoil = data.getRecoil();
            if (recoil != null) {
                float p = steelpact$maxKeyframeAbs(recoil.getPitch());
                float y = steelpact$maxKeyframeAbs(recoil.getYaw());
                if (p > 0.01F) {
                    pitchPeak = p;
                }
                if (y > 0.005F) {
                    yawPeak = y;
                }
            }
        }

        float commonVert = steelpact$commonVerticalMult(gunType);
        float commonHoriz = steelpact$commonHorizontalMult(gunType);
        float gunRatio = Mth.clamp((pitchPeak * commonVert) / 0.85F, 0.35F, 4.5F);

        float aiming = 0.0F;
        try {
            aiming = Mth.clamp(
                IClientPlayerGunOperator.fromLocalPlayer(player).getClientAimingProgress(mc.getFrameTime()),
                0.0F,
                1.0F
            );
        } catch (Throwable ignored) {
        }

        boolean prone = HeavyWeaponAndPoseHandler.isProne(player);
        boolean resting = HeavyWeaponAndPoseHandler.isRestingOnLowWall(player);
        boolean crouching = player.isCrouching();

        float hipKick = Mth.clamp(gunRatio * 3.4F, 1.4F, 9.5F);
        if ("rifle".equals(gunType)) {
            // User tuning: -20% fireKick on rifles (e.g. AK-74M: 3.40 -> 2.72 hip, 2.55 -> 2.04 ADS).
            hipKick *= 0.80F;
        }
        float adsKick;
        if (prone || (resting && HeavyWeaponAndPoseHandler.isRabasyaHeavyOrAutoLauncher(gunId))) {
            // Prone hipfire stays equal to standing hipfire; prone ADS drops near ~1.0 deg.
            adsKick = Mth.clamp(0.70F + 0.30F * gunRatio, 0.65F, 1.75F);
            if ("rifle".equals(gunType)) {
                adsKick *= 0.85F;
            }
        } else if (crouching) {
            adsKick = hipKick * 0.65F;
        } else {
            adsKick = hipKick * 0.75F;
        }

        float kickPitch = Mth.lerp(aiming, hipKick, adsKick) * kickScale;
        if (kickPitch <= 0.0F) {
            return;
        }

        float spreadSlider = TacZAdditionsConfig.CLIENT.freeAimFireKickSpread.get().floatValue();
        float yawRatio = (yawPeak * commonHoriz) / Math.max(0.15F, pitchPeak * commonVert);
        float yawAmp = kickPitch * Mth.clamp(yawRatio * 1.15F, 0.20F, 1.25F) * (spreadSlider / 0.8F);

        targetPitch += kickPitch;
        targetYaw += (RANDOM.nextFloat() * 2.0F - 1.0F) * yawAmp;
    }

    @Unique
    private static float steelpact$maxKeyframeAbs(GunRecoilKeyFrame[] frames) {
        if (frames == null || frames.length == 0) {
            return 0.0F;
        }
        float max = 0.0F;
        for (GunRecoilKeyFrame kf : frames) {
            if (kf == null || kf.getValue() == null) {
                continue;
            }
            for (float v : kf.getValue()) {
                float a = Math.abs(v);
                if (Float.isFinite(a) && a > max) {
                    max = a;
                }
            }
        }
        return max;
    }

    @Unique
    private static float steelpact$commonVerticalMult(String type) {
        var c = TacZAdditionsConfig.COMMON;
        return Math.max(0.0F, switch (type) {
            case "pistol" -> c.recoilPistolVertical.get().floatValue();
            case "smg" -> c.recoilSMGVertical.get().floatValue();
            case "shotgun" -> c.recoilShotgunVertical.get().floatValue();
            case "sniper" -> c.recoilSniperVertical.get().floatValue();
            case "rpg" -> c.recoilRPGVertical.get().floatValue();
            case "mg" -> c.recoilMGVertical.get().floatValue();
            default -> c.recoilRifleVertical.get().floatValue();
        });
    }

    @Unique
    private static float steelpact$commonHorizontalMult(String type) {
        var c = TacZAdditionsConfig.COMMON;
        return Math.max(0.0F, switch (type) {
            case "pistol" -> c.recoilPistolHorizontal.get().floatValue();
            case "smg" -> c.recoilSMGHorizontal.get().floatValue();
            case "shotgun" -> c.recoilShotgunHorizontal.get().floatValue();
            case "sniper" -> c.recoilSniperHorizontal.get().floatValue();
            case "rpg" -> c.recoilRPGHorizontal.get().floatValue();
            case "mg" -> c.recoilMGHorizontal.get().floatValue();
            default -> c.recoilRifleHorizontal.get().floatValue();
        });
    }
}
