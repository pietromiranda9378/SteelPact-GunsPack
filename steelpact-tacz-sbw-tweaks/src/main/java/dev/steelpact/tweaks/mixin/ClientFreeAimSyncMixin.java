package dev.steelpact.tweaks.mixin;

import com.raiiiden.taczadditions.client.ClientFreeAimSync;
import com.raiiiden.taczadditions.client.ItemFovScale;
import com.raiiiden.taczadditions.network.ModNetworking;
import com.tacz.guns.api.client.gameplay.IClientPlayerGunOperator;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Fixes TaCZ Additions Free Aim bullet deviation by scaling the reported yaw/pitch offsets
 * with the exact same ItemFovScale.forAiming(aimingProgress) projection used visually by
 * GunMovementMixin.applyFreeAim(), so shots follow the rendered barrel/sight line at any FOV.
 *
 * Uses @Redirect instead of @ModifyArgs to avoid Mixin's synthetic Args$1 JPMS classloading error on Forge 1.20.1.
 */
@Mixin(value = ClientFreeAimSync.class, remap = false)
public class ClientFreeAimSyncMixin {

    @Redirect(
        method = "sync(Z)V",
        at = @At(value = "INVOKE", target = "Lcom/raiiiden/taczadditions/network/ModNetworking;sendFreeAim(FF)V")
    )
    private static void steelpact$matchVisualBarrelAngle(float rawYaw, float rawPitch) {
        if (rawYaw == 0.0F && rawPitch == 0.0F) {
            ModNetworking.sendFreeAim(rawYaw, rawPitch);
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null) {
            ModNetworking.sendFreeAim(rawYaw, rawPitch);
            return;
        }
        float aiming = 0.0F;
        try {
            aiming = IClientPlayerGunOperator.fromLocalPlayer(player).getClientAimingProgress(mc.getFrameTime());
        } catch (Throwable ignored) {
        }
        float scale = ItemFovScale.forAiming(aiming);
        double yr = Math.toRadians(rawYaw);
        double pr = Math.toRadians(rawPitch);
        double dx = Math.cos(pr) * Math.sin(yr) * scale;
        double dy = Math.sin(pr) * scale;
        double dz = Math.cos(pr) * Math.cos(yr);
        float visYaw = (float) Math.toDegrees(Math.atan2(dx, dz));
        float visPitch = (float) Math.toDegrees(Math.atan2(dy, Math.sqrt(dx * dx + dz * dz)));
        ModNetworking.sendFreeAim(visYaw, visPitch);
    }
}
