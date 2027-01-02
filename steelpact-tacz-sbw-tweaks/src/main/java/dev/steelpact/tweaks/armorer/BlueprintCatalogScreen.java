package dev.steelpact.tweaks.armorer;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.steelpact.tweaks.armor.SteelPactItems;
import dev.steelpact.tweaks.health.TarkovHealthNet;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.TreeSet;

/**
 * Free Blueprint Box / Catalog browser (overridden superbwarfare:blueprint_research_table).
 *
 * Lets any player search & filter all active TaCZ weapons and SBW/VehiclePack vehicles
 * by category, geopolitical bloc, country, and tier — with interactive 360° preview,
 * real stats, HBM Assembly cost estimate, free blueprint issuance, and a direct button
 * to customize weapons inside the 3D Armorer Workbench.
 */
@OnlyIn(Dist.CLIENT)
public class BlueprintCatalogScreen extends Screen {

    private static final int ROW_H = 18;

    private boolean vehicleTab = false;
    private String searchQuery = "";
    private int catIndex = 0;
    private int blocIndex = 0;
    private int countryIndex = 0;
    private int tierFilter = 0; // 0=Todos, 1..5=T1..T5

    private List<String> categories = List.of("Todos");
    private List<String> blocs = List.of("Todos");
    private List<String> countries = List.of("Todos");
    private List<BlueprintCatalogIndex.CatalogEntry> filtered = List.of();
    private int selectedIndex = 0;
    private int scrollOffset = 0;
    private int costScroll = 0;
    private int lastSelectedCostIdx = -1;
    private int costX, costY, costW, costH;

    private EditBox searchBox;
    private Button gunsTabBtn, vehTabBtn, catBtn, blocBtn, countryBtn, tierBtn;
    private Button autoBtn, issueBtn, workbenchBtn;

    private float modelYaw = -35.0F;
    private float modelPitch = 10.0F;
    private float modelZoom = 1.0F;
    private boolean dragging = false;
    private boolean autoRotate = true;

    private int filterX, filterY, filterW, filterH;
    private int listX, listY, listW, listH;
    private int prevX, prevY, prevW, prevH;

    public BlueprintCatalogScreen() {
        super(Component.literal("Caixa de Blueprints \u2014 SteelPact"));
    }

    @Override
    protected void init() {
        super.init();
        int pad = 6;
        int topH = 26;
        filterX = pad;
        filterY = topH + pad;
        filterW = 112;
        filterH = this.height - topH - pad * 2;

        prevW = Math.max(150, Math.min(220, this.width / 3));
        prevX = this.width - prevW - pad;
        prevY = topH + pad;
        prevH = this.height - topH - pad * 2;

        listX = filterX + filterW + pad;
        listY = topH + pad;
        listW = Math.max(120, prevX - listX - pad);
        listH = this.height - topH - pad * 2;

        // Top tabs & search
        gunsTabBtn = Button.builder(Component.literal("ARMAS"), b -> switchTab(false))
            .bounds(8, 3, 60, 20).build();
        vehTabBtn = Button.builder(Component.literal("VE\u00cdCULOS"), b -> switchTab(true))
            .bounds(72, 3, 72, 20).build();
        this.addRenderableWidget(gunsTabBtn);
        this.addRenderableWidget(vehTabBtn);

        int sx = 152;
        int sw = Math.max(90, this.width - sx - 32);
        searchBox = new EditBox(this.font, sx, 4, sw, 18, Component.literal("Pesquisar"));
        searchBox.setHint(Component.literal("Pesquisar nome, calibre, ID..."));
        searchBox.setMaxLength(48);
        searchBox.setValue(searchQuery);
        searchBox.setResponder(s -> {
            searchQuery = s;
            scrollOffset = 0;
            selectedIndex = 0;
            applyFilter();
        });
        this.addRenderableWidget(searchBox);

        this.addRenderableWidget(Button.builder(Component.literal("X"), b -> this.onClose())
            .bounds(this.width - 26, 3, 20, 20).build());

        // Filter buttons
        int bw = filterW - 8;
        int bx = filterX + 4;
        int by = filterY + 18;
        catBtn = Button.builder(Component.literal("Cat: Todos"), b -> {
            catIndex = (catIndex + 1) % categories.size();
            resetList();
        }).bounds(bx, by, bw, 20).build();
        by += 32;
        blocBtn = Button.builder(Component.literal("Bloco: Todos"), b -> {
            blocIndex = (blocIndex + 1) % blocs.size();
            resetList();
        }).bounds(bx, by, bw, 20).build();
        by += 32;
        countryBtn = Button.builder(Component.literal("Pa\u00eds: Todos"), b -> {
            countryIndex = (countryIndex + 1) % countries.size();
            resetList();
        }).bounds(bx, by, bw, 20).build();
        by += 32;
        tierBtn = Button.builder(Component.literal("Tier: Todos"), b -> {
            tierFilter = (tierFilter + 1) % 6;
            resetList();
        }).bounds(bx, by, bw, 20).build();
        by += 28;
        Button clearBtn = Button.builder(Component.literal("Limpar Filtros"), b -> {
            catIndex = 0;
            blocIndex = 0;
            countryIndex = 0;
            tierFilter = 0;
            searchQuery = "";
            searchBox.setValue("");
            resetList();
        }).bounds(bx, by, bw, 18).build();

        this.addRenderableWidget(catBtn);
        this.addRenderableWidget(blocBtn);
        this.addRenderableWidget(countryBtn);
        this.addRenderableWidget(tierBtn);
        this.addRenderableWidget(clearBtn);

        // Preview controls
        int pbx = prevX + 6;
        int pbw = prevW - 12;
        autoBtn = Button.builder(Component.literal("360\u00b0 Auto: ON"), b -> {
            autoRotate = !autoRotate;
            b.setMessage(Component.literal("360\u00b0 Auto: " + (autoRotate ? "ON" : "OFF")));
        }).bounds(pbx, prevY + 4, pbw, 18).build();
        this.addRenderableWidget(autoBtn);

        issueBtn = Button.builder(Component.literal("EMITIR BLUEPRINT"), b -> issueSelected(false))
            .bounds(pbx, prevY + prevH - 46, pbw, 20).build();
        workbenchBtn = Button.builder(Component.literal("EDITAR ARMAMENTO"), b -> issueSelected(true))
            .bounds(pbx, prevY + prevH - 24, pbw, 18).build();
        this.addRenderableWidget(issueBtn);
        this.addRenderableWidget(workbenchBtn);

        rebuildFilterOptions();
        applyFilter();
        updateTabButtons();
    }

    private void switchTab(boolean toVehicles) {
        if (this.vehicleTab == toVehicles) return;
        this.vehicleTab = toVehicles;
        this.catIndex = 0;
        this.blocIndex = 0;
        this.countryIndex = 0;
        this.tierFilter = 0;
        this.scrollOffset = 0;
        this.selectedIndex = 0;
        this.costScroll = 0;
        this.lastSelectedCostIdx = -1;
        rebuildFilterOptions();
        applyFilter();
        updateTabButtons();
    }

    private void updateTabButtons() {
        gunsTabBtn.active = vehicleTab;
        vehTabBtn.active = !vehicleTab;
        autoBtn.visible = !vehicleTab;
    }

    private void resetList() {
        scrollOffset = 0;
        selectedIndex = 0;
        costScroll = 0;
        lastSelectedCostIdx = -1;
        applyFilter();
    }

    private List<BlueprintCatalogIndex.CatalogEntry> sourceList() {
        return vehicleTab ? BlueprintCatalogIndex.getVehicles() : BlueprintCatalogIndex.getGuns();
    }

    private void rebuildFilterOptions() {
        TreeSet<String> cats = new TreeSet<>();
        TreeSet<String> blcs = new TreeSet<>();
        TreeSet<String> cnts = new TreeSet<>();
        for (BlueprintCatalogIndex.CatalogEntry e : sourceList()) {
            cats.add(e.category);
            blcs.add(e.bloc);
            cnts.add(e.country);
        }
        List<String> cl = new ArrayList<>();
        cl.add("Todos");
        cl.addAll(cats);
        categories = cl;

        List<String> bl = new ArrayList<>();
        bl.add("Todos");
        bl.addAll(blcs);
        blocs = bl;

        List<String> co = new ArrayList<>();
        co.add("Todos");
        co.addAll(cnts);
        countries = co;
    }

    private void applyFilter() {
        String catSel = catIndex > 0 && catIndex < categories.size() ? categories.get(catIndex) : null;
        String blocSel = blocIndex > 0 && blocIndex < blocs.size() ? blocs.get(blocIndex) : null;
        String countrySel = countryIndex > 0 && countryIndex < countries.size() ? countries.get(countryIndex) : null;
        String q = searchQuery.trim().toLowerCase(Locale.ROOT);

        List<BlueprintCatalogIndex.CatalogEntry> out = new ArrayList<>();
        for (BlueprintCatalogIndex.CatalogEntry e : sourceList()) {
            if (catSel != null && !catSel.equals(e.category)) continue;
            if (blocSel != null && !blocSel.equals(e.bloc)) continue;
            if (countrySel != null && !countrySel.equals(e.country)) continue;
            if (tierFilter > 0 && e.tier != tierFilter) continue;
            if (!q.isEmpty()) {
                String hay = (e.name + " " + e.id + " " + e.caliberOrSub + " " + e.country + " " + e.category).toLowerCase(Locale.ROOT);
                if (!hay.contains(q)) continue;
            }
            out.add(e);
        }
        filtered = out;
        if (selectedIndex >= filtered.size()) selectedIndex = Math.max(0, filtered.size() - 1);

        catBtn.setMessage(Component.literal(trimLabel(catSel == null ? "Todos" : catSel, 16)));
        blocBtn.setMessage(Component.literal(trimLabel(blocSel == null ? "Todos" : blocSel, 16)));
        countryBtn.setMessage(Component.literal(trimLabel(countrySel == null ? "Todos" : countrySel, 16)));
        tierBtn.setMessage(Component.literal(tierFilter == 0 ? "Tier: Todos" : ("Tier: T" + tierFilter)));

        boolean hasSel = !filtered.isEmpty();
        issueBtn.active = hasSel;
        workbenchBtn.visible = !vehicleTab;
        workbenchBtn.active = hasSel && !vehicleTab;
    }

    private void issueSelected(boolean openWorkbench) {
        if (filtered.isEmpty() || selectedIndex < 0 || selectedIndex >= filtered.size()) return;
        BlueprintCatalogIndex.CatalogEntry e = filtered.get(selectedIndex);
        Minecraft mc = Minecraft.getInstance();
        if (openWorkbench && !e.isVehicle) {
            ItemStack draftBp = PresetBlueprintItem.createBlueprint(
                e.id, e.name, "", e.country, null, PresetBlueprintItem.resolveBlueprintItem()
            );
            mc.setScreen(new ArmorerWorkbenchScreen(draftBp));
            return;
        }
        TarkovHealthNet.CHANNEL.sendToServer(new TarkovHealthNet.IssueCatalogBlueprintPacket(e.isVehicle, e.id));
        if (mc.player != null) {
            mc.player.displayClientMessage(
                Component.literal("Blueprint emitida: " + e.name + " (gr\u00e1tis)").withStyle(ChatFormatting.AQUA),
                true
            );
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (super.mouseClicked(mouseX, mouseY, button)) return true;
        if (button == 0) {
            int rowStart = listY + 18;
            if (mouseX >= listX && mouseX <= listX + listW && mouseY >= rowStart && mouseY <= listY + listH - 4) {
                int idx = scrollOffset + (int) ((mouseY - rowStart) / ROW_H);
                if (idx >= 0 && idx < filtered.size()) {
                    selectedIndex = idx;
                    return true;
                }
            }
            if (mouseX >= prevX && mouseX <= prevX + prevW && mouseY >= prevY + 24 && mouseY <= prevY + 125) {
                dragging = true;
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        dragging = false;
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (dragging && button == 0 && !vehicleTab) {
            modelYaw += (float) dragX * 0.9F;
            modelPitch = Mth.clamp(modelPitch - (float) dragY * 0.6F, -65.0F, 65.0F);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        if (mouseX >= listX && mouseX <= listX + listW && mouseY >= listY && mouseY <= listY + listH) {
            int visible = Math.max(1, (listH - 22) / ROW_H);
            int max = Math.max(0, filtered.size() - visible);
            scrollOffset = Mth.clamp(scrollOffset - (int) Math.signum(delta) * 2, 0, max);
            return true;
        }
        if (costW > 0 && costH > 0 && mouseX >= costX && mouseX <= costX + costW && mouseY >= costY && mouseY <= costY + costH) {
            if (!filtered.isEmpty() && selectedIndex < filtered.size()) {
                List<HbmRecipeCostBridge.MaterialCost> costs = HbmRecipeCostBridge.getCostsForEntry(filtered.get(selectedIndex));
                int maxRow = HbmRecipeCostBridge.maxScrollRow(costs.size(), 2, costH);
                costScroll = Mth.clamp(costScroll - (int) Math.signum(delta), 0, maxRow);
                return true;
            }
        }
        if (!vehicleTab && mouseX >= prevX && mouseX <= prevX + prevW && mouseY >= prevY && mouseY <= prevY + 140) {
            modelZoom = Mth.clamp(modelZoom + (float) delta * 0.12F, 0.5F, 2.2F);
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, delta);
    }

    @Override
    public void render(GuiGraphics gg, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(gg);
        if (autoRotate && !dragging && !vehicleTab) {
            modelYaw += partialTick * 0.7F;
        }

        // Top bar
        gg.fill(0, 0, this.width, 26, 0xCC11161C);
        gg.fill(0, 25, this.width, 26, 0xFF3E8E7E);

        // Filter panel
        gg.fill(filterX, filterY, filterX + filterW, filterY + filterH, 0xCC11161C);
        gg.renderOutline(filterX, filterY, filterW, filterH, 0xFF2D3748);
        gg.drawString(this.font, "CATEGORIA", filterX + 6, filterY + 7, 0xFF9FB1C1, false);
        gg.drawString(this.font, "BLOCO", filterX + 6, filterY + 39, 0xFF9FB1C1, false);
        gg.drawString(this.font, "PA\u00cdS", filterX + 6, filterY + 71, 0xFF9FB1C1, false);
        gg.drawString(this.font, "TIER", filterX + 6, filterY + 103, 0xFF9FB1C1, false);
        gg.drawString(this.font, "100% GR\u00c1TIS", filterX + 6, filterY + filterH - 22, 0xFF4FD1C5, false);
        gg.drawString(this.font, "Sem RNG / loot", filterX + 6, filterY + filterH - 12, 0xFF8B949E, false);

        // List panel
        gg.fill(listX, listY, listX + listW, listY + listH, 0xCC0D1117);
        gg.renderOutline(listX, listY, listW, listH, 0xFF2D3748);
        String countHdr = (vehicleTab ? "VE\u00cdCULOS: " : "ARMAS: ") + filtered.size();
        gg.drawString(this.font, countHdr, listX + 6, listY + 5, 0xFFE6EDF3, false);

        int rowStart = listY + 18;
        int visible = Math.max(1, (listH - 22) / ROW_H);
        for (int i = 0; i < visible; i++) {
            int idx = scrollOffset + i;
            if (idx >= filtered.size()) break;
            BlueprintCatalogIndex.CatalogEntry e = filtered.get(idx);
            int ry = rowStart + i * ROW_H;
            boolean sel = idx == selectedIndex;
            boolean hov = mouseX >= listX + 2 && mouseX <= listX + listW - 2 && mouseY >= ry && mouseY < ry + ROW_H;
            if (sel) {
                gg.fill(listX + 2, ry, listX + listW - 2, ry + ROW_H - 1, 0xAA264653);
                gg.renderOutline(listX + 2, ry, listW - 4, ROW_H - 1, 0xFF4FD1C5);
            } else if (hov) {
                gg.fill(listX + 2, ry, listX + listW - 2, ry + ROW_H - 1, 0x662D3748);
            }
            int tierCol = tierColor(e.tier);
            String badge = "T" + e.tier;
            gg.drawString(this.font, badge, listX + listW - 20, ry + 5, tierCol, false);
            int maxNameChars = Math.max(10, (listW - 32) / 6);
            String label = trimLabel(e.name, maxNameChars);
            gg.drawString(this.font, label, listX + 6, ry + 5, sel ? 0xFFFFFFFF : 0xFFCBD5E1, false);
        }

        // Preview & info panel
        gg.fill(prevX, prevY, prevX + prevW, prevY + prevH, 0xCC11161C);
        gg.renderOutline(prevX, prevY, prevW, prevH, 0xFF2D3748);

        HbmRecipeCostBridge.MaterialCost hoveredCost = null;
        if (!filtered.isEmpty() && selectedIndex < filtered.size()) {
            if (selectedIndex != lastSelectedCostIdx) {
                lastSelectedCostIdx = selectedIndex;
                costScroll = 0;
            }
            BlueprintCatalogIndex.CatalogEntry e = filtered.get(selectedIndex);
            int boxTop = prevY + 26;
            int boxH = Math.max(66, Math.min(108, prevH - 140));
            gg.fill(prevX + 6, boxTop, prevX + prevW - 6, boxTop + boxH, 0xAA0D1117);
            gg.renderOutline(prevX + 6, boxTop, prevW - 12, boxH, 0xFF2D3748);

            if (!e.isVehicle) {
                render3DGun(gg, e.displayStack, prevX + 7, boxTop + 1, prevX + prevW - 7, boxTop + boxH - 1);
            } else {
                renderVehicleIcon(gg, e.displayStack, prevX + prevW / 2, boxTop + boxH / 2);
            }

            int ty = boxTop + boxH + 6;
            int maxC = Math.max(14, (prevW - 14) / 6);
            gg.drawString(this.font, trimLabel(e.name, maxC), prevX + 7, ty, 0xFFFFFFFF, false);
            ty += 11;
            gg.drawString(this.font, trimLabel(e.category + " \u2022 T" + e.tier, maxC), prevX + 7, ty, tierColor(e.tier), false);
            ty += 10;
            gg.drawString(this.font, trimLabel(e.bloc + " \u2022 " + e.country, maxC), prevX + 7, ty, 0xFF9FB1C1, false);
            ty += 11;
            if (!e.caliberOrSub.isBlank()) {
                gg.drawString(this.font, trimLabel(e.caliberOrSub, maxC), prevX + 7, ty, 0xFFF6AD55, false);
                ty += 11;
            }
            gg.drawString(this.font, trimLabel(e.statsLine1, maxC), prevX + 7, ty, 0xFFE2E8F0, false);
            ty += 10;
            gg.drawString(this.font, trimLabel(e.statsLine2, maxC), prevX + 7, ty, 0xFFE2E8F0, false);
            ty += 12;
            gg.drawString(this.font, "Custo HBM (Assembly):", prevX + 7, ty, 0xFF4FD1C5, false);
            ty += 11;

            costX = prevX + 6;
            costY = ty;
            costW = prevW - 12;
            costH = Math.max(24, (prevY + prevH - 50) - costY);
            gg.fill(costX, costY, costX + costW, costY + costH, 0x880B0F14);
            gg.renderOutline(costX, costY, costW, costH, 0xFF232C38);

            List<HbmRecipeCostBridge.MaterialCost> costs = HbmRecipeCostBridge.getCostsForEntry(e);
            if (!costs.isEmpty()) {
                hoveredCost = HbmRecipeCostBridge.renderMaterialGrid(
                    gg, this.font, costs, costX + 2, costY + 2, costW - 4, costH - 4, 2, costScroll, false, mouseX, mouseY
                );
            } else {
                gg.drawString(this.font, trimLabel(e.costLine, maxC), costX + 4, costY + 6, 0xFFCBD5E1, false);
            }
        } else {
            costW = 0;
            costH = 0;
            gg.drawCenteredString(this.font, "Nenhum resultado", prevX + prevW / 2, prevY + 60, 0xFF8B949E);
        }

        super.render(gg, mouseX, mouseY, partialTick);

        if (hoveredCost != null) {
            gg.renderTooltip(
                this.font,
                Component.literal(hoveredCost.name() + " x" + hoveredCost.totalCount()),
                mouseX,
                mouseY
            );
        }
    }

    private void render3DGun(GuiGraphics gg, ItemStack stack, int minX, int minY, int maxX, int maxY) {
        if (stack == null || stack.isEmpty()) return;
        int innerW = maxX - minX;
        int innerH = maxY - minY;
        if (innerW <= 2 || innerH <= 2) return;
        Minecraft mc = Minecraft.getInstance();
        float cx = minX + innerW / 2.0F;
        float cy = minY + innerH / 2.0F;
        float scale = Math.min(innerW * 0.44F, innerH * 0.68F) * modelZoom;

        gg.flush();
        gg.enableScissor(minX, minY, maxX, maxY);
        PoseStack ps = gg.pose();
        ps.pushPose();
        try {
            ps.translate(cx, cy, 200.0F);
            ps.scale(scale, -scale, scale);
            ps.mulPose(Axis.XP.rotationDegrees(modelPitch));
            ps.mulPose(Axis.YP.rotationDegrees(modelYaw));

            Lighting.setupFor3DItems();
            RenderSystem.enableDepthTest();
            MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
            mc.getItemRenderer().renderStatic(
                stack, ItemDisplayContext.FIXED, 0x00F000F0, OverlayTexture.NO_OVERLAY, ps, buffers, mc.level, 0
            );
            buffers.endBatch();
        } finally {
            gg.disableScissor();
            Lighting.setupForFlatItems();
            ps.popPose();
        }
    }

    private void renderVehicleIcon(GuiGraphics gg, ItemStack stack, int cx, int cy) {
        if (stack == null || stack.isEmpty()) return;
        PoseStack ps = gg.pose();
        ps.pushPose();
        ps.translate(cx - 24, cy - 24, 150.0F);
        ps.scale(3.0F, 3.0F, 1.0F);
        gg.renderItem(stack, 0, 0);
        ps.popPose();
    }

    private static int tierColor(int tier) {
        return switch (tier) {
            case 1 -> 0xFF9AE6B4;
            case 2 -> 0xFF90CDF4;
            case 3 -> 0xFFFBD38D;
            case 4 -> 0xFFFEB2B2;
            default -> 0xFFD6BCFA;
        };
    }

    private static String trimLabel(String s, int maxLen) {
        if (s == null) return "";
        return s.length() <= maxLen ? s : (s.substring(0, Math.max(1, maxLen - 1)) + "\u2026");
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
