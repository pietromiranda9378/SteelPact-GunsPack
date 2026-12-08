package dev.steelpact.tweaks.compat;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.fml.LogicalSide;

public class DummyGunFirePostEvent extends Event {
    public DummyGunFirePostEvent() {}

    public LogicalSide getLogicalSide() {
        return LogicalSide.CLIENT;
    }

    public LivingEntity getShooter() {
        return null;
    }

    public ItemStack getGunItemStack() {
        return ItemStack.EMPTY;
    }
}
