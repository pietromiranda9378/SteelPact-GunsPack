package dev.steelpact.tweaks.health;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.List;

public class TarkovHealthScreen extends Screen {
    private static final String[] LIMB_NAMES = {
        "Head", "Thorax", "Left Arm", "Right Arm", "Left Leg", "Right Leg"
    };

    private int selectedLimb = -1;

    public TarkovHealthScreen() {
        super(Component.literal("Health Status"));
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void render(GuiGraphics gg, int mouseX, int mouseY, float partialTick) {
        gg.fill(0, 0, this.width, this.height, 0xA8000000);

        TarkovLimbStatus status = TarkovHealthNet.clientStatus();
        int cx = this.width / 2;
        int cy = this.height / 2;

        // Draw centered large silhouette
        int sx = cx - 22;
        int sy = cy - 90;
        TarkovHealthHud.drawLimbRect(gg, sx + 12, sy, 20, 20, TarkovHealthHud.limbColor(status, null, TarkovLimbStatus.HEAD));
        TarkovHealthHud.drawLimbRect(gg, sx + 10, sy + 24, 24, 46, TarkovHealthHud.limbColor(status, null, TarkovLimbStatus.BODY));
        TarkovHealthHud.drawLimbRect(gg, sx + 38, sy + 24, 14, 46, TarkovHealthHud.limbColor(status, null, TarkovLimbStatus.LEFT_ARM));
        TarkovHealthHud.drawLimbRect(gg, sx - 8, sy + 24, 14, 46, TarkovHealthHud.limbColor(status, null, TarkovLimbStatus.RIGHT_ARM));
        TarkovHealthHud.drawLimbRect(gg, sx + 24, sy + 74, 14, 52, TarkovHealthHud.limbColor(status, null, TarkovLimbStatus.LEFT_LEG));
        TarkovHealthHud.drawLimbRect(gg, sx + 6, sy + 74, 14, 52, TarkovHealthHud.limbColor(status, null, TarkovLimbStatus.RIGHT_LEG));

        // 6 Limb cards positioned around silhouette
        int cardW = 104;
        int cardH = 34;
        int[][] pos = {
            {cx - cardW / 2, sy - 38},          // 0 HEAD
            {cx - cardW / 2, sy + 32},          // 1 BODY (Thorax)
            {cx + 58, sy + 28},                 // 2 LEFT_ARM
            {cx - 58 - cardW, sy + 28},         // 3 RIGHT_ARM
            {cx + 52, sy + 88},                 // 4 LEFT_LEG
            {cx - 52 - cardW, sy + 88}          // 5 RIGHT_LEG
        };

        List<Component> pendingTooltip = null;

        for (int i = 0; i < TarkovLimbStatus.LIMB_COUNT; i++) {
            int bx = pos[i][0];
            int by = pos[i][1];
            boolean hovered = mouseX >= bx && mouseX <= bx + cardW && mouseY >= by && mouseY <= by + cardH;
            boolean selected = (i == selectedLimb);

            gg.fill(bx, by, bx + cardW, by + cardH, 0xCC111317);
            int border = selected ? 0xFFE5C92A : (hovered ? 0xFFFFFFFF : 0xAA6A6F78);
            gg.renderOutline(bx, by, cardW, cardH, border);

            int hp = status.hp[i];
            int max = status.maxHp[i];
            int base = TarkovLimbStatus.baseMaxHp(i);
            String title = LIMB_NAMES[i] + "  " + hp + "/" + max;
            gg.drawString(this.font, title, bx + 4, by + 3, hp <= 0 ? 0xFF888888 : 0xFFFFFFFF, false);

            // Progress bar
            int barX = bx + 4;
            int barY = by + 13;
            int barW = cardW - 8;
            int barH = 5;
            gg.fill(barX, barY, barX + barW, barY + barH, 0xFF2B2E35);
            if (max < base) {
                int lostW = Math.round(barW * (1.0f - (float) max / base));
                gg.fill(barX + barW - lostW, barY, barX + barW, barY + barH, 0xFF121316);
            }
            if (hp > 0) {
                int fillW = Math.max(1, Math.round(barW * ((float) hp / base)));
                int barColor = TarkovHealthHud.colorForRatio((float) hp / Math.max(1, max));
                gg.fill(barX, barY, barX + fillW, barY + barH, barColor | 0xFF000000);
            }

            // Status effect icons under bar
            List<IconInfo> icons = collectLimbIcons(status, i);
            RenderSystem.enableBlend();
            for (int k = 0; k < icons.size(); k++) {
                IconInfo info = icons.get(k);
                int ix = bx + 4 + k * 13;
                int iy = by + 20;
                gg.blit(info.icon, ix, iy, 0, 0, 11, 11, 11, 11);
                if (mouseX >= ix && mouseX <= ix + 11 && mouseY >= iy && mouseY <= iy + 11) {
                    pendingTooltip = info.tooltip;
                }
            }
            RenderSystem.disableBlend();
        }

        // Global player effects (Painkiller / Concussion)
        int gx = cx - 90;
        int gy = sy + 140;
        if (status.painkillerTicks > 0) {
            int secs = status.painkillerTicks / 20;
            String time = String.format("%02d:%02d", secs / 60, secs % 60);
            RenderSystem.enableBlend();
            gg.blit(TarkovHealthHud.ICON_PAIN_RELIEF, gx, gy, 0, 0, 12, 12, 12, 12);
            RenderSystem.disableBlend();
            gg.drawString(this.font, "Painkiller (" + time + ")", gx + 16, gy + 2, 0xFF7CE88C, false);
            gy += 15;
        }
        if (status.concussionTicks > 0) {
            RenderSystem.enableBlend();
            gg.blit(TarkovHealthHud.ICON_CONCUSSION, gx, gy, 0, 0, 12, 12, 12, 12);
            RenderSystem.disableBlend();
            gg.drawString(this.font, "Concussion", gx + 16, gy + 2, 0xFFE8984C, false);
        }

        gg.drawCenteredString(this.font, "Click a limb to target next medical item  |  Press H or ESC to close", cx, this.height - 20, 0xFFAAAAAA);

        if (pendingTooltip != null) {
            gg.renderComponentTooltip(this.font, pendingTooltip, mouseX, mouseY);
        }
        super.render(gg, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (dev.steelpact.tweaks.SteelPactTweaksClient.openHealthKey != null
                && dev.steelpact.tweaks.SteelPactTweaksClient.openHealthKey.matches(keyCode, scanCode)) {
            this.onClose();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            int cx = this.width / 2;
            int sy = this.height / 2 - 90;
            int cardW = 104;
            int cardH = 34;
            int[][] pos = {
                {cx - cardW / 2, sy - 38},
                {cx - cardW / 2, sy + 32},
                {cx + 58, sy + 28},
                {cx - 58 - cardW, sy + 28},
                {cx + 52, sy + 88},
                {cx - 52 - cardW, sy + 88}
            };
            for (int i = 0; i < TarkovLimbStatus.LIMB_COUNT; i++) {
                int bx = pos[i][0];
                int by = pos[i][1];
                if (mouseX >= bx && mouseX <= bx + cardW && mouseY >= by && mouseY <= by + cardH) {
                    selectedLimb = (selectedLimb == i) ? -1 : i;
                    TarkovHealthNet.sendSelectLimb(selectedLimb);
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    private List<IconInfo> collectLimbIcons(TarkovLimbStatus status, int limb) {
        List<IconInfo> list = new ArrayList<>();
        if (status.hasHeavyBleed(limb)) {
            list.add(new IconInfo(TarkovHealthHud.ICON_HEAVY_BLEED, List.of(
                Component.literal("§cHeavy Bleed"),
                Component.literal("§7Can be healed using CAR First Aid Kit")
            )));
        }
        if (status.hasLightBleed(limb)) {
            list.add(new IconInfo(TarkovHealthHud.ICON_LIGHT_BLEED, List.of(
                Component.literal("§cLight Bleed"),
                Component.literal("§7Can be healed using AI-2 or CAR First Aid Kit")
            )));
        }
        if (status.hasFracture(limb)) {
            list.add(new IconInfo(TarkovHealthHud.ICON_FRACTURE, List.of(
                Component.literal("§6Fracture"),
                Component.literal("§7Can be healed using CMS or Surv12 Surgical Kit")
            )));
        }
        if (status.hasFreshWound(limb)) {
            list.add(new IconInfo(TarkovHealthHud.ICON_FRESH_WOUND, List.of(
                Component.literal("§eFresh Wound"),
                Component.literal("§7Recently bandaged injury")
            )));
        }
        if (limb == TarkovLimbStatus.HEAD && status.concussionTicks > 0) {
            list.add(new IconInfo(TarkovHealthHud.ICON_CONCUSSION, List.of(
                Component.literal("§eConcussion"),
                Component.literal("§7Temporary disorientation")
            )));
        }
        if (limb == TarkovLimbStatus.BODY && status.painkillerTicks > 0) {
            list.add(new IconInfo(TarkovHealthHud.ICON_PAIN_RELIEF, List.of(
                Component.literal("§aPainkiller"),
                Component.literal("§7Suppresses pain and limp penalties")
            )));
        } else if (limb == TarkovLimbStatus.BODY && status.isPainActive()) {
            list.add(new IconInfo(TarkovHealthHud.ICON_PAIN, List.of(
                Component.literal("§cPain"),
                Component.literal("§7Relieve with Golden Star, Ibuprofen, or Vaseline")
            )));
        }
        return list;
    }

    private record IconInfo(ResourceLocation icon, List<Component> tooltip) {}
}
