package dev.steelpact.tweaks.manual;

import net.minecraft.client.Minecraft;

public final class FieldManualClientOpener {
    private FieldManualClientOpener() {}

    public static void open() {
        Minecraft.getInstance().setScreen(new FieldManualScreen());
    }
}
