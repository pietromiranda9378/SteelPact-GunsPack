package dev.steelpact.tweaks.mixin;

import com.raiiiden.taczadditions.client.FreeAimHandler;
import com.tacz.guns.api.client.gameplay.IClientPlayerGunOperator;
import com.tacz.guns.resource.pojo.data.gun.GunRecoil;
import dev.steelpact.tweaks.HeavyWeaponAndPoseHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Coordinates TaCZ camera spline recoil with TaCZ Additions' dynamic fireKick:
 *
 * - When Free Aim is enabled, hipfire camera climb is zeroed (100% of recoil drives the physical
 *   barrel fireKick instead, keeping the camera steady while bullets follow the kicked barrel).
 *   In ADS, a light tactile camera punch (22% of the configured Tarkov/pose multiplier) blends in
 *   for Squad-like shoulder feedback without double-counting recoil.
 * - When Free Aim is disabled, retains the full configured pose/cover multiplier.
 */
@Mixin(value = GunRecoil.class, remap = false)
public abstract class GunRecoilMixin {
    @ModifyVariable(
        method = {"genPitchSplineFunction", "genYawSplineFunction"},
        at = @At("HEAD"),
        argsOnly = true
    )
    private float steelpact$applyPoseAndCoverRecoilMultiplier(float modifier) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null) {
            return modifier;
        }
        float poseMult = HeavyWeaponAndPoseHandler.getDynamicRecoilMultiplier(player);
        if (FreeAimHandler.isEnabled()) {
            float aiming = 0.0F;
            try {
                aiming = Mth.clamp(
                    IClientPlayerGunOperator.fromLocalPlayer(player).getClientAimingProgress(mc.getFrameTime()),
                    0.0F,
                    1.0F
                );
            } catch (Throwable ignored) {
            }
            float camBlend = Mth.clamp((aiming - 0.25F) / 0.75F, 0.0F, 1.0F) * 0.22F;
            return modifier * poseMult * camBlend;
        }
        return modifier * poseMult;
    }
}
