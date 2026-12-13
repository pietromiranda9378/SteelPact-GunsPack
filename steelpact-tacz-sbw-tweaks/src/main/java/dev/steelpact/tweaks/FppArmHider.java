package dev.steelpact.tweaks;

import com.tacz.guns.api.item.IGun;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.lang.reflect.Method;

public final class FppArmHider {
    private static Method ownBodyPassMethod;

    private FppArmHider() {}

    public static boolean isHoldingGun(Player player) {
        if (player == null) return false;
        return isGunStack(player.getMainHandItem()) || isGunStack(player.getOffhandItem());
    }

    private static boolean isGunStack(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return false;
        if (IGun.getIGunOrNull(stack) != null) return true;
        String cls = stack.getItem().getClass().getName();
        return cls.startsWith("com.atsuishio.superbwarfare.item.gun.");
    }

    public static boolean isRenderingOwnFppBodyWithGun() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || !mc.options.getCameraType().isFirstPerson()) return false;
        if (!isHoldingGun(mc.player)) return false;
        try {
            if (ownBodyPassMethod == null) {
                Class<?> sb = Class.forName("taczoverhaul.StandaloneBody");
                ownBodyPassMethod = sb.getDeclaredMethod("ownBodyPass95");
                ownBodyPassMethod.setAccessible(true);
            }
            return Boolean.TRUE.equals(ownBodyPassMethod.invoke(null));
        } catch (Throwable ignored) {
            return false;
        }
    }
}
