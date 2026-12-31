package dev.steelpact.tweaks.manual;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * Illustrated in-game SteelPact Field Manual screen (zero external dependencies).
 * Supports pt_br, pt_pt, en_us, and en_gb via lang translation keys.
 */
public class FieldManualScreen extends Screen {
    private static final ResourceLocation IMG_TACTICS = new ResourceLocation("steelpact_tweaks", "textures/gui/manual/manual_tactics.png");
    private static final ResourceLocation IMG_BALLISTICS = new ResourceLocation("steelpact_tweaks", "textures/gui/manual/manual_ballistics.png");
    private static final ResourceLocation IMG_INDUSTRY = new ResourceLocation("steelpact_tweaks", "textures/gui/manual/manual_industry.png");

    private record Chapter(String key, ResourceLocation banner, int bannerW, int bannerH) {}

    private static final Chapter[] CHAPTERS = new Chapter[] {
        new Chapter("overview", IMG_TACTICS, 512, 288),
        new Chapter("factions", IMG_TACTICS, 512, 288),
        new Chapter("weapons", IMG_BALLISTICS, 512, 200),
        new Chapter("vehicles", IMG_TACTICS, 512, 288),
        new Chapter("industry", IMG_INDUSTRY, 512, 288),
        new Chapter("damage", IMG_BALLISTICS, 512, 200),
        new Chapter("medical", IMG_INDUSTRY, 512, 288),
        new Chapter("uniforms", IMG_INDUSTRY, 512, 288),
    };

    private int selected = 0;
    private double scrollY = 0.0;
    private int contentMaxScroll = 0;

    public FieldManualScreen() {
        super(Component.translatable("manual.steelpact.title"));
    }

    @Override
    protected void init() {
        this.clearWidgets();
        int panelW = Math.min(540, this.width - 28);
        int panelH = Math.min(340, this.height - 28);
        int left = (this.width - panelW) / 2;
        int top = (this.height - panelH) / 2;

        int sidebarW = 136;
        int btnY = top + 34;
        for (int i = 0; i < CHAPTERS.length; i++) {
            final int idx = i;
            Chapter ch = CHAPTERS[i];
            Button b = Button.builder(
                Component.translatable("manual.steelpact.ch." + ch.key + ".tab"),
                btn -> {
                    this.selected = idx;
                    this.scrollY = 0.0;
                    this.rebuildWidgets();
                }
            ).bounds(left + 8, btnY, sidebarW - 16, 20).build();
            b.active = (idx != selected);
            this.addRenderableWidget(b);
            btnY += 23;
        }

        this.addRenderableWidget(
            Button.builder(Component.translatable("gui.done"), btn -> this.onClose())
                .bounds(left + 8, top + panelH - 28, sidebarW - 16, 20)
                .build()
        );
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        this.scrollY = Math.max(0.0, Math.min(contentMaxScroll, this.scrollY - delta * 18.0));
        return true;
    }

    @Override
    public void render(@NotNull GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(g);
        int panelW = Math.min(540, this.width - 28);
        int panelH = Math.min(340, this.height - 28);
        int left = (this.width - panelW) / 2;
        int top = (this.height - panelH) / 2;
        int sidebarW = 136;

        // Main military slate-olive card
        g.fill(left, top, left + panelW, top + panelH, 0xF0151C22);
        g.renderOutline(left, top, panelW, panelH, 0xFF4F6457);
        // Header bar
        g.fill(left + 1, top + 1, left + panelW - 1, top + 28, 0xFF1F2A24);
        g.drawString(this.font, Component.translatable("manual.steelpact.title"), left + 12, top + 10, 0xFFE6B84C, true);
        g.drawString(this.font, Component.translatable("manual.steelpact.subtitle"), left + sidebarW + 10, top + 10, 0xFF8CA095, false);

        // Sidebar divider
        g.fill(left + sidebarW, top + 28, left + sidebarW + 1, top + panelH - 1, 0xFF394B40);

        // Content viewport
        int cx = left + sidebarW + 12;
        int cy = top + 34;
        int cw = panelW - sidebarW - 24;
        int chH = panelH - 44;

        Chapter ch = CHAPTERS[selected];
        g.enableScissor(cx - 2, cy, cx + cw + 4, cy + chH);
        int y = cy - (int) Math.round(scrollY);

        // Chapter Title
        g.drawString(this.font, Component.translatable("manual.steelpact.ch." + ch.key + ".title"), cx, y, 0xFFE6B84C, true);
        y += 14;

        // Chapter Banner Image
        int drawW = Math.min(cw - 4, 340);
        int drawH = Math.max(80, Math.round(drawW * (ch.bannerH / (float) ch.bannerW)));
        if (drawH > 130) {
            drawH = 130;
            drawW = Math.round(drawH * (ch.bannerW / (float) ch.bannerH));
        }
        g.fill(cx - 1, y - 1, cx + drawW + 1, y + drawH + 1, 0xFF3A4A40);
        g.blit(ch.banner, cx, y, 0, 0, drawW, drawH, drawW, drawH);
        y += drawH + 10;

        // Body wrapped paragraphs
        String rawBody = Component.translatable("manual.steelpact.ch." + ch.key + ".body").getString();
        String[] paragraphs = rawBody.split("\\n");
        for (String para : paragraphs) {
            if (para.isEmpty()) {
                y += 6;
                continue;
            }
            int color = para.startsWith("•") || para.startsWith("-") ? 0xFFD6E0DA : 0xFFC5D0CA;
            if (para.startsWith("▸")) {
                color = 0xFFE6B84C;
            }
            List<FormattedCharSequence> lines = this.font.split(Component.literal(para), cw - 6);
            for (FormattedCharSequence line : lines) {
                g.drawString(this.font, line, cx, y, color, false);
                y += 10;
            }
            y += 2;
        }

        int totalH = (y + (int) Math.round(scrollY)) - cy;
        this.contentMaxScroll = Math.max(0, totalH - chH + 12);
        g.disableScissor();

        // Scroll indicator
        if (contentMaxScroll > 0) {
            int barX = left + panelW - 7;
            int barH = Math.max(20, (int) (chH * (chH / (float) totalH)));
            int barY = cy + (int) ((chH - barH) * (scrollY / contentMaxScroll));
            g.fill(barX, cy, barX + 3, cy + chH, 0x55222E28);
            g.fill(barX, barY, barX + 3, barY + barH, 0xFF9EB5A8);
        }

        super.render(g, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
