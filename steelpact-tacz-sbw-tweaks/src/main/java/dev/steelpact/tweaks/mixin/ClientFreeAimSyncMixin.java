package dev.steelpact.tweaks.mixin;

import com.raiiiden.taczadditions.client.ClientFreeAimSync;
import com.raiiiden.taczadditions.config.TacZAdditionsConfig;
import com.raiiiden.taczadditions.network.ModNetworking;
import com.tacz.guns.api.item.IGun;
import dev.steelpact.tweaks.PhysicalBarrelAim;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraftforge.event.TickEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Replaces TaCZ Additions' FreeAim-only sync with full physical barrel-direction sync:
 *
 * - Reads the exact final viewmodel barrel orientation via PhysicalBarrelAim (Free Aim +
 *   GunMovement sway + Strafe tilt + Recoil Kick + Gun Tuck + hand bob + gun animations),
 *   projected correctly from ITEM_MODEL_FOV into WORLD_FOV (fixing 4x/8x/12x scopes!).
 * - Syncs whenever freeAimAffectsBulletAngle is enabled on the server, even if the player turns
 *   off Free Aim itself, so every visual gun tilt physically steers bullet trajectory.
 * - Sends a keepalive every 2 ticks while non-zero so ServerFreeAimTracker's 5-tick staleness
 *   timeout never drops the offset back to crosshair (0, 0).
 */
@Mixin(value = ClientFreeAimSync.class, remap = false)
public class ClientFreeAimSyncMixin {

    @Shadow
    private static float sentYaw;
    @Shadow
    private static float sentPitch;
    @Shadow
    private static boolean hasSent;

    @Unique
    private static int steelpact$keepaliveTicks = 0;

    @Inject(method = "sync(Z)V", at = @At("HEAD"), cancellable = true)
    private static void steelpact$syncPhysicalBarrelDirection(boolean force, CallbackInfo ci) {
        ci.cancel();
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            hasSent = false;
            return;
        }
        boolean active = Boolean.TRUE.equals(TacZAdditionsConfig.COMMON.enableFreeAim.get())
            && Boolean.TRUE.equals(TacZAdditionsConfig.COMMON.freeAimAffectsBulletAngle.get())
            && IGun.mainHandHoldGun(player);
        float yaw = 0.0F;
        float pitch = 0.0F;
        if (active) {
            float[] offsets = PhysicalBarrelAim.getWorldOffsets();
            yaw = offsets[0];
            pitch = offsets[1];
        }
        if (!hasSent && yaw == 0.0F && pitch == 0.0F) {
            return;
        }
        if (!force && hasSent
            && Math.abs(yaw - sentYaw) < 0.05F
            && Math.abs(pitch - sentPitch) < 0.05F) {
            return;
        }
        ModNetworking.sendFreeAim(yaw, pitch);
        sentYaw = yaw;
        sentPitch = pitch;
        hasSent = true;
    }

    @Inject(method = "onClientTick(Lnet/minecraftforge/event/TickEvent$ClientTickEvent;)V", at = @At("TAIL"))
    private static void steelpact$keepAlivePhysicalBarrel(TickEvent.ClientTickEvent event, CallbackInfo ci) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null
            || !Boolean.TRUE.equals(TacZAdditionsConfig.COMMON.enableFreeAim.get())
            || !Boolean.TRUE.equals(TacZAdditionsConfig.COMMON.freeAimAffectsBulletAngle.get())
            || !IGun.mainHandHoldGun(player)) {
            steelpact$keepaliveTicks = 0;
            return;
        }
        float[] offsets = PhysicalBarrelAim.getWorldOffsets();
        if (Math.abs(offsets[0]) < 0.001F && Math.abs(offsets[1]) < 0.001F) {
            steelpact$keepaliveTicks = 0;
            return;
        }
        if (++steelpact$keepaliveTicks >= 2) {
            steelpact$keepaliveTicks = 0;
            ClientFreeAimSync.syncBeforeShot();
        }
    }
}
