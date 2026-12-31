package dev.steelpact.tweaks;

import com.tacz.guns.api.TimelessAPI;
import dev.steelpact.tweaks.armor.BallisticArmorHandler;
import dev.steelpact.tweaks.armor.SteelPactItems;
import dev.steelpact.tweaks.health.OverpressureHandler;
import dev.steelpact.tweaks.health.TarkovHealthHandler;
import dev.steelpact.tweaks.health.TarkovHealthNet;
import dev.steelpact.tweaks.missile.MissileNet;
import dev.steelpact.tweaks.missile.MissileServerHandler;
import dev.steelpact.tweaks.missile.SteelPactSounds;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Mod(SteelPactTweaksMod.MOD_ID)
public class SteelPactTweaksMod {
    public static final String MOD_ID = "steelpact_tweaks";

    public SteelPactTweaksMod() {
        DefaultConfigInstaller.install();
        EmbeddedPacksInstaller.install();
        TarkovHealthNet.init();
        MissileNet.init();
        ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, TweaksConfig.SPEC);
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, TweaksCommonConfig.SPEC);

        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        SteelPactItems.register(modBus);
        dev.steelpact.tweaks.ammo.AmmoCatalogRegistry.ensureLoadedAndRegister(modBus);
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

        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> SteelPactTweaksClient.init(modBus));
    }

    private void onBuildCreativeTabContents(BuildCreativeModeTabContentsEvent event) {
        if (TimelessAPI.getAllCommonGunIndex().isEmpty() && TimelessAPI.getAllClientGunIndex().isEmpty()) {
            return;
        }
        List<ItemStack> toRemove = new ArrayList<>();
        for (Map.Entry<ItemStack, CreativeModeTab.TabVisibility> entry : event.getEntries()) {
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

    private void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            TarkovHealthNet.sendServerConfig(player, TweaksCommonConfig.WEAPON_IMMERSION_SYSTEM.get());
            // Grant the SteelPact Field Manual once on first spawn (survives respawns via persisted tag)
            var persisted = player.getPersistentData().getCompound(net.minecraft.world.entity.player.Player.PERSISTED_NBT_TAG);
            if (!persisted.getBoolean("steelpact_received_field_manual")) {
                persisted.putBoolean("steelpact_received_field_manual", true);
                player.getPersistentData().put(net.minecraft.world.entity.player.Player.PERSISTED_NBT_TAG, persisted);
                ItemStack manual = new ItemStack(SteelPactItems.FIELD_MANUAL.get());
                if (!player.getInventory().add(manual)) {
                    player.drop(manual, false);
                }
            }
        }
    }

    private void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            TarkovHealthHandler.onPlayerLogout(player);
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
}
