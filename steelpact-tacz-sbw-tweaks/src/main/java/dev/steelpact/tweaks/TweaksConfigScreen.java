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
        int startY = Math.max(40, this.height / 2 - 96);
        int stepY = 24;

        addToggle(centerX, startY, btnWidth, btnHeight, "TaCZ: Ocultar Crosshair", TweaksConfig.HIDE_TACZ_CROSSHAIR);
        addToggle(centerX, startY + stepY, btnWidth, btnHeight, "TaCZ: Ocultar Hitmarker", TweaksConfig.HIDE_TACZ_HITMARKER);
        addToggle(centerX, startY + stepY * 2, btnWidth, btnHeight, "TaCZ: Ocultar Killfeed", TweaksConfig.HIDE_TACZ_KILLFEED);

        addToggle(centerX, startY + stepY * 3 + 8, btnWidth, btnHeight, "SBW: Ocultar Crosshair", TweaksConfig.HIDE_SBW_CROSSHAIR);
        addToggle(centerX, startY + stepY * 4 + 8, btnWidth, btnHeight, "SBW: Ocultar Hitmarker", TweaksConfig.HIDE_SBW_HITMARKER);
        addToggle(centerX, startY + stepY * 5 + 8, btnWidth, btnHeight, "SBW: Ocultar Killfeed", TweaksConfig.HIDE_SBW_KILLFEED);
        addToggle(centerX, startY + stepY * 6 + 8, btnWidth, btnHeight, "BVP: Vinheta de Gunner", TweaksConfig.BVP_GUNNER_VIGNETTE);

        this.addRenderableWidget(
            Button.builder(CommonComponents.GUI_DONE, b -> onClose())
                .bounds(this.width / 2 - 100, startY + stepY * 7 + 20, 200, 20)
                .build()
        );
    }

    private void addToggle(int x, int y, int w, int h, String label, ForgeConfigSpec.BooleanValue cfg) {
        this.addRenderableWidget(
            CycleButton.onOffBuilder(cfg.get())
                .create(x, y, w, h, Component.literal(label), (btn, val) -> {
                    cfg.set(val);
                    TweaksConfig.SPEC.save();
                })
        );
    }

    @Override
    public void onClose() {
        TweaksConfig.SPEC.save();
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
