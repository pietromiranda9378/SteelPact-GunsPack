package dev.steelpact.tweaks;

import com.raiiiden.taczadditions.config.TacZAdditionsConfig;
import com.tacz.guns.config.client.KeyConfig;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraftforge.common.ForgeConfigSpec;
import vn.taczdof.DofSettings;

import java.io.File;

public class TweaksConfigScreen extends Screen {
    private final Screen parent;
    private int activeTab = 0;

    public TweaksConfigScreen(Screen parent) {
        super(Component.literal("Steel Pact Tacz/SBW Tweaks"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        this.clearWidgets();

        int tabW = 90;
        int tabGap = 6;
        int totalTabW = tabW * 3 + tabGap * 2;
        int tabX = (this.width - totalTabW) / 2;
        int tabY = 28;

        addTabButton(tabX, tabY, tabW, "Geral / HUD", 0);
        addTabButton(tabX + tabW + tabGap, tabY, tabW, "TaCZ Overhaul", 1);
        addTabButton(tabX + (tabW + tabGap) * 2, tabY, tabW, "TaCZ Additions", 2);

        int btnWidth = 264;
        int btnHeight = 20;
        int centerX = (this.width - btnWidth) / 2;
        int startY = 56;
        int stepY = 22;

        if (activeTab == 0) {
            addToggle(centerX, startY, btnWidth, btnHeight, "TaCZ: Ocultar Crosshair", TweaksConfig.HIDE_TACZ_CROSSHAIR, TweaksConfig.SPEC);
            addToggle(centerX, startY + stepY, btnWidth, btnHeight, "TaCZ: Ocultar Hitmarker", TweaksConfig.HIDE_TACZ_HITMARKER, TweaksConfig.SPEC);
            addToggle(centerX, startY + stepY * 2, btnWidth, btnHeight, "TaCZ: Ocultar Killfeed", TweaksConfig.HIDE_TACZ_KILLFEED, TweaksConfig.SPEC);
            this.addRenderableWidget(
                CycleButton.onOffBuilder(KeyConfig.HOLD_TO_CRAWL.get())
                    .create(centerX, startY + stepY * 3, btnWidth, btnHeight, Component.literal("TaCZ: Segurar C p/ Deitar"), (btn, val) -> {
                        KeyConfig.HOLD_TO_CRAWL.set(val);
                        KeyConfig.HOLD_TO_CRAWL.save();
                    })
            );

            addToggle(centerX, startY + stepY * 4 + 6, btnWidth, btnHeight, "SBW: Ocultar Crosshair", TweaksConfig.HIDE_SBW_CROSSHAIR, TweaksConfig.SPEC);
            addToggle(centerX, startY + stepY * 5 + 6, btnWidth, btnHeight, "SBW: Ocultar Hitmarker", TweaksConfig.HIDE_SBW_HITMARKER, TweaksConfig.SPEC);
            addToggle(centerX, startY + stepY * 6 + 6, btnWidth, btnHeight, "SBW: Ocultar Killfeed", TweaksConfig.HIDE_SBW_KILLFEED, TweaksConfig.SPEC);

            this.addRenderableWidget(
                CycleButton.<Integer>builder(val -> Component.literal(val == 1 ? "1 (TaCZ Additions)" : "2 (TaCZ Overhaul)"))
                    .withValues(1, 2)
                    .withInitialValue(TweaksCommonConfig.getEffectiveWeaponImmersionSystem())
                    .create(centerX, startY + stepY * 7 + 12, btnWidth, btnHeight, Component.literal("Weapon Immersion System"), (btn, val) -> {
                        TweaksCommonConfig.WEAPON_IMMERSION_SYSTEM.set(val);
                        TweaksCommonConfig.SPEC.save();
                        TweaksCommonConfig.setServerWeaponImmersionOverride(val);
                        TweaksCommonConfig.resetImmersionRuntimeState();
                        if (this.minecraft != null && this.minecraft.getConnection() != null) {
                            dev.steelpact.tweaks.health.TarkovHealthNet.requestImmersionMode(val);
                        }
                    })
            );
        } else if (activeTab == 1) {
            addToggle(centerX, startY, btnWidth, btnHeight, "Overhaul: First Person Body", TweaksConfig.ENABLE_FIRST_PERSON_BODY, TweaksConfig.SPEC);
            addToggle(centerX, startY + stepY, btnWidth, btnHeight, "Overhaul: Gun Durability", TweaksCommonConfig.ENABLE_GUN_DURABILITY, TweaksCommonConfig.SPEC);
            addToggle(centerX, startY + stepY * 2, btnWidth, btnHeight, "Overhaul: Stronger Recoil", TweaksCommonConfig.OVERHAUL_STRONGER_RECOIL, TweaksCommonConfig.SPEC);
            addToggle(centerX, startY + stepY * 3, btnWidth, btnHeight, "Overhaul: Health System", TweaksCommonConfig.OVERHAUL_HEALTH_SYSTEM, TweaksCommonConfig.SPEC);
            addToggle(centerX, startY + stepY * 4, btnWidth, btnHeight, "Overhaul: Stamina", TweaksCommonConfig.OVERHAUL_STAMINA, TweaksCommonConfig.SPEC);
            addToggle(centerX, startY + stepY * 5, btnWidth, btnHeight, "Overhaul: Magazine Retention", TweaksCommonConfig.OVERHAUL_MAGAZINE_RETENTION, TweaksCommonConfig.SPEC);
            addToggle(centerX, startY + stepY * 6, btnWidth, btnHeight, "Overhaul: Physical Item Drops", TweaksConfig.ENABLE_PHYSICAL_ITEM_DROPS, TweaksConfig.SPEC);

            this.addRenderableWidget(
                CycleButton.onOffBuilder(TweaksConfig.ENABLE_PIP_SCOPES.get())
                    .create(centerX, startY + stepY * 7, btnWidth, btnHeight, Component.literal("Overhaul: PiP Scopes"), (btn, val) -> {
                        TweaksConfig.ENABLE_PIP_SCOPES.set(val);
                        TweaksConfig.SPEC.save();
                        syncOverhaulPip(val);
                    })
            );
        } else {
            addToggle(centerX, startY, btnWidth, btnHeight, "Additions: Gun Movement/Sway", TacZAdditionsConfig.CLIENT.enableGunMovement, TacZAdditionsConfig.CLIENT_SPEC);
            addToggle(centerX, startY + stepY, btnWidth, btnHeight, "Additions: Strafe Movement", TacZAdditionsConfig.CLIENT.enableStrafeMovement, TacZAdditionsConfig.CLIENT_SPEC);
            addToggle(centerX, startY + stepY * 3, btnWidth, btnHeight, "Additions: Free Aim in ADS", TacZAdditionsConfig.CLIENT.freeAimAffectAiming, TacZAdditionsConfig.CLIENT_SPEC);
            addToggle(centerX, startY + stepY * 4, btnWidth, btnHeight, "Additions: Scope Hand Reach", TacZAdditionsConfig.CLIENT.variableZoomHandReach, TacZAdditionsConfig.CLIENT_SPEC);
            addToggle(centerX, startY + stepY * 5, btnWidth, btnHeight, "Additions: Laser Dot", TacZAdditionsConfig.CLIENT.enableLaserDot, TacZAdditionsConfig.CLIENT_SPEC);
            addToggle(centerX, startY + stepY * 6, btnWidth, btnHeight, "Additions: Magazine Text HUD", TacZAdditionsConfig.CLIENT.magazineText, TacZAdditionsConfig.CLIENT_SPEC);
        }

        this.addRenderableWidget(
            Button.builder(CommonComponents.GUI_DONE, b -> onClose())
                .bounds(this.width / 2 - 100, startY + stepY * 8 + 18, 200, 20)
                .build()
        );
    }

    private void addTabButton(int x, int y, int w, String label, int tabIndex) {
        String text = (this.activeTab == tabIndex) ? "> " + label + " <" : label;
        Button btn = Button.builder(Component.literal(text), b -> {
            this.activeTab = tabIndex;
            this.init();
        }).bounds(x, y, w, 20).build();
        btn.active = (this.activeTab != tabIndex);
        this.addRenderableWidget(btn);
    }

    private static void syncOverhaulPip(boolean enabled) {
        try {
            File cfgDir = net.minecraftforge.fml.loading.FMLPaths.CONFIGDIR.get().toFile();
            DofSettings s = DofSettings.get(cfgDir);
            s.fakePipEnabled = enabled;
            s.saveNow(cfgDir);
        } catch (Throwable ignored) {
        }
    }

    private void addToggle(int x, int y, int w, int h, String label, ForgeConfigSpec.BooleanValue cfg, ForgeConfigSpec spec) {
        this.addRenderableWidget(
            CycleButton.onOffBuilder(cfg.get())
                .create(x, y, w, h, Component.literal(label), (btn, val) -> {
                    cfg.set(val);
                    spec.save();
                })
        );
    }

    @Override
    public void onClose() {
        TweaksConfig.SPEC.save();
        TweaksCommonConfig.SPEC.save();
        if (this.minecraft != null) {
            this.minecraft.setScreen(this.parent);
        }
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(guiGraphics);
        guiGraphics.drawCenteredString(this.font, this.title, this.width / 2, 10, 0xFFFFFF);
        super.render(guiGraphics, mouseX, mouseY, partialTick);
    }
}
