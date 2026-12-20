package dev.steelpact.tweaks;

import com.raiiiden.taczadditions.config.TacZAdditionsConfig;
import com.tacz.guns.config.client.KeyConfig;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraftforge.common.ForgeConfigSpec;
import vn.taczdof.DofSettings;

import java.io.File;
import java.util.Locale;

public class TweaksConfigScreen extends Screen {
    private final Screen parent;
    private int activeTab = 0;
    private int additionsPage = 0;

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
        int tabY = 24;

        addTabButton(tabX, tabY, tabW, "Geral / HUD", 0);
        addTabButton(tabX + tabW + tabGap, tabY, tabW, "TaCZ Overhaul", 1);
        addTabButton(tabX + (tabW + tabGap) * 2, tabY, tabW, "TaCZ Additions", 2);

        int btnWidth = 264;
        int btnHeight = 20;
        int centerX = (this.width - btnWidth) / 2;
        int startY = 52;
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
            initAdditionsTab();
        }

        int doneY = Math.min(this.height - 26, (activeTab == 2 ? 216 : startY + stepY * 8 + 14));
        this.addRenderableWidget(
            Button.builder(CommonComponents.GUI_DONE, b -> onClose())
                .bounds(this.width / 2 - 100, doneY, 200, 20)
                .build()
        );
    }

    private void initAdditionsTab() {
        String[] subNames = {"Free Aim", "Kick/Física", "Hip/ADS", "Strafe/Recuo", "Inércia/Zoom"};
        int subW = 72;
        int subGap = 4;
        int subTotal = subNames.length * subW + (subNames.length - 1) * subGap;
        int subX = (this.width - subTotal) / 2;
        int subY = 48;
        for (int i = 0; i < subNames.length; i++) {
            final int idx = i;
            String label = (additionsPage == i) ? "[" + subNames[i] + "]" : subNames[i];
            Button sb = Button.builder(Component.literal(label), b -> {
                this.additionsPage = idx;
                this.init();
            }).bounds(subX + i * (subW + subGap), subY, subW, 18).build();
            sb.active = (additionsPage != i);
            this.addRenderableWidget(sb);
        }

        int colW = Math.min(182, (this.width - 28) / 2);
        int colGap = 10;
        int leftX = this.width / 2 - colW - colGap / 2;
        int rightX = this.width / 2 + colGap / 2;
        int y0 = 72;
        int rowH = 22;
        int h = 19;

        var c = TacZAdditionsConfig.CLIENT;
        var spec = TacZAdditionsConfig.CLIENT_SPEC;

        switch (additionsPage) {
            case 0 -> { // Free Aim (limites, deadzone, câmera, retorno)
                addToggle(leftX, y0, colW, h, "Free Aim Ativo", c.freeAimEnabled, spec);
                addToggle(rightX, y0, colW, h, "Free Aim no ADS", c.freeAimAffectAiming, spec);

                addSlider(leftX, y0 + rowH, colW, h, "Limite Horiz.", "°", c.freeAimMaxYaw, 0.0, 60.0, 0.5, spec);
                addSlider(rightX, y0 + rowH, colW, h, "Limite Vert.", "°", c.freeAimMaxPitch, 0.0, 60.0, 0.5, spec);

                addSlider(leftX, y0 + rowH * 2, colW, h, "Deadzone H.", "°", c.freeAimDeadzoneYaw, 0.0, 45.0, 0.5, spec);
                addSlider(rightX, y0 + rowH * 2, colW, h, "Deadzone V.", "°", c.freeAimDeadzonePitch, 0.0, 45.0, 0.5, spec);

                addSlider(leftX, y0 + rowH * 3, colW, h, "Intensidade", "x", c.freeAimStrength, 0.0, 5.0, 0.05, spec);
                addSlider(rightX, y0 + rowH * 3, colW, h, "Absorção Câm.", "", c.freeAimCameraAbsorb, 0.0, 1.0, 0.02, spec);

                addSlider(leftX, y0 + rowH * 4, colW, h, "Atraso (Lag)", "", c.freeAimLag, 0.0, 1.0, 0.02, spec);
                addSlider(rightX, y0 + rowH * 4, colW, h, "Suavização", "", c.freeAimSmoothing, 1.0, 60.0, 0.5, spec);

                addSlider(leftX, y0 + rowH * 5, colW, h, "Ret. Deadzone", "", c.freeAimDeadzoneReturn, 0.0, 30.0, 0.25, spec);
                addSlider(rightX, y0 + rowH * 5, colW, h, "Ret. Borda", "", c.freeAimEdgeReturn, 0.0, 30.0, 0.25, spec);
            }
            case 1 -> { // Kick / Física / Extras
                addSlider(leftX, y0, colW, h, "Roll Coupling", "", c.freeAimRollCoupling, -3.0, 3.0, 0.05, spec);
                addSlider(rightX, y0, colW, h, "Max Roll", "°", c.freeAimMaxRoll, 0.0, 45.0, 0.5, spec);

                addSlider(leftX, y0 + rowH, colW, h, "Translate Vis.", "", c.freeAimTranslate, -0.05, 0.05, 0.002, spec);
                addSlider(rightX, y0 + rowH, colW, h, "Fire Kick", "°", c.freeAimFireKick, 0.0, 20.0, 0.1, spec);

                addSlider(leftX, y0 + rowH * 2, colW, h, "Kick Spread", "", c.freeAimFireKickSpread, 0.0, 2.0, 0.05, spec);
                addSlider(rightX, y0 + rowH * 2, colW, h, "Move Infl.", "", c.freeAimMoveInfluence, 0.0, 200.0, 1.0, spec);

                addSlider(leftX, y0 + rowH * 3, colW, h, "Fall Infl.", "", c.freeAimFallInfluence, 0.0, 200.0, 1.0, spec);
                addToggle(rightX, y0 + rowH * 3, colW, h, "Laser Dot", c.enableLaserDot, spec);

                addToggle(leftX, y0 + rowH * 4, colW, h, "Texto Munição", c.magazineText, spec);
                addToggle(rightX, y0 + rowH * 4, colW, h, "Cull Bolhas", c.cullBubbleTrailBehindWater, spec);
            }
            case 2 -> { // Hipfire / ADS
                addToggle(leftX, y0, colW, h, "Movimento Arma", c.enableGunMovement, spec);
                addToggle(rightX, y0, colW, h, "Movimento Strafe", c.enableStrafeMovement, spec);

                addSlider(leftX, y0 + rowH, colW, h, "Hip Yaw Mult", "x", c.hipfireYawMultiplier, -10.0, 10.0, 0.05, spec);
                addSlider(rightX, y0 + rowH, colW, h, "Hip Pitch Mult", "x", c.hipfirePitchMultiplier, -10.0, 10.0, 0.05, spec);

                addSlider(leftX, y0 + rowH * 2, colW, h, "Hip Roll", "x", c.hipfireRollFactor, -10.0, 10.0, 0.05, spec);
                addSlider(rightX, y0 + rowH * 2, colW, h, "ADS Yaw Mult", "x", c.aimingYawMultiplier, -10.0, 10.0, 0.05, spec);

                addSlider(leftX, y0 + rowH * 3, colW, h, "Hip Max Yaw", "°", c.maxHipYaw, 0.0, 45.0, 0.5, spec);
                addSlider(rightX, y0 + rowH * 3, colW, h, "Hip Max Pitch", "°", c.maxHipPitch, 0.0, 45.0, 0.5, spec);

                addSlider(leftX, y0 + rowH * 4, colW, h, "ADS Roll", "x", c.aimingRollFactor, -10.0, 10.0, 0.05, spec);
                addSlider(rightX, y0 + rowH * 4, colW, h, "ADS Max Yaw", "°", c.maxAimYaw, 0.0, 45.0, 0.5, spec);

                addSlider(leftX, y0 + rowH * 5, colW, h, "ADS Max Pitch", "°", c.maxAimPitch, 0.0, 45.0, 0.5, spec);
            }
            case 3 -> { // Strafe / Recuo Visual
                addSlider(leftX, y0, colW, h, "Str. Hip Yaw", "", c.strafeYawMultiplier, -40.0, 40.0, 0.5, spec);
                addSlider(rightX, y0, colW, h, "Str. Hip Roll", "", c.strafeRollMultiplier, -40.0, 40.0, 0.5, spec);

                addSlider(leftX, y0 + rowH, colW, h, "Str. ADS Yaw", "", c.aimStrafeYawMultiplier, -40.0, 40.0, 0.5, spec);
                addSlider(rightX, y0 + rowH, colW, h, "Str. ADS Roll", "", c.aimStrafeRollMultiplier, -40.0, 40.0, 0.5, spec);

                addSlider(leftX, y0 + rowH * 2, colW, h, "Max Str. Yaw", "°", c.maxStrafeYaw, 0.0, 20.0, 0.5, spec);
                addSlider(rightX, y0 + rowH * 2, colW, h, "Max Str. Roll", "°", c.maxStrafeRoll, 0.0, 40.0, 0.5, spec);

                addSlider(leftX, y0 + rowH * 3, colW, h, "Str. Smooth", "", c.strafeSmoothing, 0.01, 1.0, 0.01, spec);
                addSlider(rightX, y0 + rowH * 3, colW, h, "Recoil Vis. X", "", c.recoilVisualX, -10.0, 10.0, 0.1, spec);

                addSlider(leftX, y0 + rowH * 4, colW, h, "Recoil Vis. Y", "", c.recoilVisualY, -10.0, 10.0, 0.1, spec);
                addSlider(rightX, y0 + rowH * 4, colW, h, "Recoil Vis. Z", "", c.recoilVisualZ, -20.0, 20.0, 0.25, spec);

                addSlider(leftX, y0 + rowH * 5, colW, h, "Kick Angle", "°", c.recoilKickAngle, -45.0, 45.0, 0.5, spec);
                addSlider(rightX, y0 + rowH * 5, colW, h, "Kick Pivot", "", c.recoilKickPivot, -2.0, 2.0, 0.05, spec);
            }
            default -> { // Inércia / Zoom Variável
                addSlider(leftX, y0, colW, h, "Drag Smooth", "", c.dragSmoothing, 0.0, 1.0, 0.02, spec);
                addSlider(rightX, y0, colW, h, "Decay Factor", "", c.decayFactor, 0.0, 1.0, 0.02, spec);

                addSlider(leftX, y0 + rowH, colW, h, "Momentum", "", c.momentumFactor, 0.0, 1.0, 0.02, spec);
                addSlider(rightX, y0 + rowH, colW, h, "Roll Sens.", "", c.rollSensitivity, -10.0, 10.0, 0.1, spec);

                addSlider(leftX, y0 + rowH * 2, colW, h, "Max Tilt", "°", c.maxTiltAngle, 0.0, 180.0, 1.0, spec);
                addSlider(rightX, y0 + rowH * 2, colW, h, "Zoom Scroll", "", c.variableZoomScrollSensitivity, 0.01, 1.0, 0.01, spec);

                addToggle(leftX, y0 + rowH * 3, colW, h, "Inverter Zoom", c.variableZoomInvertScroll, spec);
                addSlider(rightX, y0 + rowH * 3, colW, h, "Zoom Smooth", "", c.variableZoomSmoothingSpeed, 0.05, 1.0, 0.02, spec);

                addSlider(leftX, y0 + rowH * 4, colW, h, "Detent Snap", "", c.variableZoomDetentSnapRange, 0.0, 0.5, 0.01, spec);
                addSlider(rightX, y0 + rowH * 4, colW, h, "Detent Break", "", c.variableZoomDetentBreakout, 0.0, 1.0, 0.02, spec);

                addToggle(leftX, y0 + rowH * 5, colW, h, "Hand Reach", c.variableZoomHandReach, spec);
            }
        }
    }

    private void addSlider(int x, int y, int w, int h, String label, String unit, ForgeConfigSpec.DoubleValue cfg,
                           double min, double max, double step, ForgeConfigSpec spec) {
        double current = Mth.clamp(cfg.get(), min, max);
        double norm = (max <= min) ? 0.0 : (current - min) / (max - min);
        this.addRenderableWidget(new ConfigSlider(x, y, w, h, label, unit, cfg, min, max, step, spec, norm));
    }

    private static final class ConfigSlider extends AbstractSliderButton {
        private final String label;
        private final String unit;
        private final ForgeConfigSpec.DoubleValue cfg;
        private final double min;
        private final double max;
        private final double step;
        private final ForgeConfigSpec spec;

        ConfigSlider(int x, int y, int w, int h, String label, String unit, ForgeConfigSpec.DoubleValue cfg,
                     double min, double max, double step, ForgeConfigSpec spec, double initialNorm) {
            super(x, y, w, h, Component.empty(), Mth.clamp(initialNorm, 0.0, 1.0));
            this.label = label;
            this.unit = unit;
            this.cfg = cfg;
            this.min = min;
            this.max = max;
            this.step = step;
            this.spec = spec;
            updateMessage();
        }

        private double snappedValue() {
            double raw = min + this.value * (max - min);
            if (step > 0.0) {
                raw = Math.round(raw / step) * step;
            }
            return Mth.clamp(raw, min, max);
        }

        @Override
        protected void updateMessage() {
            double v = snappedValue();
            String fmt;
            if (step < 0.01) fmt = String.format(Locale.ROOT, "%.3f", v);
            else if (step < 0.1) fmt = String.format(Locale.ROOT, "%.2f", v);
            else fmt = String.format(Locale.ROOT, "%.1f", v);
            this.setMessage(Component.literal(label + ": " + fmt + unit));
        }

        @Override
        protected void applyValue() {
            cfg.set(snappedValue());
            spec.save();
        }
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
        try {
            TacZAdditionsConfig.CLIENT_SPEC.save();
        } catch (Throwable ignored) {
        }
        if (this.minecraft != null) {
            this.minecraft.setScreen(this.parent);
        }
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(guiGraphics);
        guiGraphics.drawCenteredString(this.font, this.title, this.width / 2, 8, 0xFFFFFF);
        super.render(guiGraphics, mouseX, mouseY, partialTick);
    }
}
