package dev.steelpact.tweaks.armorer;

import dev.steelpact.tweaks.SteelPactTweaksMod;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Overrides right-click interaction on superbwarfare:blueprint_research_table
 * so it acts as the free SteelPact Blueprint Box / Catalog browser.
 */
@Mod.EventBusSubscriber(modid = SteelPactTweaksMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class BlueprintCatalogHandler {

    private BlueprintCatalogHandler() {
    }

    private static boolean isBlueprintBoxBlock(Block block) {
        if (block == null) return false;
        ResourceLocation id = ForgeRegistries.BLOCKS.getKey(block);
        return id != null && "superbwarfare".equals(id.getNamespace()) && "blueprint_research_table".equals(id.getPath());
    }

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        Block block = event.getLevel().getBlockState(event.getPos()).getBlock();
        if (!isBlueprintBoxBlock(block)) {
            return;
        }
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);

        if (event.getLevel().isClientSide()) {
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> BlueprintCatalogHandler::openClientScreen);
        }
    }

    @OnlyIn(Dist.CLIENT)
    private static void openClientScreen() {
        Minecraft.getInstance().setScreen(new BlueprintCatalogScreen());
    }
}
