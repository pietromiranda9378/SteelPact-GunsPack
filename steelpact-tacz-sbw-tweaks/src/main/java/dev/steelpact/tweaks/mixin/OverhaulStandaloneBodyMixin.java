package dev.steelpact.tweaks.mixin;

import dev.steelpact.tweaks.FppArmHider;
import dev.steelpact.tweaks.TweaksConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraftforge.client.event.RenderPlayerEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import taczoverhaul.StandaloneBody;

@Mixin(value = StandaloneBody.class, remap = false)
public abstract class OverhaulStandaloneBodyMixin {
    @Shadow
    static boolean ownBodyPass95() {
        return false;
    }

    @Inject(
        method = {"render", "beforePlayer", "beforeLiving", "afterPlayer", "afterLiving"},
        at = @At("HEAD"),
        cancellable = true
    )
    private void steelpact$gateFirstPersonBody(CallbackInfo ci) {
        if (!TweaksConfig.ENABLE_FIRST_PERSON_BODY.get()) {
            ci.cancel();
        }
    }

    @Inject(method = "beforePlayer", at = @At("TAIL"))
    private void steelpact$hideFppSleevesWithGun(RenderPlayerEvent.Pre event, CallbackInfo ci) {
        if (!ownBodyPass95()) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || event.getEntity() != mc.player) return;
        if (!FppArmHider.isHoldingGun(mc.player)) return;
        PlayerModel<AbstractClientPlayer> pm = event.getRenderer().getModel();
        if (pm != null) {
            pm.leftArm.visible = false;
            pm.rightArm.visible = false;
            pm.leftSleeve.visible = false;
            pm.rightSleeve.visible = false;
        }
    }

    @Inject(method = "ownBodyPass95", at = @At("HEAD"), cancellable = true)
    private static void steelpact$gateOwnBodyPass(CallbackInfoReturnable<Boolean> cir) {
        if (!TweaksConfig.ENABLE_FIRST_PERSON_BODY.get()) {
            cir.setReturnValue(false);
        }
    }
}
