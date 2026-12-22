package dev.steelpact.tweaks;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.tacz.guns.api.item.IGun;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.Commands;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;

/**
 * Supports nationalized weapon designations (e.g., "PM md. 63", "M70B1")
 * while keeping the base platform and origin faction clearly visible in tooltips:
 *   Base: <Platform> • Origem: <Faction>
 *
 * Works with zero attachments as well as Armorer Workbench NBT presets.
 */
@Mod.EventBusSubscriber(modid = "steelpact_tweaks", bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class WeaponDesignationHandler {

    public static final String NBT_BASE_NAME = "SteelPactBaseName";
    public static final String NBT_ORIGIN = "SteelPactOrigin";

    private WeaponDesignationHandler() {
    }

    public static void applyDesignation(ItemStack stack, String designation, String origin) {
        if (stack == null || stack.isEmpty()) {
            return;
        }
        CompoundTag tag = stack.getOrCreateTag();
        if (!tag.contains(NBT_BASE_NAME)) {
            String baseName = stack.getItem().getName(stack).getString();
            tag.putString(NBT_BASE_NAME, baseName);
        }
        if (designation != null && !designation.isBlank()) {
            stack.setHoverName(Component.literal(designation.trim()).withStyle(style -> style.withItalic(false)));
        }
        if (origin != null && !origin.isBlank()) {
            tag.putString(NBT_ORIGIN, origin.trim());
        }
    }

    @SubscribeEvent
    public static void onTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        if (stack == null || stack.isEmpty() || !stack.hasTag()) {
            return;
        }
        CompoundTag tag = stack.getTag();
        if (tag == null) {
            return;
        }
        boolean hasBase = tag.contains(NBT_BASE_NAME);
        boolean hasOrigin = tag.contains(NBT_ORIGIN);
        if (!hasBase && !hasOrigin) {
            return;
        }
        if (IGun.getIGunOrNull(stack) == null) {
            return;
        }
        String base = hasBase ? tag.getString(NBT_BASE_NAME) : stack.getItem().getName(stack).getString();
        String origin = hasOrigin ? tag.getString(NBT_ORIGIN) : "";
        String line = origin.isBlank()
                ? ("Base: " + base)
                : ("Base: " + base + " \u2022 Origem: " + origin);
        List<Component> tip = event.getToolTip();
        int insertAt = tip.size() > 1 ? 1 : tip.size();
        tip.add(insertAt, Component.literal(line).withStyle(ChatFormatting.GRAY));
    }

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(
            Commands.literal("steelpact_rename")
                .requires(src -> src.hasPermission(0))
                .then(Commands.argument("designation", StringArgumentType.string())
                    .executes(ctx -> executeRename(ctx.getSource().getPlayerOrException(),
                            StringArgumentType.getString(ctx, "designation"), ""))
                    .then(Commands.argument("origin", StringArgumentType.string())
                        .executes(ctx -> executeRename(ctx.getSource().getPlayerOrException(),
                                StringArgumentType.getString(ctx, "designation"),
                                StringArgumentType.getString(ctx, "origin")))))
        );
    }

    private static int executeRename(Player player, String designation, String origin) {
        ItemStack held = player.getMainHandItem();
        if (held.isEmpty() || IGun.getIGunOrNull(held) == null) {
            player.sendSystemMessage(Component.literal("Segure uma arma TaCZ para definir a designa\u00e7\u00e3o nacional.").withStyle(ChatFormatting.RED));
            return 0;
        }
        applyDesignation(held, designation, origin);
        player.sendSystemMessage(Component.literal("Designa\u00e7\u00e3o aplicada: " + designation
                + (origin.isBlank() ? "" : " (" + origin + ")")).withStyle(ChatFormatting.GREEN));
        return 1;
    }
}
