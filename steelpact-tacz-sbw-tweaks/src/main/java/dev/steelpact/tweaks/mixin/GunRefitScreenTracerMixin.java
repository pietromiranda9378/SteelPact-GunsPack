package dev.steelpact.tweaks.mixin;

import com.tacz.guns.api.item.IGun;
import com.tacz.guns.client.gui.GunRefitScreen;
import dev.steelpact.tweaks.health.TarkovHealthNet;
import dev.steelpact.tweaks.tracer.TracerSettings;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Adds a sleek "TRACER" tab button inside TaCZ's GunRefitScreen (Z menu),
 * letting players pick 5 tracer colors (Amarelo, Branco, Verde, Vermelho, Laranja)
 * and 7 patterns (1/3, 1/5, Últimos 5/10/15, 50% abaixo, Sem tracer) in both
 * Survival and Creative modes.
 */
@Mixin(value = GunRefitScreen.class, remap = false)
public abstract class GunRefitScreenTracerMixin extends Screen {

    @Unique
    private static boolean steelpact$tracerPanelOpen = false;

    @Unique
    private int steelpact$panelX, steelpact$panelY, steelpact$panelW, steelpact$panelH;

    protected GunRefitScreenTracerMixin(Component title) {
        super(title);
    }

    @Inject(method = "m_7856_()V", at = @At("TAIL"))
    private void steelpact$addTracerTabButton(CallbackInfo ci) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) return;
        ItemStack gunStack = player.getMainHandItem();
        IGun iGun = IGun.getIGunOrNull(gunStack);
        if (iGun == null) return;

        ResourceLocation gunId = iGun.getGunId(gunStack);
        ResourceLocation ammoId = null;
        try {
            var opt = com.tacz.guns.api.TimelessAPI.getCommonGunIndex(gunId);
            if (opt.isPresent() && opt.get().getGunData() != null) {
                ammoId = opt.get().getGunData().getAmmoId();
            }
        } catch (Throwable ignored) {}

        TracerSettings.TracerColor curColor = TracerSettings.getColor(gunStack, gunId, ammoId);
        TracerSettings.TracerPattern curPattern = TracerSettings.getPattern(gunStack);

        int toggleX = 12;
        int toggleY = this.height - 30;
        Button tabBtn = Button.builder(
            Component.literal("TRACER: " + (curPattern == TracerSettings.TracerPattern.NONE ? "OFF" : curColor.label)),
            b -> {
                steelpact$tracerPanelOpen = !steelpact$tracerPanelOpen;
                this.init();
            }
        ).bounds(toggleX, toggleY, 108, 18).build();
        this.addRenderableWidget(tabBtn);

        if (!steelpact$tracerPanelOpen) return;

        steelpact$panelW = 196;
        steelpact$panelH = 148;
        steelpact$panelX = 12;
        steelpact$panelY = Math.max(8, toggleY - steelpact$panelH - 6);

        // 5 Color buttons
        int cx = steelpact$panelX + 6;
        int cy = steelpact$panelY + 20;
        TracerSettings.TracerColor[] colors = TracerSettings.TracerColor.values();
        for (int i = 0; i < colors.length; i++) {
            final TracerSettings.TracerColor c = colors[i];
            int bx = cx + (i % 3) * 62;
            int by = cy + (i / 3) * 20;
            String lbl = (c == curColor ? "• " : "") + c.label;
            Button cb = Button.builder(Component.literal(lbl), b -> {
                TracerSettings.setSettings(gunStack, c, curPattern);
                TarkovHealthNet.sendTracerSettings(player.getInventory().selected, c, curPattern);
                this.init();
            }).bounds(bx, by, 59, 17).build();
            this.addRenderableWidget(cb);
        }

        // 7 Pattern buttons
        int py = cy + 54;
        TracerSettings.TracerPattern[] patterns = TracerSettings.TracerPattern.values();
        for (int i = 0; i < patterns.length; i++) {
            final TracerSettings.TracerPattern p = patterns[i];
            int col = i % 2;
            int row = i / 2;
            int bx = cx + col * 93;
            int by = py + row * 17;
            int bw = (i == patterns.length - 1 && col == 0) ? 184 : 90;
            String lbl = (p == curPattern ? "▶ " : "") + p.label;
            Button pb = Button.builder(Component.literal(lbl), b -> {
                TracerSettings.setSettings(gunStack, curColor, p);
                TarkovHealthNet.sendTracerSettings(player.getInventory().selected, curColor, p);
                this.init();
            }).bounds(bx, by, bw, 15).build();
            this.addRenderableWidget(pb);
        }
    }

    @Inject(method = "m_88315_(Lnet/minecraft/client/gui/GuiGraphics;IIF)V", at = @At("HEAD"))
    private void steelpact$renderTracerPanelBg(GuiGraphics gg, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        if (!steelpact$tracerPanelOpen) return;
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) return;
        ItemStack gunStack = player.getMainHandItem();
        IGun iGun = IGun.getIGunOrNull(gunStack);
        if (iGun == null) return;

        ResourceLocation gunId = iGun.getGunId(gunStack);
        TracerSettings.TracerColor curColor = TracerSettings.getColor(gunStack, gunId, null);

        gg.fill(steelpact$panelX, steelpact$panelY, steelpact$panelX + steelpact$panelW, steelpact$panelY + steelpact$panelH, 0xDF10151C);
        gg.renderOutline(steelpact$panelX, steelpact$panelY, steelpact$panelW, steelpact$panelH, 0xFF4FD1C5);
        gg.drawString(this.font, "COR DO TRAÇANTE", steelpact$panelX + 7, steelpact$panelY + 7, 0xFFCBD5E1, false);
        // Live color dot preview
        gg.fill(steelpact$panelX + steelpact$panelW - 22, steelpact$panelY + 6, steelpact$panelX + steelpact$panelW - 8, steelpact$panelY + 16, 0xFF000000 | curColor.rgb);
        gg.renderOutline(steelpact$panelX + steelpact$panelW - 22, steelpact$panelY + 6, 14, 10, 0xFFFFFFFF);
        gg.drawString(this.font, "PADRÃO DO CARREGADOR", steelpact$panelX + 7, steelpact$panelY + 63, 0xFFCBD5E1, false);
    }
}
