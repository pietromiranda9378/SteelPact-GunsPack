package dev.steelpact.tweaks.mixin;

import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Locale;

/**
 * Extends BVP-CORE's BvpTaczCalibers.forAmmo(ResourceLocation) to cover all SteelPact-GunsPack
 * calibers (cib, murasamet, ts, suffuse, rfp, eft, hamster, kpp, rcp) and HEAT AT launchers.
 */
@Pseudo
@Mixin(targets = "com.yourname.berts_vehicle_pack.armor.BvpTaczCalibers", remap = false)
public abstract class BvpTaczCalibersMixin {
    @Inject(method = "forAmmo", at = @At("RETURN"), cancellable = true)
    private static void steelpact$resolveExtendedCaliber(ResourceLocation ammoId, CallbackInfoReturnable<Double> cir) {
        if (cir.getReturnValue() != null || ammoId == null) {
            return;
        }
        String full = ammoId.toString().toLowerCase(Locale.ROOT);
        String p = ammoId.getPath().toLowerCase(Locale.ROOT);

        // HEAT / Tandem AT Launchers & ATGMs (RHA mm)
        if (p.contains("javelin") || p.contains("fgm148") || p.contains("fgm172") || p.contains("kornet") || p.contains("tow")) {
            cir.setReturnValue(750.0);
        } else if (p.contains("pf98") || p.contains("pg7vr") || p.contains("tandem") || p.contains("at4") || p.contains("smaw")) {
            cir.setReturnValue(550.0);
        } else if (p.contains("rpg") || p.contains("pg7") || p.contains("pf89") || p.contains("m72") || p.contains("law")
            || p.contains("panzerfaust") || p.contains("gustaf") || p.contains("m79") || p.contains("40mm") || p.contains("grenade")) {
            cir.setReturnValue(320.0);
        } else if (p.contains("fim92") || p.contains("stinger") || p.contains("igla")) {
            cir.setReturnValue(120.0);
        }
        // Heavy anti-materiel & autocannon
        else if (p.contains("20x") || p.contains("20mm")) {
            cir.setReturnValue(45.0);
        } else if (p.contains("145x114") || p.contains("14_5")) {
            cir.setReturnValue(36.0);
        } else if (p.contains("50bmg") || p.contains("127x99") || p.contains("50_bmg") || p.contains("127x108") || p.contains("12.7x108")) {
            cir.setReturnValue(24.0);
        }
        // Magnum & heavy sniper
        else if (p.contains("408") || p.contains("338") || p.contains("300wm") || p.contains("300_win")) {
            cir.setReturnValue(14.0);
        } else if (p.contains("127x55") || p.contains("12.7x55")) {
            cir.setReturnValue(12.0);
        }
        // Full-power battle rifle / LMG
        else if (p.contains("762x54") || p.contains("7.62x54") || p.contains("762x51") || p.contains("7.62x51")
            || p.contains("308") || p.contains("3006") || p.contains("30_06") || p.contains("792x57")
            || p.contains("68x51") || p.contains("65") || p.contains("creedmoor")) {
            cir.setReturnValue(11.0);
        }
        // Intermediate rifle
        else if (p.contains("556") || p.contains("5.56") || p.contains("223") || p.contains("545") || p.contains("5.45")
            || p.contains("58x42") || p.contains("762x39") || p.contains("7.62x39") || p.contains("300blk") || p.contains("9x39")) {
            cir.setReturnValue(8.0);
        }
        // PDW
        else if (p.contains("57x28") || p.contains("46x30") || p.contains("5.7") || p.contains("4.6")) {
            cir.setReturnValue(5.0);
        }
        // Shotgun / Pistol / Subsonic
        else if (p.contains("12g") || p.contains("20g") || p.contains("4g") || p.contains("10g") || p.contains("23x75")
            || p.contains("9mm") || p.contains("9x19") || p.contains("9x18") || p.contains("45acp") || p.contains("22lr")
            || full.contains("buckshot")) {
            cir.setReturnValue(1.5);
        }
    }
}
