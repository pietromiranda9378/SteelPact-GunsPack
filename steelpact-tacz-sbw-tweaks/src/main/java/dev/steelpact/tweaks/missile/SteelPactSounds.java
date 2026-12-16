package dev.steelpact.tweaks.missile;

import dev.steelpact.tweaks.SteelPactTweaksMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class SteelPactSounds {
    public static final DeferredRegister<SoundEvent> SOUND_EVENTS =
        DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, SteelPactTweaksMod.MOD_ID);

    public static final RegistryObject<SoundEvent> MANPADS_ACTIVE = register("manpads_active");
    public static final RegistryObject<SoundEvent> MANPADS_LOCKING_IN = register("manpads_locking_in");
    public static final RegistryObject<SoundEvent> MANPADS_READY_TO_FIRE = register("manpads_ready_to_fire");

    private static RegistryObject<SoundEvent> register(String name) {
        return SOUND_EVENTS.register(name,
            () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(SteelPactTweaksMod.MOD_ID, name)));
    }

    public static void register(IEventBus modBus) {
        SOUND_EVENTS.register(modBus);
    }

    private SteelPactSounds() {}
}
