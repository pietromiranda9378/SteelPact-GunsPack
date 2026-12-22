package dev.steelpact.tweaks.armorer;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.api.item.attachment.AttachmentType;
import com.tacz.guns.api.item.builder.AttachmentItemBuilder;
import com.tacz.guns.api.item.builder.GunItemBuilder;
import com.tacz.guns.resource.index.CommonAttachmentIndex;
import com.tacz.guns.resource.index.CommonGunIndex;
import com.tacz.guns.resource.pojo.data.gun.BulletData;
import com.tacz.guns.resource.pojo.data.gun.GunData;
import com.tacz.guns.resource.pojo.data.gun.GunRecoilKeyFrame;
import com.tacz.guns.resource.pojo.data.gun.InaccuracyType;
import dev.steelpact.tweaks.AttachmentDebloatManager;
import dev.steelpact.tweaks.HostAttachmentVariantManager;
import dev.steelpact.tweaks.WeaponDesignationHandler;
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
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/**
 * Interactive 3D Armorer Workbench GUI (replaces TaCZ's gun_smith_table screen).
 *
 * Features:
 * - 360-degree interactive 3D weapon preview with live attachments & host variants
 * - Real-time stats panel (caliber, damage, RPM, muzzle velocity, weight, ADS time, accuracy, recoil)
 * - Realistic attachment selector filtered by allow_attachments & AttachmentDebloatManager
 * - National Designation & Origin inputs (works even with zero attachments)
 * - Generates physical steelpact_tweaks:preset_blueprint without consuming the prototype
 */
@OnlyIn(Dist.CLIENT)
public class ArmorerWorkbenchScreen extends Screen {

    private static final AttachmentType[] SLOT_TYPES = {
        AttachmentType.SCOPE,
        AttachmentType.MUZZLE,
        AttachmentType.STOCK,
        AttachmentType.GRIP,
        AttachmentType.LASER,
        AttachmentType.EXTENDED_MAG
    };

    private static final String[] SLOT_LABELS = {
        "MIRA", "CANO", "CORONHA", "GRIP", "LASER", "PENTE"
    };

    private final ResourceLocation gunId;
    private final String baseName;
    private final EnumMap<AttachmentType, ResourceLocation> selectedAttachments = new EnumMap<>(AttachmentType.class);
    private ItemStack previewStack = ItemStack.EMPTY;

    private int activeSlotIndex = 0;
    private final EnumMap<AttachmentType, List<ResourceLocation>> compatibleCache = new EnumMap<>(AttachmentType.class);
    private int listScroll = 0;

    private float modelYaw = -35.0F;
    private float modelPitch = 10.0F;
    private float modelZoom = 1.0F;
    private boolean dragging = false;
    private boolean autoRotate = false;

    private EditBox designationBox;
    private EditBox originBox;
    private String initialDesignation = "";
    private String initialOrigin = "";

    // Layout bounds
    private int vpX, vpY, vpW, vpH;
    private int panelX, panelY, panelW, panelH;

    public ArmorerWorkbenchScreen(ItemStack sourceStack) {
        super(Component.literal("Bancada de Armeiro — SteelPact"));
        if (sourceStack.getItem() == SteelPactItems.PRESET_BLUEPRINT.get()) {
            this.gunId = PresetBlueprintItem.getGunId(sourceStack);
            this.baseName = PresetBlueprintItem.getBaseName(sourceStack).isBlank()
                ? (this.gunId != null ? this.gunId.toString() : "Desconhecida")
                : PresetBlueprintItem.getBaseName(sourceStack);
            this.selectedAttachments.putAll(PresetBlueprintItem.getAttachments(sourceStack));
            this.initialDesignation = PresetBlueprintItem.getDesignation(sourceStack);
            this.initialOrigin = PresetBlueprintItem.getOrigin(sourceStack);
        } else {
            IGun iGun = IGun.getIGunOrNull(sourceStack);
            this.gunId = iGun != null ? iGun.getGunId(sourceStack) : null;
            if (sourceStack.hasTag() && sourceStack.getTag().contains(WeaponDesignationHandler.NBT_BASE_NAME)) {
                this.baseName = sourceStack.getTag().getString(WeaponDesignationHandler.NBT_BASE_NAME);
            } else {
                this.baseName = sourceStack.getItem().getName(sourceStack).getString();
            }
            if (sourceStack.hasCustomHoverName()) {
                this.initialDesignation = sourceStack.getHoverName().getString();
            }
            if (sourceStack.hasTag() && sourceStack.getTag().contains(WeaponDesignationHandler.NBT_ORIGIN)) {
                this.initialOrigin = sourceStack.getTag().getString(WeaponDesignationHandler.NBT_ORIGIN);
            }
            if (iGun != null) {
                for (AttachmentType t : SLOT_TYPES) {
                    ResourceLocation aid = iGun.getAttachmentId(sourceStack, t);
                    if (aid != null && !aid.getPath().isEmpty() && !"empty".equals(aid.getPath())) {
                        this.selectedAttachments.put(t, aid);
                    }
                }
            }
        }
        rebuildCompatibleLists();
        rebuildPreviewStack();
    }

    private void rebuildCompatibleLists() {
        compatibleCache.clear();
        if (gunId == null) {
            return;
        }
        ItemStack bare = GunItemBuilder.create().setId(gunId).build();
        IGun iGun = IGun.getIGunOrNull(bare);
        if (iGun == null) {
            return;
        }
        for (AttachmentType t : SLOT_TYPES) {
            List<ResourceLocation> list = new ArrayList<>();
            if (iGun.allowAttachmentType(bare, t)) {
                for (Map.Entry<ResourceLocation, CommonAttachmentIndex> entry : TimelessAPI.getAllCommonAttachmentIndex()) {
                    ResourceLocation attId = entry.getKey();
                    if (AttachmentDebloatManager.isHiddenAttachment(attId)) {
                        continue;
                    }
                    if (entry.getValue().getType() != t) {
                        continue;
                    }
                    ItemStack attStack = AttachmentItemBuilder.create().setId(attId).build();
                    if (iGun.allowAttachment(bare, attStack)) {
                        list.add(attId);
                    }
                }
                list.sort(Comparator.comparing(ResourceLocation::toString));
            }
            compatibleCache.put(t, list);
        }
    }

    private void rebuildPreviewStack() {
        if (gunId == null) {
            previewStack = ItemStack.EMPTY;
            return;
        }
        ItemStack gun = GunItemBuilder.create().setId(gunId).build();
        IGun iGun = IGun.getIGunOrNull(gun);
        if (iGun != null) {
            for (Map.Entry<AttachmentType, ResourceLocation> e : selectedAttachments.entrySet()) {
                ItemStack att = AttachmentItemBuilder.create().setId(e.getValue()).build();
                if (iGun.allowAttachment(gun, att)) {
                    iGun.installAttachment(gun, att);
                }
            }
        }
        previewStack = gun;
    }

    @Override
    protected void init() {
        super.init();
        int pad = 12;
        panelW = Math.min(220, Math.max(180, this.width / 3));
        panelX = this.width - panelW - pad;
        panelY = 30;
        panelH = this.height - 92;

        vpX = pad;
        vpY = 30;
        vpW = panelX - pad * 2;
        vpH = this.height - 92;

        int barY = this.height - 52;
        int fieldW = Math.max(110, (this.width - 280) / 2);

        String curDes = designationBox != null ? designationBox.getValue() : initialDesignation;
        String curOri = originBox != null ? originBox.getValue() : initialOrigin;

        designationBox = new EditBox(this.font, pad, barY + 14, fieldW, 18, Component.literal("Designação"));
        designationBox.setMaxLength(40);
        designationBox.setValue(curDes);
        designationBox.setHint(Component.literal("Ex.: PM md. 63 / M70B1").withStyle(ChatFormatting.DARK_GRAY));
        addRenderableWidget(designationBox);

        originBox = new EditBox(this.font, pad + fieldW + 10, barY + 14, fieldW, 18, Component.literal("Origem"));
        originBox.setMaxLength(40);
        originBox.setValue(curOri);
        originBox.setHint(Component.literal("Ex.: Rep. de Valéria").withStyle(ChatFormatting.DARK_GRAY));
        addRenderableWidget(originBox);

        addRenderableWidget(Button.builder(Component.literal("Gerar Blueprint de Preset"), b -> generateBlueprint())
            .bounds(this.width - pad - 165, barY + 12, 165, 22)
            .build());

        // Slot tabs across top of right panel
        int tabW = panelW / 3;
        for (int i = 0; i < SLOT_TYPES.length; i++) {
            final int idx = i;
            int col = i % 3;
            int row = i / 3;
            addRenderableWidget(Button.builder(Component.literal(SLOT_LABELS[i]), b -> {
                activeSlotIndex = idx;
                listScroll = 0;
            }).bounds(panelX + col * tabW, panelY + 96 + row * 18, tabW - 1, 17).build());
        }

        // Auto-rotate button in top-right of 3D viewport
        addRenderableWidget(Button.builder(Component.literal("360° Auto"), b -> autoRotate = !autoRotate)
            .bounds(vpX + vpW - 68, vpY + 6, 62, 16)
            .build());
    }

    private void generateBlueprint() {
        if (gunId == null) {
            return;
        }
        String des = designationBox != null ? designationBox.getValue().trim() : "";
        String ori = originBox != null ? originBox.getValue().trim() : "";
        TarkovHealthNet.CHANNEL.sendToServer(
            new TarkovHealthNet.CreatePresetBlueprintPacket(gunId, baseName, des, ori, selectedAttachments)
        );
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) {
            mc.player.displayClientMessage(
                Component.literal("Blueprint de Preset gerado" + (des.isBlank() ? "!" : ": " + des + "!"))
                    .withStyle(ChatFormatting.GREEN),
                true
            );
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (super.mouseClicked(mouseX, mouseY, button)) {
            return true;
        }
        if (button == 0 && mouseX >= vpX && mouseX <= vpX + vpW && mouseY >= vpY && mouseY <= vpY + vpH) {
            dragging = true;
            autoRotate = false;
            return true;
        }
        // Check attachment list clicks
        int listX = panelX + 4;
        int listY = panelY + 136;
        int listW = panelW - 8;
        int listH = panelH - 140;
        if (button == 0 && mouseX >= listX && mouseX <= listX + listW && mouseY >= listY && mouseY <= listY + listH) {
            int rowH = 14;
            int idx = (int) ((mouseY - listY) / rowH) + listScroll;
            AttachmentType type = SLOT_TYPES[activeSlotIndex];
            if (idx == 0) {
                selectedAttachments.remove(type);
                rebuildPreviewStack();
                return true;
            }
            List<ResourceLocation> items = compatibleCache.getOrDefault(type, List.of());
            int attIdx = idx - 1;
            if (attIdx >= 0 && attIdx < items.size()) {
                selectedAttachments.put(type, items.get(attIdx));
                rebuildPreviewStack();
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
        if (dragging && button == 0) {
            modelYaw += (float) dragX * 0.9F;
            modelPitch = Mth.clamp(modelPitch - (float) dragY * 0.6F, -65.0F, 65.0F);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        if (mouseX >= vpX && mouseX <= vpX + vpW && mouseY >= vpY && mouseY <= vpY + vpH) {
            modelZoom = Mth.clamp(modelZoom + (float) delta * 0.12F, 0.5F, 2.2F);
            return true;
        }
        int listY = panelY + 136;
        if (mouseX >= panelX && mouseX <= panelX + panelW && mouseY >= listY && mouseY <= panelY + panelH) {
            AttachmentType type = SLOT_TYPES[activeSlotIndex];
            int total = 1 + compatibleCache.getOrDefault(type, List.of()).size();
            int visible = Math.max(1, (panelH - 140) / 14);
            listScroll = Mth.clamp(listScroll - (int) Math.signum(delta), 0, Math.max(0, total - visible));
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, delta);
    }

    @Override
    public void render(GuiGraphics gg, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(gg);

        if (autoRotate && !dragging) {
            modelYaw += partialTick * 0.8F;
        }

        // Top bar
        gg.fill(0, 0, this.width, 24, 0xCC11161C);
        gg.fill(0, 23, this.width, 24, 0xFF3E8E7E);
        gg.drawString(this.font, "\u2692 BANCADA DE ARMEIRO \u2014 " + baseName, 12, 8, 0xFFE6EDF3, false);

        // 3D Viewport
        gg.fill(vpX, vpY, vpX + vpW, vpY + vpH, 0xAA0D1117);
        gg.renderOutline(vpX, vpY, vpW, vpH, 0xFF2D3748);
        gg.drawString(this.font, "Arraste para girar 360\u00b0 | Scroll = zoom", vpX + 8, vpY + vpH - 14, 0xFF8B949E, false);
        render3DGun(gg, vpX + vpW / 2.0F, vpY + vpH / 2.0F);

        // Right panel: Stats + Attachments
        gg.fill(panelX, panelY, panelX + panelW, panelY + panelH, 0xCC11161C);
        gg.renderOutline(panelX, panelY, panelW, panelH, 0xFF2D3748);
        renderStats(gg, panelX + 6, panelY + 6);
        renderAttachmentList(gg, panelX + 4, panelY + 136, panelW - 8, panelH - 140, mouseX, mouseY);

        // Bottom bar labels
        int barY = this.height - 52;
        gg.fill(0, barY, this.width, this.height, 0xDD11161C);
        gg.fill(0, barY, this.width, barY + 1, 0xFF2D3748);
        gg.drawString(this.font, "Designa\u00e7\u00e3o Nacional:", 12, barY + 4, 0xFF9FB1C1, false);
        int fieldW = Math.max(110, (this.width - 280) / 2);
        gg.drawString(this.font, "Origem / Fac\u00e7\u00e3o:", 12 + fieldW + 10, barY + 4, 0xFF9FB1C1, false);

        super.render(gg, mouseX, mouseY, partialTick);
    }

    private void render3DGun(GuiGraphics gg, float cx, float cy) {
        if (previewStack.isEmpty()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        float scale = Math.min(vpW, vpH) * 0.62F * modelZoom;

        PoseStack ps = gg.pose();
        ps.pushPose();
        ps.translate(cx, cy, 200.0F);
        ps.scale(scale, -scale, scale);
        ps.mulPose(Axis.XP.rotationDegrees(modelPitch));
        ps.mulPose(Axis.YP.rotationDegrees(modelYaw));

        Lighting.setupForEntityInInventory();
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
        HostAttachmentVariantManager.pushHostGun(previewStack);
        try {
            mc.getItemRenderer().renderStatic(
                previewStack,
                ItemDisplayContext.FIXED,
                0xF000F0,
                OverlayTexture.NO_OVERLAY,
                ps,
                buffers,
                mc.level,
                0
            );
            buffers.endBatch();
        } finally {
            HostAttachmentVariantManager.popHostGun();
        }
        Lighting.setupFor3DItems();
        ps.popPose();
        RenderSystem.enableDepthTest();
    }

    private void renderStats(GuiGraphics gg, int x, int y) {
        gg.drawString(this.font, "ESTAT\u00cdSTICAS DA ARMA", x, y, 0xFF5CE1E6, false);
        if (gunId == null) {
            return;
        }
        Optional<CommonGunIndex> opt = TimelessAPI.getCommonGunIndex(gunId);
        if (opt.isEmpty()) {
            gg.drawString(this.font, "Dados indispon\u00edveis", x, y + 12, 0xFF888888, false);
            return;
        }
        GunData data = opt.get().getGunData();
        BulletData bullet = data.getBulletData();

        float totalWeight = data.getWeight();
        for (ResourceLocation attId : selectedAttachments.values()) {
            Optional<CommonAttachmentIndex> att = TimelessAPI.getCommonAttachmentIndex(attId);
            if (att.isPresent()) {
                totalWeight += att.get().getData().getWeight();
            }
        }
        float adsSec = data.getAimTime() * (1.0F + Math.max(0.0F, (totalWeight - data.getWeight()) * 0.08F));
        float dmg = bullet != null ? bullet.getDamageAmount() : 0.0F;
        float speed = bullet != null ? bullet.getSpeed() : 0.0F;
        int rpm = data.getRoundsPerMinute();
        float acc = data.getInaccuracy(InaccuracyType.AIM);
        float recoil = avgPeakRecoil(data.getRecoil() != null ? data.getRecoil().getPitch() : null);
        String ammo = data.getAmmoId() != null ? data.getAmmoId().getPath() : "-";

        int lh = 10;
        gg.drawString(this.font, "Calibre: " + ammo, x, y + lh, 0xFFD0D7DE, false);
        gg.drawString(this.font, String.format(Locale.ROOT, "Dano: %.1f  |  RPM: %d", dmg, rpm), x, y + lh * 2, 0xFFD0D7DE, false);
        gg.drawString(this.font, String.format(Locale.ROOT, "Velocidade: %.0f m/s", speed), x, y + lh * 3, 0xFFD0D7DE, false);
        gg.drawString(this.font, String.format(Locale.ROOT, "Peso: %.2f kg", totalWeight), x, y + lh * 4, 0xFFD0D7DE, false);
        gg.drawString(this.font, String.format(Locale.ROOT, "Ergonomia (ADS): %.2fs", adsSec), x, y + lh * 5, 0xFFA3E635, false);
        gg.drawString(this.font, String.format(Locale.ROOT, "Dispers\u00e3o ADS: %.3f", acc), x, y + lh * 6, 0xFF7DD3FC, false);
        gg.drawString(this.font, String.format(Locale.ROOT, "Recuo Base: %.2f", recoil), x, y + lh * 7, 0xFFFCA5A5, false);
    }

    private static float avgPeakRecoil(GunRecoilKeyFrame[] frames) {
        if (frames == null || frames.length == 0) {
            return 0.0F;
        }
        float max = 0.0F;
        for (GunRecoilKeyFrame f : frames) {
            if (f == null || f.getValue() == null || f.getValue().length == 0) {
                continue;
            }
            for (float v : f.getValue()) {
                if (Math.abs(v) > max) {
                    max = Math.abs(v);
                }
            }
        }
        return max;
    }

    private void renderAttachmentList(GuiGraphics gg, int x, int y, int w, int h, int mouseX, int mouseY) {
        gg.fill(x, y, x + w, y + h, 0x880B0F14);
        gg.renderOutline(x, y, w, h, 0xFF232C38);

        AttachmentType type = SLOT_TYPES[activeSlotIndex];
        List<ResourceLocation> items = compatibleCache.getOrDefault(type, List.of());
        ResourceLocation current = selectedAttachments.get(type);

        int rowH = 14;
        int visible = Math.max(1, h / rowH);
        int total = 1 + items.size();

        for (int i = 0; i < visible; i++) {
            int idx = i + listScroll;
            if (idx >= total) {
                break;
            }
            int ry = y + i * rowH;
            boolean hovered = mouseX >= x && mouseX <= x + w && mouseY >= ry && mouseY <= ry + rowH;
            boolean selected;
            String label;
            if (idx == 0) {
                selected = current == null;
                label = "[ Nenhum / Remover ]";
            } else {
                ResourceLocation id = items.get(idx - 1);
                selected = id.equals(current);
                label = TimelessAPI.getCommonAttachmentIndex(id)
                    .map(a -> Component.translatable(a.getPojo().getName()).getString())
                    .orElse(id.getPath());
            }
            if (selected) {
                gg.fill(x + 1, ry + 1, x + w - 1, ry + rowH - 1, 0xFF1E5650);
            } else if (hovered) {
                gg.fill(x + 1, ry + 1, x + w - 1, ry + rowH - 1, 0xFF222A35);
            }
            if (label.length() > 30) {
                label = label.substring(0, 29) + "\u2026";
            }
            gg.drawString(this.font, label, x + 5, ry + 3, selected ? 0xFF7CF0DC : 0xFFCBD5E1, false);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
