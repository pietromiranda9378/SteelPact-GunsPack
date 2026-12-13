package dev.steelpact.tweaks.mixin;

import com.tacz.guns.resource.pojo.data.gun.GunRecoil;
import dev.steelpact.tweaks.HeavyWeaponAndPoseHandler;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(value = GunRecoil.class, remap = false)
public abstract class GunRecoilMixin {
    @ModifyVariable(
        method = {"genPitchSplineFunction", "genYawSplineFunction"},
        at = @At("HEAD"),
        argsOnly = true
    )
    private float steelpact$applyPoseAndCoverRecoilMultiplier(float modifier) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return modifier;
        return modifier * HeavyWeaponAndPoseHandler.getDynamicRecoilMultiplier(mc.player);
    }
}
