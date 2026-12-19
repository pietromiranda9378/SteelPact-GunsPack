package dev.steelpact.tweaks.missile;

import com.tacz.guns.api.item.IGun;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.game.ClientboundStopSoundPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.UUID;
import java.util.function.Supplier;

public final class MissileNet {
    public static final String TAG_SOUND_STATE = "sp_manpads_sound_state";
    private static final String PROTOCOL = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
        new ResourceLocation("steelpact_tweaks", "missile"),
        () -> PROTOCOL,
        PROTOCOL::equals,
        PROTOCOL::equals
    );

    private static boolean initialized = false;
    public static final UUID ZERO_UUID = new UUID(0L, 0L);

    private MissileNet() {}

    public static void init() {
        if (initialized) return;
        initialized = true;
        int id = 0;
        CHANNEL.messageBuilder(LockTargetPacket.class, id++, NetworkDirection.PLAY_TO_SERVER)
            .encoder(LockTargetPacket::encode)
            .decoder(LockTargetPacket::decode)
            .consumerMainThread(LockTargetPacket::handle)
            .add();
        CHANNEL.messageBuilder(ManpadsSoundPacket.class, id++, NetworkDirection.PLAY_TO_SERVER)
            .encoder(ManpadsSoundPacket::encode)
            .decoder(ManpadsSoundPacket::decode)
            .consumerMainThread(ManpadsSoundPacket::handle)
            .add();
    }

    public static void sendLockTarget(UUID targetUuid) {
        CHANNEL.sendToServer(new LockTargetPacket(targetUuid == null ? ZERO_UUID : targetUuid));
    }

    public static void sendManpadsSound(int state) {
        CHANNEL.sendToServer(new ManpadsSoundPacket(state));
    }

    public static void stopAllSoundsNearby(ServerLevel level, double x, double y, double z) {
        stopSoundNearby(level, x, y, z, SteelPactSounds.MANPADS_ACTIVE.get());
        stopSoundNearby(level, x, y, z, SteelPactSounds.MANPADS_LOCKING_IN.get());
        stopSoundNearby(level, x, y, z, SteelPactSounds.MANPADS_READY_TO_FIRE.get());
    }

    public static void stopSoundNearby(ServerLevel level, double x, double y, double z, SoundEvent sound) {
        ClientboundStopSoundPacket pkt = new ClientboundStopSoundPacket(sound.getLocation(), SoundSource.PLAYERS);
        for (ServerPlayer sp : level.players()) {
            double dx = sp.getX() - x;
            double dy = sp.getY() - y;
            double dz = sp.getZ() - z;
            if (dx * dx + dy * dy + dz * dz <= 48.0 * 48.0) {
                sp.connection.send(pkt);
            }
        }
    }

    public record LockTargetPacket(UUID targetUuid) {
        static void encode(LockTargetPacket pkt, FriendlyByteBuf buf) {
            buf.writeUUID(pkt.targetUuid);
        }

        static LockTargetPacket decode(FriendlyByteBuf buf) {
            return new LockTargetPacket(buf.readUUID());
        }

        static void handle(LockTargetPacket pkt, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> {
                ServerPlayer player = ctx.get().getSender();
                if (player == null) return;
                if (ZERO_UUID.equals(pkt.targetUuid)) {
                    MissileServerHandler.clearLockedTarget(player.getUUID());
                } else {
                    MissileServerHandler.setLockedTarget(player.getUUID(), pkt.targetUuid);
                }
            });
            ctx.get().setPacketHandled(true);
        }
    }

    public record ManpadsSoundPacket(int state) {
        static void encode(ManpadsSoundPacket pkt, FriendlyByteBuf buf) {
            buf.writeVarInt(pkt.state);
        }

        static ManpadsSoundPacket decode(FriendlyByteBuf buf) {
            return new ManpadsSoundPacket(buf.readVarInt());
        }

        static void handle(ManpadsSoundPacket pkt, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> {
                ServerPlayer player = ctx.get().getSender();
                if (player == null || !(player.level() instanceof ServerLevel level)) return;
                CompoundTag tag = player.getPersistentData();
                ItemStack held = player.getMainHandItem();
                IGun iGun = IGun.getIGunOrNull(held);
                MissileSpec spec = iGun != null ? MissileSpec.get(iGun.getGunId(held)) : null;
                if (spec == null) {
                    tag.putInt(TAG_SOUND_STATE, 0);
                    stopAllSoundsNearby(level, player.getX(), player.getY(), player.getZ());
                    return;
                }
                int prev = tag.getInt(TAG_SOUND_STATE);
                switch (pkt.state) {
                    case 0 -> {
                        tag.putInt(TAG_SOUND_STATE, 0);
                        stopSoundNearby(level, player.getX(), player.getY(), player.getZ(), SteelPactSounds.MANPADS_LOCKING_IN.get());
                        stopSoundNearby(level, player.getX(), player.getY(), player.getZ(), SteelPactSounds.MANPADS_READY_TO_FIRE.get());
                        if (prev != 0) {
                            tag.putLong(MissileServerHandler.TAG_ACTIVE_TICK, 0L);
                        }
                    }
                    case 1 -> {
                        tag.putInt(TAG_SOUND_STATE, 1);
                        stopAllSoundsNearby(level, player.getX(), player.getY(), player.getZ());
                        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                            SteelPactSounds.MANPADS_LOCKING_IN.get(), SoundSource.PLAYERS, 1.8F, 1.0F);
                    }
                    case 2 -> {
                        tag.putInt(TAG_SOUND_STATE, 2);
                        stopAllSoundsNearby(level, player.getX(), player.getY(), player.getZ());
                        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                            SteelPactSounds.MANPADS_READY_TO_FIRE.get(), SoundSource.PLAYERS, 1.8F, 1.0F);
                    }
                    default -> {}
                }
            });
            ctx.get().setPacketHandled(true);
        }
    }
}
