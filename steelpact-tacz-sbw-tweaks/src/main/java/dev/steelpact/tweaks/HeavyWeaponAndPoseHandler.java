package dev.steelpact.tweaks;

import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.event.common.GunShootEvent;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.resource.index.CommonGunIndex;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.Locale;
import java.util.UUID;

/**
 * Handles:
 * 1. Rabasya HMGs / automatic launchers (DShK, Mk19, M2 Browning, etc.):
 *    - Heavy movement slowness while held
 *    - Cannot fire standing (must crouch or go prone)
 *    - Low-wall ("mureta" 1-block-high cover) weapon resting recoil reduction
 * 2. Prone recoil reduction for Assault Rifles, LMGs (PKM, M249, etc.), Snipers, and DMRs,
 *    without touching recoil of non-listed HMGs.
 */
public final class HeavyWeaponAndPoseHandler {
    private static final UUID HEAVY_WEAPON_SLOW_UUID = UUID.fromString("9d8c112a-7a91-4b23-9e42-11aa99bb3301");
    private static final AttributeModifier HEAVY_WEAPON_SLOW_MOD = new AttributeModifier(
        HEAVY_WEAPON_SLOW_UUID,
        "SteelPact Heavy Weapon Weight",
        -0.45D,
        AttributeModifier.Operation.MULTIPLY_TOTAL
    );

    private HeavyWeaponAndPoseHandler() {}

    public static boolean isRabasyaHeavyOrAutoLauncher(ResourceLocation gunId) {
        if (gunId == null) return false;
        String ns = gunId.getNamespace().toLowerCase(Locale.ROOT);
        String p = gunId.getPath().toLowerCase(Locale.ROOT);
        if (p.contains("dshk") || p.contains("mk19") || p.contains("m2hb") || p.contains("browning")
            || p.contains("ags17") || p.contains("ags30") || p.contains("kord") || p.contains("nsv")) {
            return true;
        }
        if ("rcp".equals(ns) || "kpp".equals(ns)) {
            return TimelessAPI.getCommonGunIndex(gunId)
                .map(idx -> "mg".equalsIgnoreCase(idx.getType()) || p.contains("mk19") || p.contains("qlz"))
                .orElse(false);
        }
        return false;
    }

    public static boolean isOtherHmg(ResourceLocation gunId) {
        if (gunId == null) return false;
        String p = gunId.getPath().toLowerCase(Locale.ROOT);
        return p.contains("m2hb") || p.contains("dshk") || p.contains("kord") || p.contains("nsv")
            || p.contains("browning") || p.contains("m1919") || p.contains("vickers")
            || p.contains("maxim") || p.contains("mg42") || p.contains("127") || p.contains("145");
    }

    public static boolean isCrouchingOrProne(LivingEntity entity) {
        if (entity == null) return false;
        return entity.isCrouching()
            || entity.isVisuallyCrawling()
            || entity.getPose() == Pose.SWIMMING
            || entity.getPose() == Pose.CROUCHING;
    }

    public static boolean isProne(LivingEntity entity) {
        if (entity == null) return false;
        return entity.isVisuallyCrawling() || entity.getPose() == Pose.SWIMMING;
    }

    /**
     * Checks whether the player is crouched/prone facing a 1-block-high wall ("mureta")
     * directly in front of them: solid/collidable block at chest/waist level and air/open space above it.
     */
    public static boolean isRestingOnLowWall(Player player) {
        if (player == null || !isCrouchingOrProne(player)) return false;
        Level level = player.level();
        Vec3 look = player.getLookAngle();
        double horizLen = Math.hypot(look.x, look.z);
        if (horizLen < 1.0e-4) return false;
        double dx = look.x / horizLen;
        double dz = look.z / horizLen;

        for (double dist : new double[] {0.75, 1.15}) {
            double tx = player.getX() + dx * dist;
            double tz = player.getZ() + dz * dist;
            BlockPos wallPos = BlockPos.containing(tx, player.getY() + 0.55, tz);
            BlockPos abovePos = wallPos.above();
            BlockState wallState = level.getBlockState(wallPos);
            BlockState aboveState = level.getBlockState(abovePos);
            if (!wallState.getCollisionShape(level, wallPos).isEmpty()
                && aboveState.getCollisionShape(level, abovePos).isEmpty()) {
                return true;
            }
        }
        return false;
    }

    public static void updateHeavyWeaponSlowness(Player player) {
        if (player == null || player.level().isClientSide()) return;
        AttributeInstance attr = player.getAttribute(Attributes.MOVEMENT_SPEED);
        if (attr == null) return;

        boolean holdingHeavy = isHoldingRabasyaHeavy(player.getMainHandItem()) || isHoldingRabasyaHeavy(player.getOffhandItem());
        boolean hasMod = attr.getModifier(HEAVY_WEAPON_SLOW_UUID) != null;

        if (holdingHeavy && !hasMod) {
            attr.addTransientModifier(HEAVY_WEAPON_SLOW_MOD);
        } else if (!holdingHeavy && hasMod) {
            attr.removeModifier(HEAVY_WEAPON_SLOW_UUID);
        }
    }

    private static boolean isHoldingRabasyaHeavy(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return false;
        IGun gun = IGun.getIGunOrNull(stack);
        if (gun == null) return false;
        return isRabasyaHeavyOrAutoLauncher(gun.getGunId(stack));
    }

    public static void onGunShoot(GunShootEvent event) {
        LivingEntity shooter = event.getShooter();
        if (!(shooter instanceof Player player)) return;
        ItemStack stack = event.getGunItemStack();
        IGun gun = IGun.getIGunOrNull(stack);
        if (gun == null) return;

        ResourceLocation gunId = gun.getGunId(stack);
        if (isRabasyaHeavyOrAutoLauncher(gunId) && !isCrouchingOrProne(player)) {
            event.setCanceled(true);
            if (event.getLogicalSide().isClient()) {
                player.displayClientMessage(
                    Component.literal("Agache (Shift) ou deite para atirar com esta arma pesada!")
                        .withStyle(ChatFormatting.RED),
                    true
                );
            }
        }
    }

    public static float getDynamicRecoilMultiplier(Player player) {
        if (player == null) return 1.0f;
        ItemStack stack = player.getMainHandItem();
        IGun gun = IGun.getIGunOrNull(stack);
        if (gun == null) return 1.0f;

        ResourceLocation gunId = gun.getGunId(stack);
        if (gunId == null) return 1.0f;

        if (isRabasyaHeavyOrAutoLauncher(gunId)) {
            if (isRestingOnLowWall(player)) {
                return 0.42f; // Supported on 1-block-high cover ("mureta")
            }
            if (isProne(player)) {
                return 0.50f;
            }
            return 1.0f;
        }

        // Do NOT touch recoil of other HMGs
        if (isOtherHmg(gunId)) {
            return 1.0f;
        }

        // Prone recoil reduction for ARs, LMGs (PKM, M249, etc.), Snipers, and DMRs
        if (isProne(player)) {
            String type = TimelessAPI.getCommonGunIndex(gunId)
                .map(CommonGunIndex::getType)
                .orElse("")
                .toLowerCase(Locale.ROOT);
            if ("rifle".equals(type) || "mg".equals(type) || "sniper".equals(type)) {
                return 0.40f;
            }
        }
        return 1.0f;
    }
}
