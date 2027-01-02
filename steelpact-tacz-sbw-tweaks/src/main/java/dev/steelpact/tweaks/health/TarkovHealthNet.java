package dev.steelpact.tweaks.health;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.function.Supplier;

public final class TarkovHealthNet {
    private static final String PROTOCOL = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
        new ResourceLocation("steelpact_tweaks", "tarkov_health"),
        () -> PROTOCOL,
        PROTOCOL::equals,
        PROTOCOL::equals
    );

    private static volatile TarkovLimbStatus clientStatus = new TarkovLimbStatus();
    private static boolean initialized = false;

    private TarkovHealthNet() {}

    public static void init() {
        if (initialized) return;
        initialized = true;
        int id = 0;
        CHANNEL.messageBuilder(SyncPacket.class, id++, NetworkDirection.PLAY_TO_CLIENT)
            .encoder(SyncPacket::encode)
            .decoder(SyncPacket::decode)
            .consumerMainThread(SyncPacket::handle)
            .add();
        CHANNEL.messageBuilder(SelectLimbPacket.class, id++, NetworkDirection.PLAY_TO_SERVER)
            .encoder(SelectLimbPacket::encode)
            .decoder(SelectLimbPacket::decode)
            .consumerMainThread(SelectLimbPacket::handle)
            .add();
        CHANNEL.messageBuilder(BlackoutPacket.class, id++, NetworkDirection.PLAY_TO_CLIENT)
            .encoder(BlackoutPacket::encode)
            .decoder(BlackoutPacket::decode)
            .consumerMainThread(BlackoutPacket::handle)
            .add();
        CHANNEL.messageBuilder(SuppressionImmunityPacket.class, id++, NetworkDirection.PLAY_TO_CLIENT)
            .encoder(SuppressionImmunityPacket::encode)
            .decoder(SuppressionImmunityPacket::decode)
            .consumerMainThread(SuppressionImmunityPacket::handle)
            .add();
        CHANNEL.messageBuilder(ServerConfigSyncPacket.class, id++, NetworkDirection.PLAY_TO_CLIENT)
            .encoder(ServerConfigSyncPacket::encode)
            .decoder(ServerConfigSyncPacket::decode)
            .consumerMainThread(ServerConfigSyncPacket::handle)
            .add();
        CHANNEL.messageBuilder(RequestImmersionModePacket.class, id++, NetworkDirection.PLAY_TO_SERVER)
            .encoder(RequestImmersionModePacket::encode)
            .decoder(RequestImmersionModePacket::decode)
            .consumerMainThread(RequestImmersionModePacket::handle)
            .add();
        CHANNEL.messageBuilder(CreativeRefitAttachmentPacket.class, id++, NetworkDirection.PLAY_TO_SERVER)
            .encoder(CreativeRefitAttachmentPacket::encode)
            .decoder(CreativeRefitAttachmentPacket::decode)
            .consumerMainThread(CreativeRefitAttachmentPacket::handle)
            .add();
        CHANNEL.messageBuilder(CreatePresetBlueprintPacket.class, id++, NetworkDirection.PLAY_TO_SERVER)
            .encoder(CreatePresetBlueprintPacket::encode)
            .decoder(CreatePresetBlueprintPacket::decode)
            .consumerMainThread(CreatePresetBlueprintPacket::handle)
            .add();
        CHANNEL.messageBuilder(IssueCatalogBlueprintPacket.class, id++, NetworkDirection.PLAY_TO_SERVER)
            .encoder(IssueCatalogBlueprintPacket::encode)
            .decoder(IssueCatalogBlueprintPacket::decode)
            .consumerMainThread(IssueCatalogBlueprintPacket::handle)
            .add();
        CHANNEL.messageBuilder(FarBulletImpactPacket.class, id++, NetworkDirection.PLAY_TO_CLIENT)
            .encoder(FarBulletImpactPacket::encode)
            .decoder(FarBulletImpactPacket::decode)
            .consumerMainThread(FarBulletImpactPacket::handle)
            .add();
        CHANNEL.messageBuilder(SetTracerSettingsPacket.class, id++, NetworkDirection.PLAY_TO_SERVER)
            .encoder(SetTracerSettingsPacket::encode)
            .decoder(SetTracerSettingsPacket::decode)
            .consumerMainThread(SetTracerSettingsPacket::handle)
            .add();
        CHANNEL.messageBuilder(FarExplosionPacket.class, id++, NetworkDirection.PLAY_TO_CLIENT)
            .encoder(FarExplosionPacket::encode)
            .decoder(FarExplosionPacket::decode)
            .consumerMainThread(FarExplosionPacket::handle)
            .add();
    }

    public static TarkovLimbStatus clientStatus() {
        return clientStatus;
    }

    public static void sendToPlayer(ServerPlayer player, TarkovLimbStatus status) {
        if (player == null || status == null) return;
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new SyncPacket(status));
    }

    public static void sendSelectLimb(int limb) {
        CHANNEL.sendToServer(new SelectLimbPacket(limb));
    }

    public static void sendBlackout(ServerPlayer player, int fadeInTicks, int holdTicks, int fadeOutTicks) {
        if (player == null) return;
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new BlackoutPacket(fadeInTicks, holdTicks, fadeOutTicks));
    }

    public static void sendSuppressionImmunity(ServerPlayer player, int ticks) {
        if (player == null || ticks <= 0) return;
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new SuppressionImmunityPacket(ticks));
    }

    public static final class SyncPacket {
        private final int[] hp = new int[TarkovLimbStatus.LIMB_COUNT];
        private final int[] maxHp = new int[TarkovLimbStatus.LIMB_COUNT];
        private final int lightBleedMask;
        private final int heavyBleedMask;
        private final int fractureMask;
        private final int freshWoundMask;
        private final int painkillerTicks;
        private final int concussionTicks;
        private final int bleedImmunityTicks;

        public SyncPacket(TarkovLimbStatus status) {
            System.arraycopy(status.hp, 0, this.hp, 0, TarkovLimbStatus.LIMB_COUNT);
            System.arraycopy(status.maxHp, 0, this.maxHp, 0, TarkovLimbStatus.LIMB_COUNT);
            this.lightBleedMask = status.lightBleedMask;
            this.heavyBleedMask = status.heavyBleedMask;
            this.fractureMask = status.fractureMask;
            this.freshWoundMask = status.freshWoundMask;
            this.painkillerTicks = status.painkillerTicks;
            this.concussionTicks = status.concussionTicks;
            this.bleedImmunityTicks = status.bleedImmunityTicks;
        }

        private SyncPacket(int[] hp, int[] maxHp, int lightBleedMask, int heavyBleedMask,
                           int fractureMask, int freshWoundMask, int painkillerTicks, int concussionTicks,
                           int bleedImmunityTicks) {
            System.arraycopy(hp, 0, this.hp, 0, TarkovLimbStatus.LIMB_COUNT);
            System.arraycopy(maxHp, 0, this.maxHp, 0, TarkovLimbStatus.LIMB_COUNT);
            this.lightBleedMask = lightBleedMask;
            this.heavyBleedMask = heavyBleedMask;
            this.fractureMask = fractureMask;
            this.freshWoundMask = freshWoundMask;
            this.painkillerTicks = painkillerTicks;
            this.concussionTicks = concussionTicks;
            this.bleedImmunityTicks = bleedImmunityTicks;
        }

        public static void encode(SyncPacket msg, FriendlyByteBuf buf) {
            for (int i = 0; i < TarkovLimbStatus.LIMB_COUNT; i++) {
                buf.writeVarInt(msg.hp[i]);
                buf.writeVarInt(msg.maxHp[i]);
            }
            buf.writeVarInt(msg.lightBleedMask);
            buf.writeVarInt(msg.heavyBleedMask);
            buf.writeVarInt(msg.fractureMask);
            buf.writeVarInt(msg.freshWoundMask);
            buf.writeVarInt(msg.painkillerTicks);
            buf.writeVarInt(msg.concussionTicks);
            buf.writeVarInt(msg.bleedImmunityTicks);
        }

        public static SyncPacket decode(FriendlyByteBuf buf) {
            int[] hp = new int[TarkovLimbStatus.LIMB_COUNT];
            int[] maxHp = new int[TarkovLimbStatus.LIMB_COUNT];
            for (int i = 0; i < TarkovLimbStatus.LIMB_COUNT; i++) {
                hp[i] = buf.readVarInt();
                maxHp[i] = buf.readVarInt();
            }
            return new SyncPacket(
                hp, maxHp,
                buf.readVarInt(), buf.readVarInt(), buf.readVarInt(),
                buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt()
            );
        }

        public static void handle(SyncPacket msg, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> {
                TarkovLimbStatus next = new TarkovLimbStatus();
                System.arraycopy(msg.hp, 0, next.hp, 0, TarkovLimbStatus.LIMB_COUNT);
                System.arraycopy(msg.maxHp, 0, next.maxHp, 0, TarkovLimbStatus.LIMB_COUNT);
                next.lightBleedMask = msg.lightBleedMask;
                next.heavyBleedMask = msg.heavyBleedMask;
                next.fractureMask = msg.fractureMask;
                next.freshWoundMask = msg.freshWoundMask;
                next.painkillerTicks = msg.painkillerTicks;
                next.concussionTicks = msg.concussionTicks;
                next.bleedImmunityTicks = msg.bleedImmunityTicks;
                clientStatus = next;
            });
            ctx.get().setPacketHandled(true);
        }
    }

    public static final class SelectLimbPacket {
        private final int limb;

        public SelectLimbPacket(int limb) {
            this.limb = limb;
        }

        public static void encode(SelectLimbPacket msg, FriendlyByteBuf buf) {
            buf.writeVarInt(msg.limb);
        }

        public static SelectLimbPacket decode(FriendlyByteBuf buf) {
            return new SelectLimbPacket(buf.readVarInt());
        }

        public static void handle(SelectLimbPacket msg, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> {
                ServerPlayer player = ctx.get().getSender();
                if (player != null) {
                    TarkovHealthHandler.setPreferredLimb(player, msg.limb);
                }
            });
            ctx.get().setPacketHandled(true);
        }
    }

    public static final class BlackoutPacket {
        private final int fadeInTicks;
        private final int holdTicks;
        private final int fadeOutTicks;

        public BlackoutPacket(int fadeInTicks, int holdTicks, int fadeOutTicks) {
            this.fadeInTicks = fadeInTicks;
            this.holdTicks = holdTicks;
            this.fadeOutTicks = fadeOutTicks;
        }

        public static void encode(BlackoutPacket msg, FriendlyByteBuf buf) {
            buf.writeVarInt(msg.fadeInTicks);
            buf.writeVarInt(msg.holdTicks);
            buf.writeVarInt(msg.fadeOutTicks);
        }

        public static BlackoutPacket decode(FriendlyByteBuf buf) {
            return new BlackoutPacket(buf.readVarInt(), buf.readVarInt(), buf.readVarInt());
        }

        public static void handle(BlackoutPacket msg, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() ->
                net.minecraftforge.fml.DistExecutor.unsafeRunWhenOn(
                    net.minecraftforge.api.distmarker.Dist.CLIENT,
                    () -> () -> dev.steelpact.tweaks.SteelPactTweaksClient.triggerBlackout(
                        msg.fadeInTicks, msg.holdTicks, msg.fadeOutTicks
                    )
                )
            );
            ctx.get().setPacketHandled(true);
        }
    }

    public static final class SuppressionImmunityPacket {
        private final int ticks;

        public SuppressionImmunityPacket(int ticks) {
            this.ticks = ticks;
        }

        public static void encode(SuppressionImmunityPacket msg, FriendlyByteBuf buf) {
            buf.writeVarInt(msg.ticks);
        }

        public static SuppressionImmunityPacket decode(FriendlyByteBuf buf) {
            return new SuppressionImmunityPacket(buf.readVarInt());
        }

        public static void handle(SuppressionImmunityPacket msg, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() ->
                net.minecraftforge.fml.DistExecutor.unsafeRunWhenOn(
                    net.minecraftforge.api.distmarker.Dist.CLIENT,
                    () -> () -> dev.steelpact.tweaks.SteelPactTweaksClient.grantSuppressionImmunity(msg.ticks)
                )
            );
            ctx.get().setPacketHandled(true);
        }
    }

    public static void sendServerConfig(ServerPlayer player, int immersionSystem) {
        if (player == null) return;
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new ServerConfigSyncPacket(immersionSystem));
    }

    public static void requestImmersionMode(int immersionSystem) {
        CHANNEL.sendToServer(new RequestImmersionModePacket(immersionSystem));
    }

    public static final class RequestImmersionModePacket {
        private final int immersionSystem;

        public RequestImmersionModePacket(int immersionSystem) {
            this.immersionSystem = immersionSystem;
        }

        public static void encode(RequestImmersionModePacket pkt, FriendlyByteBuf buf) {
            buf.writeVarInt(pkt.immersionSystem);
        }

        public static RequestImmersionModePacket decode(FriendlyByteBuf buf) {
            return new RequestImmersionModePacket(buf.readVarInt());
        }

        public static void handle(RequestImmersionModePacket pkt, Supplier<NetworkEvent.Context> ctxSupplier) {
            NetworkEvent.Context ctx = ctxSupplier.get();
            ctx.enqueueWork(() -> {
                ServerPlayer sender = ctx.getSender();
                if (sender == null || sender.getServer() == null) return;
                boolean allowed = sender.getServer().isSingleplayer() || sender.hasPermissions(2);
                if (!allowed) return;
                int clamped = pkt.immersionSystem == 1 ? 1 : 2;
                dev.steelpact.tweaks.TweaksCommonConfig.WEAPON_IMMERSION_SYSTEM.set(clamped);
                dev.steelpact.tweaks.TweaksCommonConfig.SPEC.save();
                CHANNEL.send(PacketDistributor.ALL.noArg(), new ServerConfigSyncPacket(clamped));
            });
            ctx.setPacketHandled(true);
        }
    }

    public static final class ServerConfigSyncPacket {
        private final int immersionSystem;

        public ServerConfigSyncPacket(int immersionSystem) {
            this.immersionSystem = immersionSystem;
        }

        public static void encode(ServerConfigSyncPacket pkt, FriendlyByteBuf buf) {
            buf.writeVarInt(pkt.immersionSystem);
        }

        public static ServerConfigSyncPacket decode(FriendlyByteBuf buf) {
            return new ServerConfigSyncPacket(buf.readVarInt());
        }

        public static void handle(ServerConfigSyncPacket pkt, Supplier<NetworkEvent.Context> ctxSupplier) {
            NetworkEvent.Context ctx = ctxSupplier.get();
            ctx.enqueueWork(() -> {
                dev.steelpact.tweaks.TweaksCommonConfig.setServerWeaponImmersionOverride(pkt.immersionSystem);
                dev.steelpact.tweaks.TweaksCommonConfig.resetImmersionRuntimeState();
            });
            ctx.setPacketHandled(true);
        }
    }

    public static void sendCreativeRefit(int gunSlotIndex, com.tacz.guns.api.item.attachment.AttachmentType type,
                                         ResourceLocation attachmentId) {
        CHANNEL.sendToServer(new CreativeRefitAttachmentPacket(gunSlotIndex, type, attachmentId));
    }

    public static final class CreativeRefitAttachmentPacket {
        private final int gunSlotIndex;
        private final com.tacz.guns.api.item.attachment.AttachmentType attachmentType;
        private final ResourceLocation attachmentId;

        public CreativeRefitAttachmentPacket(int gunSlotIndex,
                                             com.tacz.guns.api.item.attachment.AttachmentType attachmentType,
                                             ResourceLocation attachmentId) {
            this.gunSlotIndex = gunSlotIndex;
            this.attachmentType = attachmentType;
            this.attachmentId = attachmentId;
        }

        public static void encode(CreativeRefitAttachmentPacket pkt, FriendlyByteBuf buf) {
            buf.writeVarInt(pkt.gunSlotIndex);
            buf.writeEnum(pkt.attachmentType);
            boolean present = pkt.attachmentId != null;
            buf.writeBoolean(present);
            if (present) {
                buf.writeResourceLocation(pkt.attachmentId);
            }
        }

        public static CreativeRefitAttachmentPacket decode(FriendlyByteBuf buf) {
            int slot = buf.readVarInt();
            com.tacz.guns.api.item.attachment.AttachmentType type =
                buf.readEnum(com.tacz.guns.api.item.attachment.AttachmentType.class);
            ResourceLocation id = buf.readBoolean() ? buf.readResourceLocation() : null;
            return new CreativeRefitAttachmentPacket(slot, type, id);
        }

        public static void handle(CreativeRefitAttachmentPacket pkt, Supplier<NetworkEvent.Context> ctxSupplier) {
            NetworkEvent.Context ctx = ctxSupplier.get();
            ctx.enqueueWork(() -> {
                ServerPlayer sender = ctx.getSender();
                if (sender == null || !sender.isCreative()) {
                    return;
                }
                if (pkt.attachmentType == null || pkt.attachmentType == com.tacz.guns.api.item.attachment.AttachmentType.NONE) {
                    return;
                }
                if (pkt.gunSlotIndex < 0 || pkt.gunSlotIndex >= sender.getInventory().getContainerSize()) {
                    return;
                }
                net.minecraft.world.item.ItemStack gunStack = sender.getInventory().getItem(pkt.gunSlotIndex);
                com.tacz.guns.api.item.IGun iGun = com.tacz.guns.api.item.IGun.getIGunOrNull(gunStack);
                if (iGun == null) {
                    return;
                }
                if (pkt.attachmentId == null) {
                    iGun.unloadAttachment(gunStack, pkt.attachmentType);
                } else {
                    if (com.tacz.guns.api.TimelessAPI.getCommonAttachmentIndex(pkt.attachmentId).isEmpty()) {
                        return;
                    }
                    net.minecraft.world.item.ItemStack attStack =
                        com.tacz.guns.api.item.builder.AttachmentItemBuilder.create()
                            .setId(pkt.attachmentId)
                            .build();
                    if (!iGun.allowAttachment(gunStack, attStack)) {
                        return;
                    }
                    iGun.installAttachment(gunStack, attStack);
                }
                com.tacz.guns.resource.modifier.AttachmentPropertyManager.postChangeEvent(sender, gunStack);
                sender.inventoryMenu.broadcastChanges();
                com.tacz.guns.network.NetworkHandler.sendToClientPlayer(
                    new com.tacz.guns.network.message.ServerMessageRefreshRefitScreen(),
                    sender
                );
            });
            ctx.setPacketHandled(true);
        }
    }

    public static final class CreatePresetBlueprintPacket {
        private final ResourceLocation gunId;
        private final String baseName;
        private final String designation;
        private final String origin;
        private final java.util.EnumMap<com.tacz.guns.api.item.attachment.AttachmentType, ResourceLocation> attachments;

        public CreatePresetBlueprintPacket(
            ResourceLocation gunId,
            String baseName,
            String designation,
            String origin,
            java.util.Map<com.tacz.guns.api.item.attachment.AttachmentType, ResourceLocation> attachments
        ) {
            this.gunId = gunId;
            this.baseName = baseName == null ? "" : baseName;
            this.designation = designation == null ? "" : designation;
            this.origin = origin == null ? "" : origin;
            this.attachments = new java.util.EnumMap<>(com.tacz.guns.api.item.attachment.AttachmentType.class);
            if (attachments != null) {
                this.attachments.putAll(attachments);
            }
        }

        public static void encode(CreatePresetBlueprintPacket pkt, FriendlyByteBuf buf) {
            buf.writeResourceLocation(pkt.gunId);
            buf.writeUtf(pkt.baseName, 64);
            buf.writeUtf(pkt.designation, 40);
            buf.writeUtf(pkt.origin, 40);
            buf.writeVarInt(pkt.attachments.size());
            for (java.util.Map.Entry<com.tacz.guns.api.item.attachment.AttachmentType, ResourceLocation> e : pkt.attachments.entrySet()) {
                buf.writeEnum(e.getKey());
                buf.writeResourceLocation(e.getValue());
            }
        }

        public static CreatePresetBlueprintPacket decode(FriendlyByteBuf buf) {
            ResourceLocation gunId = buf.readResourceLocation();
            String baseName = buf.readUtf(64);
            String designation = buf.readUtf(40);
            String origin = buf.readUtf(40);
            int count = Math.min(16, buf.readVarInt());
            java.util.EnumMap<com.tacz.guns.api.item.attachment.AttachmentType, ResourceLocation> map =
                new java.util.EnumMap<>(com.tacz.guns.api.item.attachment.AttachmentType.class);
            for (int i = 0; i < count; i++) {
                com.tacz.guns.api.item.attachment.AttachmentType t =
                    buf.readEnum(com.tacz.guns.api.item.attachment.AttachmentType.class);
                ResourceLocation aid = buf.readResourceLocation();
                if (t != com.tacz.guns.api.item.attachment.AttachmentType.NONE) {
                    map.put(t, aid);
                }
            }
            return new CreatePresetBlueprintPacket(gunId, baseName, designation, origin, map);
        }

        public static void handle(CreatePresetBlueprintPacket pkt, Supplier<NetworkEvent.Context> ctxSupplier) {
            NetworkEvent.Context ctx = ctxSupplier.get();
            ctx.enqueueWork(() -> {
                ServerPlayer sender = ctx.getSender();
                if (sender == null || pkt.gunId == null) {
                    return;
                }
                if (com.tacz.guns.api.TimelessAPI.getCommonGunIndex(pkt.gunId).isEmpty()) {
                    return;
                }
                net.minecraft.world.item.ItemStack bare = com.tacz.guns.api.item.builder.GunItemBuilder.create()
                    .setId(pkt.gunId).build();
                com.tacz.guns.api.item.IGun iGun = com.tacz.guns.api.item.IGun.getIGunOrNull(bare);
                if (iGun == null) {
                    return;
                }
                java.util.EnumMap<com.tacz.guns.api.item.attachment.AttachmentType, ResourceLocation> verified =
                    new java.util.EnumMap<>(com.tacz.guns.api.item.attachment.AttachmentType.class);
                for (java.util.Map.Entry<com.tacz.guns.api.item.attachment.AttachmentType, ResourceLocation> e : pkt.attachments.entrySet()) {
                    if (com.tacz.guns.api.TimelessAPI.getCommonAttachmentIndex(e.getValue()).isEmpty()) {
                        continue;
                    }
                    if (dev.steelpact.tweaks.AttachmentDebloatManager.isHiddenAttachment(e.getValue())) {
                        continue;
                    }
                    net.minecraft.world.item.ItemStack att = com.tacz.guns.api.item.builder.AttachmentItemBuilder.create()
                        .setId(e.getValue()).build();
                    if (iGun.allowAttachment(bare, att)) {
                        verified.put(e.getKey(), e.getValue());
                    }
                }
                net.minecraft.world.item.ItemStack bp = dev.steelpact.tweaks.armorer.PresetBlueprintItem.createBlueprint(
                    pkt.gunId,
                    pkt.baseName,
                    pkt.designation,
                    pkt.origin,
                    verified,
                    dev.steelpact.tweaks.armorer.PresetBlueprintItem.resolveBlueprintItem()
                );
                if (!sender.getInventory().add(bp)) {
                    sender.drop(bp, false);
                }
            });
            ctx.setPacketHandled(true);
        }
    }

    public static final class IssueCatalogBlueprintPacket {
        private final boolean isVehicle;
        private final ResourceLocation targetId;

        public IssueCatalogBlueprintPacket(boolean isVehicle, ResourceLocation targetId) {
            this.isVehicle = isVehicle;
            this.targetId = targetId;
        }

        public static void encode(IssueCatalogBlueprintPacket pkt, FriendlyByteBuf buf) {
            buf.writeBoolean(pkt.isVehicle);
            buf.writeResourceLocation(pkt.targetId);
        }

        public static IssueCatalogBlueprintPacket decode(FriendlyByteBuf buf) {
            return new IssueCatalogBlueprintPacket(buf.readBoolean(), buf.readResourceLocation());
        }

        public static void handle(IssueCatalogBlueprintPacket pkt, Supplier<NetworkEvent.Context> ctxSupplier) {
            NetworkEvent.Context ctx = ctxSupplier.get();
            ctx.enqueueWork(() -> {
                ServerPlayer sender = ctx.getSender();
                if (sender == null || pkt.targetId == null) return;
                if (pkt.isVehicle) {
                    if (!dev.steelpact.tweaks.armorer.BlueprintCatalogIndex.isAllowedVehicle(pkt.targetId)) return;
                    String key = "entity." + pkt.targetId.getNamespace() + "." + pkt.targetId.getPath();
                    String name = net.minecraft.network.chat.Component.translatable(key).getString();
                    if (name == null || name.equals(key) || name.isBlank()) {
                        name = pkt.targetId.getPath().replace("heli_", "").replace('_', ' ').toUpperCase(java.util.Locale.ROOT);
                    }
                    int tier = dev.steelpact.tweaks.armorer.BlueprintCatalogIndex.getVehicleTier(pkt.targetId);
                    String origin = dev.steelpact.tweaks.armorer.BlueprintCatalogIndex.getCountryLabel(pkt.targetId);
                    net.minecraft.world.item.ItemStack bp = dev.steelpact.tweaks.armorer.PresetBlueprintItem.createVehicleBlueprint(
                        pkt.targetId, name, tier, origin, dev.steelpact.tweaks.armorer.PresetBlueprintItem.resolveBlueprintItem()
                    );
                    if (!sender.getInventory().add(bp)) {
                        sender.drop(bp, false);
                    }
                } else {
                    if (!dev.steelpact.tweaks.armorer.BlueprintCatalogIndex.isAllowedGun(pkt.targetId)) return;
                    String name = com.tacz.guns.api.TimelessAPI.getCommonGunIndex(pkt.targetId)
                        .map(idx -> net.minecraft.network.chat.Component.translatable(idx.getPojo().getName()).getString())
                        .orElse(pkt.targetId.toString());
                    String origin = dev.steelpact.tweaks.armorer.BlueprintCatalogIndex.getCountryLabel(pkt.targetId);
                    net.minecraft.world.item.ItemStack bp = dev.steelpact.tweaks.armorer.PresetBlueprintItem.createBlueprint(
                        pkt.targetId, name, "", origin, null, dev.steelpact.tweaks.armorer.PresetBlueprintItem.resolveBlueprintItem()
                    );
                    if (!sender.getInventory().add(bp)) {
                        sender.drop(bp, false);
                    }
                }
            });
            ctx.setPacketHandled(true);
        }
    }

    public static final class FarBulletImpactPacket {
        private final double x, y, z;
        private final float nx, ny, nz;
        private final byte surface;
        private final byte intensity;

        public FarBulletImpactPacket(double x, double y, double z,
                                     float nx, float ny, float nz,
                                     byte surface, byte intensity) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.nx = nx;
            this.ny = ny;
            this.nz = nz;
            this.surface = surface;
            this.intensity = intensity;
        }

        public static void encode(FarBulletImpactPacket pkt, FriendlyByteBuf buf) {
            buf.writeDouble(pkt.x);
            buf.writeDouble(pkt.y);
            buf.writeDouble(pkt.z);
            buf.writeFloat(pkt.nx);
            buf.writeFloat(pkt.ny);
            buf.writeFloat(pkt.nz);
            buf.writeByte(pkt.surface);
            buf.writeByte(pkt.intensity);
        }

        public static FarBulletImpactPacket decode(FriendlyByteBuf buf) {
            return new FarBulletImpactPacket(
                buf.readDouble(), buf.readDouble(), buf.readDouble(),
                buf.readFloat(), buf.readFloat(), buf.readFloat(),
                buf.readByte(), buf.readByte()
            );
        }

        public static void handle(FarBulletImpactPacket pkt, Supplier<NetworkEvent.Context> ctxSupplier) {
            NetworkEvent.Context ctx = ctxSupplier.get();
            ctx.enqueueWork(() -> net.minecraftforge.fml.DistExecutor.unsafeRunWhenOn(
                net.minecraftforge.api.distmarker.Dist.CLIENT,
                () -> () -> dev.steelpact.tweaks.vfx.FarBulletImpactClient.spawn(
                    pkt.x, pkt.y, pkt.z, pkt.nx, pkt.ny, pkt.nz, pkt.surface, pkt.intensity
                )
            ));
            ctx.setPacketHandled(true);
        }
    }

    public static void sendTracerSettings(int slot,
                                          dev.steelpact.tweaks.tracer.TracerSettings.TracerColor color,
                                          dev.steelpact.tweaks.tracer.TracerSettings.TracerPattern pattern) {
        CHANNEL.sendToServer(new SetTracerSettingsPacket(slot, color.name(), pattern.name()));
    }

    public static final class SetTracerSettingsPacket {
        private final int slot;
        private final String colorName;
        private final String patternName;

        public SetTracerSettingsPacket(int slot, String colorName, String patternName) {
            this.slot = slot;
            this.colorName = colorName == null ? "" : colorName;
            this.patternName = patternName == null ? "" : patternName;
        }

        public static void encode(SetTracerSettingsPacket pkt, FriendlyByteBuf buf) {
            buf.writeVarInt(pkt.slot);
            buf.writeUtf(pkt.colorName, 24);
            buf.writeUtf(pkt.patternName, 24);
        }

        public static SetTracerSettingsPacket decode(FriendlyByteBuf buf) {
            return new SetTracerSettingsPacket(buf.readVarInt(), buf.readUtf(24), buf.readUtf(24));
        }

        public static void handle(SetTracerSettingsPacket pkt, Supplier<NetworkEvent.Context> ctxSupplier) {
            NetworkEvent.Context ctx = ctxSupplier.get();
            ctx.enqueueWork(() -> {
                ServerPlayer sender = ctx.getSender();
                if (sender == null || pkt.slot < 0 || pkt.slot >= sender.getInventory().getContainerSize()) return;
                net.minecraft.world.item.ItemStack stack = sender.getInventory().getItem(pkt.slot);
                if (com.tacz.guns.api.item.IGun.getIGunOrNull(stack) == null) return;
                dev.steelpact.tweaks.tracer.TracerSettings.TracerColor c =
                    dev.steelpact.tweaks.tracer.TracerSettings.TracerColor.byNameOrDefault(pkt.colorName, null);
                dev.steelpact.tweaks.tracer.TracerSettings.TracerPattern p =
                    dev.steelpact.tweaks.tracer.TracerSettings.TracerPattern.byNameOrDefault(pkt.patternName, null);
                dev.steelpact.tweaks.tracer.TracerSettings.setSettings(stack, c, p);
                sender.inventoryMenu.broadcastChanges();
            });
            ctx.setPacketHandled(true);
        }
    }

    public static final class FarExplosionPacket {
        private final double x, y, z;
        private final float radius;
        private final int[] chunkCoords;
        private final boolean spawnParticles;

        public FarExplosionPacket(double x, double y, double z, float radius,
                                  int[] chunkCoords, boolean spawnParticles) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.radius = radius;
            this.chunkCoords = chunkCoords == null ? new int[0] : chunkCoords;
            this.spawnParticles = spawnParticles;
        }

        public static void encode(FarExplosionPacket pkt, FriendlyByteBuf buf) {
            buf.writeDouble(pkt.x);
            buf.writeDouble(pkt.y);
            buf.writeDouble(pkt.z);
            buf.writeFloat(pkt.radius);
            buf.writeBoolean(pkt.spawnParticles);
            int len = Math.min(32, pkt.chunkCoords.length);
            buf.writeVarInt(len);
            for (int i = 0; i < len; i++) {
                buf.writeInt(pkt.chunkCoords[i]);
            }
        }

        public static FarExplosionPacket decode(FriendlyByteBuf buf) {
            double x = buf.readDouble();
            double y = buf.readDouble();
            double z = buf.readDouble();
            float r = buf.readFloat();
            boolean spawn = buf.readBoolean();
            int len = Math.min(32, buf.readVarInt());
            int[] coords = new int[len];
            for (int i = 0; i < len; i++) {
                coords[i] = buf.readInt();
            }
            return new FarExplosionPacket(x, y, z, r, coords, spawn);
        }

        public static void handle(FarExplosionPacket pkt, Supplier<NetworkEvent.Context> ctxSupplier) {
            NetworkEvent.Context ctx = ctxSupplier.get();
            ctx.enqueueWork(() -> net.minecraftforge.fml.DistExecutor.unsafeRunWhenOn(
                net.minecraftforge.api.distmarker.Dist.CLIENT,
                () -> () -> dev.steelpact.tweaks.vfx.FarExplosionClient.handle(
                    pkt.x, pkt.y, pkt.z, pkt.radius, pkt.chunkCoords, pkt.spawnParticles
                )
            ));
            ctx.setPacketHandled(true);
        }
    }
}
