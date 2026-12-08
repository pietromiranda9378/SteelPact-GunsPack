package dev.steelpact.tweaks.mixin;

import dev.steelpact.tweaks.TweaksConfigScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import vn.taczdof.ScopeClientConfig;

@Mixin(value = ScopeClientConfig.class, remap = false)
public class OverhaulScopeClientConfigMixin {

    @Inject(method = "lambda$register$0", at = @At("HEAD"), cancellable = true)
    private static void steelpact$redirectOverhaulConfigScreen(Minecraft mc, Screen parent, CallbackInfoReturnable<Screen> cir) {
        cir.setReturnValue(new TweaksConfigScreen(parent));
    }
}
