package dev.steelpact.tweaks.health;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import vn.taczdof.limb.LimbNet;

import java.util.ArrayList;
import java.util.List;

public final class TarkovHealthHud {
    public static final ResourceLocation ICON_LIGHT_BLEED = new ResourceLocation("steelpact_tweaks", "textures/gui/status_effect/light_bleed.png");
    public static final ResourceLocation ICON_HEAVY_BLEED = new ResourceLocation("steelpact_tweaks", "textures/gui/status_effect/heavy_bleed.png");
    public static final ResourceLocation ICON_FRACTURE = new ResourceLocation("steelpact_tweaks", "textures/gui/status_effect/fracture.png");
    public static final ResourceLocation ICON_PAIN = new ResourceLocation("steelpact_tweaks", "textures/gui/status_effect/pain.png");
    public static final ResourceLocation ICON_PAIN_RELIEF = new ResourceLocation("steelpact_tweaks", "textures/gui/status_effect/pain_relief.png");
    public static final ResourceLocation ICON_CONCUSSION = new ResourceLocation("steelpact_tweaks", "textures/gui/status_effect/concussion.png");
    public static final ResourceLocation ICON_FRESH_WOUND = new ResourceLocation("steelpact_tweaks", "textures/gui/status_effect/fresh_wound.png");

    private TarkovHealthHud() {}

    public static void draw(GuiGraphics gg, LimbNet.Snapshot snapshot) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui || mc.player.isCreative() || mc.player.isSpectator()) {
            return;
        }
        if (mc.screen instanceof TarkovHealthScreen) {
            return;
        }

        TarkovLimbStatus status = TarkovHealthNet.clientStatus();
        int x = 10;
        int y = 10;

        // Draw compact 6-part Tarkov silhouette (top-left), scaled +25%
        gg.pose().pushPose();
        gg.pose().translate(x, y, 0);
        gg.pose().scale(1.25f, 1.25f, 1.0f);
        gg.pose().translate(-x, -y, 0);
        // Head (8x8)
        drawLimbRect(gg, x + 9, y, 8, 8, limbColor(status, snapshot, TarkovLimbStatus.HEAD));
        // Thorax / Body (8x12)
        drawLimbRect(gg, x + 9, y + 9, 8, 12, limbColor(status, snapshot, TarkovLimbStatus.BODY));
        // Left Arm (5x12) - viewer's right
        drawLimbRect(gg, x + 18, y + 9, 5, 12, limbColor(status, snapshot, TarkovLimbStatus.LEFT_ARM));
        // Right Arm (5x12) - viewer's left
        drawLimbRect(gg, x + 3, y + 9, 5, 12, limbColor(status, snapshot, TarkovLimbStatus.RIGHT_ARM));
        // Left Leg (4x13) - viewer's right
        drawLimbRect(gg, x + 13, y + 22, 4, 13, limbColor(status, snapshot, TarkovLimbStatus.LEFT_LEG));
        // Right Leg (4x13) - viewer's left
        drawLimbRect(gg, x + 9, y + 22, 4, 13, limbColor(status, snapshot, TarkovLimbStatus.RIGHT_LEG));
        gg.pose().popPose();

        // Grouped status icons next to silhouette with xN badge when count >= 2
        List<EffectBadge> badges = new ArrayList<>();
        int heavy = status.countHeavyBleeds();
        if (heavy > 0) badges.add(new EffectBadge(ICON_HEAVY_BLEED, heavy));
        int light = status.countLightBleeds();
        if (light > 0) badges.add(new EffectBadge(ICON_LIGHT_BLEED, light));
        int frac = status.countFractures();
        if (frac > 0) badges.add(new EffectBadge(ICON_FRACTURE, frac));
        if (status.concussionTicks > 0) badges.add(new EffectBadge(ICON_CONCUSSION, 1));
        if (status.painkillerTicks > 0) {
            badges.add(new EffectBadge(ICON_PAIN_RELIEF, 1));
        } else if (status.isPainActive()) {
            badges.add(new EffectBadge(ICON_PAIN, 1));
        }
        int fresh = status.countFreshWounds();
        if (fresh > 0) badges.add(new EffectBadge(ICON_FRESH_WOUND, fresh));

        int iconX = x + 35;
        int iconY = y;
        Font font = mc.font;
        RenderSystem.enableBlend();
        for (int i = 0; i < badges.size(); i++) {
            EffectBadge b = badges.get(i);
            int bx = iconX + (i % 4) * 14;
            int by = iconY + (i / 4) * 14;
            gg.blit(b.icon, bx, by, 0, 0, 12, 12, 12, 12);
            if (b.count >= 2) {
                String txt = String.valueOf(b.count);
                gg.pose().pushPose();
                gg.pose().translate(bx + 7, by + 6, 200);
                gg.pose().scale(0.65f, 0.65f, 1.0f);
                gg.drawString(font, txt, 0, 0, 0xFFFFFF, true);
                gg.pose().popPose();
            }
        }
        RenderSystem.disableBlend();
    }

    public static int limbColor(TarkovLimbStatus status, LimbNet.Snapshot snapshot, int limb) {
        int hp = status.hp[limb];
        int max = Math.max(1, status.maxHp[limb]);
        if (snapshot != null && hp == TarkovLimbStatus.baseMaxHp(limb)) {
            // Fallback to snapshot percent if client status hasn't synced yet
            int pct = snapshot.health(limb);
            if (pct <= 0) return 0xDD1A1A1A;
            return colorForRatio(pct / 100.0f);
        }
        if (hp <= 0) return 0xDD1A1A1A;
        return colorForRatio((float) hp / (float) max);
    }

    public static int colorForRatio(float ratio) {
        if (ratio >= 0.80f) return 0xDD38C149; // Green
        if (ratio >= 0.55f) return 0xDDE5C92A; // Yellow
        if (ratio >= 0.30f) return 0xDDE87A24; // Orange
        return 0xDDD92B2B; // Red
    }

    public static void drawLimbRect(GuiGraphics gg, int x, int y, int w, int h, int fill) {
        gg.fill(x, y, x + w, y + h, fill);
        int border = 0xAA000000;
        gg.fill(x, y, x + w, y + 1, border);
        gg.fill(x, y + h - 1, x + w, y + h, border);
        gg.fill(x, y, x + 1, y + h, border);
        gg.fill(x + w - 1, y, x + w, y + h, border);
    }

    private record EffectBadge(ResourceLocation icon, int count) {}
}
