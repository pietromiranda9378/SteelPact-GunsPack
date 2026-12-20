package dev.steelpact.tweaks.mixin;

import com.raiiiden.taczadditions.client.ClientFreeAimSync;
import com.tacz.guns.client.gameplay.LocalPlayerShoot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Fixes TaCZ Additions' FreeAimShotSyncMixin on TaCZ 1.2.0-hotfix2:
 *
 * TaCZ Additions targets LocalPlayerShoot.lambda$doShoot$2, which no longer calls sendToServer()
 * in TaCZ 1.2.0-hotfix2. The actual ClientMessagePlayerShoot packet is sent from lambda$doShoot$3.
 * Without this hook, rapid fire and mouse flicks sent shots using stale Free Aim offsets from the
 * previous client tick (causing bullets to appear sideways or below the rising barrel).
 */
@Mixin(value = LocalPlayerShoot.class, remap = false)
public class LocalPlayerShootFreeAimSyncMixin {

    @Inject(
        method = "lambda$doShoot$3(JLjava/lang/Runnable;Ljava/util/concurrent/atomic/AtomicInteger;Lcom/tacz/guns/resource/pojo/data/gun/GunData;Lcom/tacz/guns/api/item/IGun;Lnet/minecraft/world/item/ItemStack;IFLcom/tacz/guns/client/resource/GunDisplayInstance;)V",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraftforge/network/simple/SimpleChannel;sendToServer(Ljava/lang/Object;)V"
        )
    )
    private void steelpact$syncFreeAimBeforeShootPacket(CallbackInfo ci) {
        ClientFreeAimSync.syncBeforeShot();
    }
}
