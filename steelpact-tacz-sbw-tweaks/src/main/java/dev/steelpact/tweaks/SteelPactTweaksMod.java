package dev.steelpact.tweaks;

import com.mojang.blaze3d.platform.InputConstants;
import com.tacz.guns.api.TimelessAPI;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Mod(SteelPactTweaksMod.MOD_ID)
public class SteelPactTweaksMod {
    public static final String MOD_ID = "steelpact_tweaks";
    public static KeyMapping openConfigKey;

    public SteelPactTweaksMod() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, TweaksConfig.SPEC);
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, TweaksCommonConfig.SPEC);

        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        modBus.addListener(EventPriority.LOWEST, this::onBuildCreativeTabContents);
        MinecraftForge.EVENT_BUS.addListener(this::onServerTick);

        if (FMLEnvironment.dist == Dist.CLIENT) {
            ModLoadingContext.get().registerExtensionPoint(
                ConfigScreenHandler.ConfigScreenFactory.class,
                () -> new ConfigScreenHandler.ConfigScreenFactory((mc, parent) -> new TweaksConfigScreen(parent))
            );
            modBus.addListener(this::onRegisterKeyMappings);
            MinecraftForge.EVENT_BUS.addListener(this::onClientTick);
        }
    }

    private void onBuildCreativeTabContents(BuildCreativeModeTabContentsEvent event) {
        if (TimelessAPI.getAllCommonGunIndex().isEmpty() && TimelessAPI.getAllClientGunIndex().isEmpty()) {
            return;
        }
        List<ItemStack> toRemove = new ArrayList<>();
        for (Map.Entry<ItemStack, net.minecraft.world.item.CreativeModeTab.TabVisibility> entry : event.getEntries()) {
            ItemStack stack = entry.getKey();
            if (stack.hasTag() && stack.getTag().contains("MeleeWeaponId")) {
                if ("lrtactical:karambit".equals(stack.getTag().getString("MeleeWeaponId"))) {
                    toRemove.add(stack);
                    continue;
                }
            }
            if (stack.hasTag() && stack.getTag().contains("GunId")) {
                ResourceLocation gunId = ResourceLocation.tryParse(stack.getTag().getString("GunId"));
                if (gunId != null
                        && TimelessAPI.getCommonGunIndex(gunId).isEmpty()
                        && TimelessAPI.getClientGunIndex(gunId).isEmpty()) {
                    toRemove.add(stack);
                }
            }
        }
        for (ItemStack stack : toRemove) {
            event.getEntries().remove(stack);
        }
    }

    private void onRegisterKeyMappings(RegisterKeyMappingsEvent event) {
        openConfigKey = new KeyMapping(
            "key.steelpact_tweaks.open_config",
            KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_F8,
            "Steel Pact Tacz/SBW Tweaks"
        );
        event.register(openConfigKey);
    }

    private void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        TarkovRecoilStandardizer.ensureApplied();
    }

    private void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        TarkovRecoilStandardizer.ensureApplied();
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.screen != null) return;
        while (openConfigKey != null && openConfigKey.consumeClick()) {
            mc.setScreen(new TweaksConfigScreen(null));
        }
    }
}
