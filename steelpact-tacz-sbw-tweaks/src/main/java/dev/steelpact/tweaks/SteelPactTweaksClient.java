package dev.steelpact.tweaks;

import com.mojang.blaze3d.platform.InputConstants;
import dev.steelpact.tweaks.armorer.ArmorerWorkbenchScreen;
import dev.steelpact.tweaks.armorer.BlueprintCatalogScreen;
import dev.steelpact.tweaks.health.MedicalItemClientHandler;
import dev.steelpact.tweaks.health.SuppressionCompatHandler;
import dev.steelpact.tweaks.health.TarkovHealthHandler;
import dev.steelpact.tweaks.health.TarkovHealthScreen;
import dev.steelpact.tweaks.health.VehicleBlackoutClient;
import dev.steelpact.tweaks.missile.MissileClientHandler;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import org.lwjgl.glfw.GLFW;

/**
 * Client-only initialization, keybindings, screens, tooltips, and packet UI hooks.
 * Strictly isolated from SteelPactTweaksMod and common classes so Forge's
 * RuntimeDistCleaner never touches client classes on DEDICATED_SERVER.
 */
public final class SteelPactTweaksClient {

    public static KeyMapping openConfigKey;
    public static KeyMapping openHealthKey;

    private SteelPactTweaksClient() {}

    public static void init(IEventBus modBus) {
        ModLoadingContext.get().registerExtensionPoint(
            ConfigScreenHandler.ConfigScreenFactory.class,
            () -> new ConfigScreenHandler.ConfigScreenFactory((mc, parent) -> new TweaksConfigScreen(parent))
        );
        modBus.addListener(SteelPactTweaksClient::onRegisterKeyMappings);
        modBus.addListener(MedicalItemClientHandler::onRegisterItemDecorations);
        MinecraftForge.EVENT_BUS.addListener(SteelPactTweaksClient::onClientTick);
        MinecraftForge.EVENT_BUS.addListener(SteelPactTweaksClient::onClientPlayerLogout);
        MinecraftForge.EVENT_BUS.addListener(MedicalItemClientHandler::onItemTooltip);
        MinecraftForge.EVENT_BUS.addListener(GunCaliberTooltipHandler::onItemTooltip);
        MinecraftForge.EVENT_BUS.addListener(dev.steelpact.tweaks.ammo.VehicleAmmoTooltipHandler::onItemTooltip);
        MinecraftForge.EVENT_BUS.addListener(RealDeathHandler::onScreenRenderPost);
        MinecraftForge.EVENT_BUS.addListener(VehicleBlackoutClient::onRenderOverlayPost);
        MinecraftForge.EVENT_BUS.addListener(VehicleBlackoutClient::onMovementInput);
        MinecraftForge.EVENT_BUS.addListener(VehicleBlackoutClient::onInteractionKey);
        MinecraftForge.EVENT_BUS.addListener(MissileClientHandler::onClientTick);
        MinecraftForge.EVENT_BUS.addListener(MissileClientHandler::onRenderOverlayPost);
        MinecraftForge.EVENT_BUS.addListener(MissileClientHandler::onGunShootClient);
        MinecraftForge.EVENT_BUS.addListener(TacticalSwayClient::onClientTick);
        MinecraftForge.EVENT_BUS.addListener(TacticalSwayClient::onComputeCameraAngles);
    }

    private static void onRegisterKeyMappings(RegisterKeyMappingsEvent event) {
        openConfigKey = new KeyMapping(
            "key.steelpact_tweaks.open_config",
            KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_F8,
            "Steel Pact Tacz/SBW Tweaks"
        );
        event.register(openConfigKey);
        openHealthKey = new KeyMapping(
            "key.steelpact_tweaks.open_health",
            KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_H,
            "Steel Pact Tacz/SBW Tweaks"
        );
        event.register(openHealthKey);
    }

    private static void onClientPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() != null && event.getEntity().level().isClientSide) {
            TweaksCommonConfig.setServerWeaponImmersionOverride(null);
            MissileClientHandler.resetAllOnLogout();
        }
    }

    private static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        SuppressionCompatHandler.onClientTick();
        TarkovRecoilStandardizer.ensureApplied();
        BallisticsStandardizer.ensureApplied();
        AmmoDebloatManager.ensureApplied();
        GunDebloatManager.ensureApplied();
        RealDeathHandler.onClientTick();
        VehicleBlackoutClient.onClientTick();
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.screen != null) return;
        while (openConfigKey != null && openConfigKey.consumeClick()) {
            mc.setScreen(new TweaksConfigScreen(null));
        }
        while (openHealthKey != null && openHealthKey.consumeClick()) {
            boolean sbwVehicleHConflict = openHealthKey.getKey().getValue() == GLFW.GLFW_KEY_H
                && mc.player.getVehicle() != null
                && mc.player.getVehicle().getClass().getName().startsWith("com.atsuishio.superbwarfare.");
            if (!sbwVehicleHConflict && TarkovHealthHandler.isEnabled()) {
                mc.setScreen(new TarkovHealthScreen());
            }
        }
    }

    public static void triggerBlackout(int fadeInTicks, int holdTicks, int fadeOutTicks) {
        VehicleBlackoutClient.trigger(fadeInTicks, holdTicks, fadeOutTicks);
    }

    public static void grantSuppressionImmunity(int ticks) {
        SuppressionCompatHandler.grantImmunity(ticks);
    }

    public static void openArmorerWorkbench(ItemStack sourceStack) {
        Minecraft.getInstance().setScreen(new ArmorerWorkbenchScreen(sourceStack));
    }

    public static void openBlueprintCatalog() {
        Minecraft.getInstance().setScreen(new BlueprintCatalogScreen());
    }
}
