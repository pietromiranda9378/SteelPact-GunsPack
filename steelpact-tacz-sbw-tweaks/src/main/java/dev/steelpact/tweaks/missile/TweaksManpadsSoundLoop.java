package dev.steelpact.tweaks.missile;

import com.tacz.guns.api.item.IGun;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * Seamless client-side looping MANPADS seeker tones (active/idle, locking, ready-to-fire).
 * Attached directly to the local player so audio loops continuously with zero 3-second gap
 * and zero distance attenuation.
 */
@OnlyIn(Dist.CLIENT)
public final class TweaksManpadsSoundLoop extends AbstractTickableSoundInstance {
    private static TweaksManpadsSoundLoop activeInstance;
    private static int activeStage = -1; // -1 = stopped, 0 = active/idle, 1 = locking, 2 = locked/ready

    private final LocalPlayer player;
    private final int stage;

    private TweaksManpadsSoundLoop(LocalPlayer player, int stage, SoundEvent event, float volume) {
        super(event, SoundSource.PLAYERS, SoundInstance.createUnseededRandom());
        this.player = player;
        this.stage = stage;
        this.looping = true;
        this.delay = 0;
        this.relative = true;
        this.attenuation = Attenuation.NONE;
        this.volume = volume;
        this.pitch = 1.0F;
        this.x = 0.0;
        this.y = 0.0;
        this.z = 0.0;
    }

    @Override
    public void tick() {
        Minecraft mc = Minecraft.getInstance();
        if (this.player == null || !this.player.isAlive() || this.player.isRemoved()
            || mc.player != this.player
            || mc.isPaused()
            || !isHoldingManpads(this.player)
            || activeStage != this.stage) {
            this.stop();
        }
    }

    private static boolean isHoldingManpads(LocalPlayer player) {
        ItemStack held = player.getMainHandItem();
        IGun iGun = IGun.getIGunOrNull(held);
        MissileSpec spec = iGun != null ? MissileSpec.get(iGun.getGunId(held)) : null;
        return spec != null && spec.isManpads();
    }

    public static void setStage(LocalPlayer player, int stage) {
        Minecraft mc = Minecraft.getInstance();
        if (player == null || !player.isAlive() || mc.isPaused() || !isHoldingManpads(player) || stage < 0) {
            stopAll();
            return;
        }
        if (activeStage == stage && activeInstance != null && !activeInstance.isStopped()
            && mc.getSoundManager().isActive(activeInstance)) {
            return;
        }
        stopAll();
        SoundEvent event;
        float volume;
        switch (stage) {
            case 2 -> {
                event = SteelPactSounds.MANPADS_READY_TO_FIRE.get();
                volume = 1.25F;
            }
            case 1 -> {
                event = SteelPactSounds.MANPADS_LOCKING_IN.get();
                volume = 1.20F;
            }
            case 0 -> {
                event = SteelPactSounds.MANPADS_ACTIVE.get();
                volume = 0.70F;
            }
            default -> {
                return;
            }
        }
        TweaksManpadsSoundLoop next = new TweaksManpadsSoundLoop(player, stage, event, volume);
        activeStage = stage;
        activeInstance = next;
        mc.getSoundManager().play(next);
    }

    public static void stopAll() {
        activeStage = -1;
        if (activeInstance != null) {
            try {
                Minecraft.getInstance().getSoundManager().stop(activeInstance);
            } catch (Throwable ignored) {
            }
            activeInstance = null;
        }
    }
}
