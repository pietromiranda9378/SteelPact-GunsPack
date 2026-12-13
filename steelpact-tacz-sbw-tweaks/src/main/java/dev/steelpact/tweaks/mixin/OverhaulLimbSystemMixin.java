package dev.steelpact.tweaks.mixin;

import dev.steelpact.tweaks.health.TarkovHealthHandler;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vn.taczdof.limb.LimbState;
import vn.taczdof.limb.LimbSystem;

@Mixin(value = LimbSystem.class, remap = false)
public abstract class OverhaulLimbSystemMixin {
    @Shadow
    static LimbState state(LivingEntity entity) {
        return null;
    }

    @Shadow
    static int region(LivingEntity entity, DamageSource source) {
        return 1;
    }

    @Shadow
    static void speed(LivingEntity entity, double amount) {}

    @Inject(method = "speed", at = @At("HEAD"), cancellable = true)
    private static void steelpact$noSlowOnPainkiller(LivingEntity entity, double amount, CallbackInfo ci) {
        if (entity instanceof ServerPlayer player && TarkovHealthHandler.hasPainkiller(player) && amount != 0.0) {
            speed(entity, 0.0);
            ci.cancel();
        }
    }

    @Inject(method = "pose", at = @At("HEAD"), cancellable = true)
    private static void steelpact$noCrawlOnPainkiller(LivingEntity entity, LimbState state, CallbackInfo ci) {
        if (entity instanceof ServerPlayer player && TarkovHealthHandler.hasPainkiller(player)) {
            player.setForcedPose(null);
            ci.cancel();
        }
    }

    @Inject(method = "jump", at = @At("HEAD"), cancellable = true)
    private static void steelpact$allowJumpOnPainkiller(LivingEvent.LivingJumpEvent event, CallbackInfo ci) {
        if (event.getEntity() instanceof ServerPlayer player && TarkovHealthHandler.hasPainkiller(player)) {
            ci.cancel();
        }
    }

    @Inject(method = "damage", at = @At("TAIL"))
    private static void steelpact$onLimbDamage(LivingDamageEvent event, CallbackInfo ci) {
        if (event.getEntity() instanceof ServerPlayer player && !player.level().isClientSide()) {
            LimbState limbState = state(player);
            if (limbState != null) {
                int hitRegion = region(player, event.getSource());
                TarkovHealthHandler.onLimbDamage(player, limbState, event.getSource(), event.getAmount(), hitRegion);
            }
        }
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private static void steelpact$onLimbTick(LivingEvent.LivingTickEvent event, CallbackInfo ci) {
        if (event.getEntity() instanceof ServerPlayer player && !player.level().isClientSide()) {
            LimbState limbState = state(player);
            if (limbState != null) {
                TarkovHealthHandler.onServerTick(player, limbState);
            }
        }
    }

    @Inject(method = "respawn", at = @At("TAIL"))
    private static void steelpact$onRespawn(PlayerEvent.PlayerRespawnEvent event, CallbackInfo ci) {
        if (event.getEntity() instanceof ServerPlayer player) {
            TarkovHealthHandler.onPlayerDeathOrRespawn(player);
        }
    }

    @Inject(method = "clonePlayer", at = @At("TAIL"))
    private static void steelpact$onClone(PlayerEvent.Clone event, CallbackInfo ci) {
        if (event.getOriginal() instanceof ServerPlayer oldP && event.getEntity() instanceof ServerPlayer newP) {
            TarkovHealthHandler.onPlayerClone(oldP, newP, event.isWasDeath());
        }
    }
}
