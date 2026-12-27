package dev.steelpact.tweaks;

import com.mojang.blaze3d.platform.InputConstants;
import com.tacz.guns.api.TimelessAPI;
import dev.steelpact.tweaks.armor.BallisticArmorHandler;
import dev.steelpact.tweaks.armor.SteelPactItems;
import dev.steelpact.tweaks.health.MedicalItemClientHandler;
import dev.steelpact.tweaks.health.OverpressureHandler;
import dev.steelpact.tweaks.health.SuppressionCompatHandler;
import dev.steelpact.tweaks.health.TarkovHealthHandler;
import dev.steelpact.tweaks.health.TarkovHealthNet;
import dev.steelpact.tweaks.health.TarkovHealthScreen;
import dev.steelpact.tweaks.health.VehicleBlackoutClient;
import dev.steelpact.tweaks.missile.MissileClientHandler;
import dev.steelpact.tweaks.missile.MissileNet;
import dev.steelpact.tweaks.missile.MissileServerHandler;
import dev.steelpact.tweaks.missile.SteelPactSounds;
import net.minecraft.client.KeyMapping;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.entity.player.PlayerEvent;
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
    public static KeyMapping openHealthKey;

    public SteelPactTweaksMod() {
        DefaultConfigInstaller.install();
        EmbeddedPacksInstaller.install();
        TarkovHealthNet.init();
        MissileNet.init();
        ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, TweaksConfig.SPEC);
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, TweaksCommonConfig.SPEC);

        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        SteelPactItems.register(modBus);
        SteelPactSounds.register(modBus);
        modBus.addListener(EventPriority.LOWEST, this::onBuildCreativeTabContents);
        MinecraftForge.EVENT_BUS.addListener(this::onServerTick);
        MinecraftForge.EVENT_BUS.addListener(this::onPlayerTick);
        MinecraftForge.EVENT_BUS.addListener(this::onPlayerLogout);
        MinecraftForge.EVENT_BUS.addListener(this::onPlayerLogin);
        MinecraftForge.EVENT_BUS.addListener(HeavyWeaponAndPoseHandler::onGunShoot);
        MinecraftForge.EVENT_BUS.addListener(OverpressureHandler::onExplosionDetonate);
        MinecraftForge.EVENT_BUS.addListener(OverpressureHandler::onProjectileImpact);
        MinecraftForge.EVENT_BUS.addListener(OverpressureHandler::onEntityMount);
        MinecraftForge.EVENT_BUS.addListener(OverpressureHandler::onPlayerInteract);
        MinecraftForge.EVENT_BUS.addListener(OverpressureHandler::onAttackEntity);
        MinecraftForge.EVENT_BUS.addListener(OverpressureHandler::onUseItemStart);
        MinecraftForge.EVENT_BUS.register(BallisticArmorHandler.class);
        MinecraftForge.EVENT_BUS.addListener(TarkovHealthHandler::onEntityHurtByGun);
        MinecraftForge.EVENT_BUS.addListener(MissileServerHandler::onPlayerTick);
        MinecraftForge.EVENT_BUS.addListener(MissileServerHandler::onPlayerLogout);
        MinecraftForge.EVENT_BUS.addListener(MissileServerHandler::onGunShoot);
        MinecraftForge.EVENT_BUS.addListener(MissileServerHandler::onEntityJoinLevel);
        MinecraftForge.EVENT_BUS.addListener(MissileServerHandler::onLevelTick);

        if (FMLEnvironment.dist == Dist.CLIENT) {
            ModLoadingContext.get().registerExtensionPoint(
                ConfigScreenHandler.ConfigScreenFactory.class,
                () -> new ConfigScreenHandler.ConfigScreenFactory((mc, parent) -> new TweaksConfigScreen(parent))
            );
            modBus.addListener(this::onRegisterKeyMappings);
            modBus.addListener(MedicalItemClientHandler::onRegisterItemDecorations);
            MinecraftForge.EVENT_BUS.addListener(this::onClientTick);
            MinecraftForge.EVENT_BUS.addListener(MedicalItemClientHandler::onItemTooltip);
            MinecraftForge.EVENT_BUS.addListener(GunCaliberTooltipHandler::onItemTooltip);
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
            if (stack.hasTag() && stack.getTag().contains("AttachmentId")) {
                ResourceLocation attId = ResourceLocation.tryParse(stack.getTag().getString("AttachmentId"));
                if (attId != null && AttachmentDebloatManager.isHiddenAttachment(attId)) {
                    toRemove.add(stack);
                    continue;
                }
            }
            if (stack.hasTag() && stack.getTag().contains("AmmoId")) {
                ResourceLocation ammoId = ResourceLocation.tryParse(stack.getTag().getString("AmmoId"));
                if (AmmoDebloatManager.isRemovedAmmo(ammoId)) {
                    toRemove.add(stack);
                    continue;
                }
            }
            if (stack.hasTag() && stack.getTag().contains("GunId")) {
                ResourceLocation gunId = ResourceLocation.tryParse(stack.getTag().getString("GunId"));
                if (gunId != null
                        && (GunDebloatManager.isRemovedGun(gunId)
                            || (TimelessAPI.getCommonGunIndex(gunId).isEmpty()
                                && TimelessAPI.getClientGunIndex(gunId).isEmpty()))) {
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
        openHealthKey = new KeyMapping(
            "key.steelpact_tweaks.open_health",
            KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_H,
            "Steel Pact Tacz/SBW Tweaks"
        );
        event.register(openHealthKey);
    }

    private void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            TarkovHealthNet.sendServerConfig(player, TweaksCommonConfig.WEAPON_IMMERSION_SYSTEM.get());
        }
    }

    private void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            TarkovHealthHandler.onPlayerLogout(player);
        } else if (event.getEntity() != null && event.getEntity().level().isClientSide) {
            TweaksCommonConfig.setServerWeaponImmersionOverride(null);
        }
    }

    private void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        HeavyWeaponAndPoseHandler.updateHeavyWeaponSlowness(event.player);
    }

    private static boolean syncedExtraOptions = false;

    private static void syncExtraOptionsOnce() {
        if (syncedExtraOptions) return;
        syncedExtraOptions = true;
        try {
            boolean val = TweaksCommonConfig.OVERHAUL_RELOAD_WHILE_SPRINTING.get();
            Class<?> cls = Class.forName("vn.taczdof.extras.ExtraOptions");
            var fVals = cls.getDeclaredField("VALUES");
            fVals.setAccessible(true);
            var props = (java.util.Properties) fVals.get(null);
            if (props != null) props.setProperty("reloadWhileSprinting", Boolean.toString(val));
            var fDefs = cls.getDeclaredField("DEFAULTS");
            fDefs.setAccessible(true);
            var defs = (java.util.Properties) fDefs.get(null);
            if (defs != null) defs.setProperty("reloadWhileSprinting", Boolean.toString(val));
        } catch (Throwable ignored) {
        }
    }

    private void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        syncExtraOptionsOnce();
        TarkovRecoilStandardizer.ensureApplied();
        BallisticsStandardizer.ensureApplied();
        AmmoDebloatManager.ensureApplied();
        GunDebloatManager.ensureApplied();
        OverpressureHandler.onServerTick();
    }

    private void onClientTick(TickEvent.ClientTickEvent event) {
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
            if (TarkovHealthHandler.isEnabled()) {
                mc.setScreen(new TarkovHealthScreen());
            }
        }
    }
}
