package dev.steelpact.tweaks;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraftforge.common.ForgeConfigSpec;

public class TweaksConfigScreen extends Screen {
    private final Screen parent;

    public TweaksConfigScreen(Screen parent) {
        super(Component.literal("Steel Pact Tacz/SBW Tweaks"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int btnWidth = 260;
        int btnHeight = 20;
        int centerX = (this.width - btnWidth) / 2;
        int startY = Math.max(24, this.height / 2 - 128);
        int stepY = 22;

        addToggle(centerX, startY, btnWidth, btnHeight, "TaCZ: Ocultar Crosshair", TweaksConfig.HIDE_TACZ_CROSSHAIR, TweaksConfig.SPEC);
        addToggle(centerX, startY + stepY, btnWidth, btnHeight, "TaCZ: Ocultar Hitmarker", TweaksConfig.HIDE_TACZ_HITMARKER, TweaksConfig.SPEC);
        addToggle(centerX, startY + stepY * 2, btnWidth, btnHeight, "TaCZ: Ocultar Killfeed", TweaksConfig.HIDE_TACZ_KILLFEED, TweaksConfig.SPEC);

        addToggle(centerX, startY + stepY * 3 + 6, btnWidth, btnHeight, "SBW: Ocultar Crosshair", TweaksConfig.HIDE_SBW_CROSSHAIR, TweaksConfig.SPEC);
        addToggle(centerX, startY + stepY * 4 + 6, btnWidth, btnHeight, "SBW: Ocultar Hitmarker", TweaksConfig.HIDE_SBW_HITMARKER, TweaksConfig.SPEC);
        addToggle(centerX, startY + stepY * 5 + 6, btnWidth, btnHeight, "SBW: Ocultar Killfeed", TweaksConfig.HIDE_SBW_KILLFEED, TweaksConfig.SPEC);

        addToggle(centerX, startY + stepY * 6 + 12, btnWidth, btnHeight, "Overhaul: First Person Body", TweaksConfig.ENABLE_FIRST_PERSON_BODY, TweaksConfig.SPEC);
        addToggle(centerX, startY + stepY * 7 + 12, btnWidth, btnHeight, "Overhaul: Gun Durability", TweaksCommonConfig.ENABLE_GUN_DURABILITY, TweaksCommonConfig.SPEC);

        this.addRenderableWidget(
            CycleButton.<Integer>builder(val -> Component.literal(val == 1 ? "1 (TaCZ Additions)" : "2 (TaCZ Overhaul)"))
                .withValues(1, 2)
                .withInitialValue(TweaksCommonConfig.WEAPON_IMMERSION_SYSTEM.get())
                .create(centerX, startY + stepY * 8 + 12, btnWidth, btnHeight, Component.literal("Weapon Immersion System"), (btn, val) -> {
                    TweaksCommonConfig.WEAPON_IMMERSION_SYSTEM.set(val);
                    TweaksCommonConfig.SPEC.save();
                })
        );

        this.addRenderableWidget(
            Button.builder(CommonComponents.GUI_DONE, b -> onClose())
                .bounds(this.width / 2 - 100, startY + stepY * 9 + 22, 200, 20)
                .build()
        );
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
        guiGraphics.drawCenteredString(this.font, this.title, this.width / 2, 18, 0xFFFFFF);
        super.render(guiGraphics, mouseX, mouseY, partialTick);
    }
}
