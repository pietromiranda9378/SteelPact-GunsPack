package dev.steelpact.tweaks.armorer;

import com.tacz.guns.api.item.IGun;
import dev.steelpact.tweaks.SteelPactTweaksMod;
import dev.steelpact.tweaks.armor.SteelPactItems;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Overrides interaction with TaCZ's gun_smith_table blocks so they serve as the
 * SteelPact 3D Armorer Workbench (opening ArmorerWorkbenchScreen instead of
 * TaCZ's crafting table GUI).
 */
@Mod.EventBusSubscriber(modid = SteelPactTweaksMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ArmorerWorkbenchHandler {

    private ArmorerWorkbenchHandler() {
    }

    private static boolean isGunSmithTable(Block block) {
        if (block == null) {
            return false;
        }
        ResourceLocation id = ForgeRegistries.BLOCKS.getKey(block);
        if (id != null && "tacz".equals(id.getNamespace()) && id.getPath().contains("gun_smith_table")) {
            return true;
        }
        return block.getClass().getName().equals("com.tacz.guns.block.AbstractGunSmithTableBlock")
            || block.getClass().getName().startsWith("com.tacz.guns.block.GunSmithTableBlock");
    }

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        Block block = event.getLevel().getBlockState(event.getPos()).getBlock();
        if (!isGunSmithTable(block)) {
            return;
        }
        ItemStack held = event.getEntity().getMainHandItem();
        boolean validGun = !held.isEmpty() && IGun.getIGunOrNull(held) != null;
        boolean validBp = !held.isEmpty() && held.getItem() == SteelPactItems.PRESET_BLUEPRINT.get()
            && PresetBlueprintItem.getGunId(held) != null;

        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);

        if (!validGun && !validBp) {
            if (!event.getLevel().isClientSide()) {
                String msg = (!held.isEmpty() && held.getItem() == SteelPactItems.PRESET_BLUEPRINT.get()
                    && PresetBlueprintItem.isVehicleBlueprint(held))
                    ? "Plantas de ve\u00edculos v\u00e3o direto na Assembly Machine do HBM."
                    : "Segure uma arma TaCZ ou planta de arma para abrir a Bancada de Armeiro.";
                event.getEntity().displayClientMessage(
                    Component.literal(msg).withStyle(ChatFormatting.YELLOW),
                    true
                );
            }
            return;
        }

        if (event.getLevel().isClientSide()) {
            final ItemStack snapshot = held.copy();
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> openClientScreen(snapshot));
        }
    }

    @OnlyIn(Dist.CLIENT)
    private static void openClientScreen(ItemStack sourceStack) {
        Minecraft.getInstance().setScreen(new ArmorerWorkbenchScreen(sourceStack));
    }
}
