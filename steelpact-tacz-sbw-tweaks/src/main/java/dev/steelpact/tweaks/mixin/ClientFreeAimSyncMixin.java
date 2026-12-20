package dev.steelpact.tweaks.mixin;

import com.raiiiden.taczadditions.client.ClientFreeAimSync;
import com.raiiiden.taczadditions.client.FreeAimHandler;
import com.raiiiden.taczadditions.config.TacZAdditionsConfig;
import com.tacz.guns.api.item.IGun;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraftforge.event.TickEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Fixes TaCZ Additions Free Aim expiry bug:
 *
 * 1) Keeps raw (yawOffset, pitchOffset) UNSCALED — GunMovementMixin.applyFreeAim() already applies
 *    ItemFovScale inside the item render pass so the barrel NDC matches raw world angles directly.
 *    Scaling them a second time by ItemFovScale (done in v0.30-v0.31) caused bullets to undershoot
 *    the barrel whenever WORLD_FOV != ITEM_MODEL_FOV (e.g. high FOV, sprinting, or ADS transitions).
 *
 * 2) Sends a keepalive sync every 2 ticks while the player holds a gun with a non-zero Free Aim
 *    offset so ServerFreeAimTracker's 5-tick staleness timeout never silently drops the offset
 *    back to crosshair (0, 0) when the player pauses their mouse inside the deadzone.
 */
@Mixin(value = ClientFreeAimSync.class, remap = false)
public class ClientFreeAimSyncMixin {

    @Unique
    private static int steelpact$keepaliveTicks = 0;

    @Inject(method = "onClientTick(Lnet/minecraftforge/event/TickEvent$ClientTickEvent;)V", at = @At("TAIL"))
    private static void steelpact$keepAliveFreeAim(TickEvent.ClientTickEvent event, CallbackInfo ci) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null
            || !FreeAimHandler.isEnabled()
            || !Boolean.TRUE.equals(TacZAdditionsConfig.COMMON.freeAimAffectsBulletAngle.get())
            || !IGun.mainHandHoldGun(player)) {
            steelpact$keepaliveTicks = 0;
            return;
        }
        if (Math.abs(FreeAimHandler.yawOffset()) < 0.001F && Math.abs(FreeAimHandler.pitchOffset()) < 0.001F) {
            steelpact$keepaliveTicks = 0;
            return;
        }
        if (++steelpact$keepaliveTicks >= 2) {
            steelpact$keepaliveTicks = 0;
            ClientFreeAimSync.syncBeforeShot();
        }
    }
}
