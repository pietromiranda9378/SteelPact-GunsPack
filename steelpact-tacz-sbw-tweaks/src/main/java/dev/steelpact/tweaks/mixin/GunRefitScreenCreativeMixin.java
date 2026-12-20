package dev.steelpact.tweaks.mixin;

import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.api.item.attachment.AttachmentType;
import com.tacz.guns.api.item.builder.AttachmentItemBuilder;
import com.tacz.guns.client.animation.screen.RefitTransform;
import com.tacz.guns.client.gui.GunRefitScreen;
import com.tacz.guns.client.gui.components.refit.InventoryAttachmentSlot;
import com.tacz.guns.client.gui.components.refit.RefitTurnPageButton;
import com.tacz.guns.client.sound.SoundPlayManager;
import com.tacz.guns.resource.index.CommonAttachmentIndex;
import com.tacz.guns.sound.SoundManager;
import dev.steelpact.tweaks.AttachmentDebloatManager;
import dev.steelpact.tweaks.health.TarkovHealthNet;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * In Creative mode ONLY, populates TaCZ's GunRefitScreen (Z menu) with every registered
 * compatible attachment for the selected slot, allowing instant equipping without fetching
 * attachments one by one from the Creative menu.
 *
 * Server-validated via TarkovHealthNet.CreativeRefitAttachmentPacket (strict isCreative() check).
 * Survival / Adventure mode stays 100% vanilla TaCZ.
 */
@Mixin(value = GunRefitScreen.class, remap = false)
public abstract class GunRefitScreenCreativeMixin extends Screen {

    @Shadow
    private int currentPage;

    protected GunRefitScreenCreativeMixin(Component title) {
        super(title);
    }

    @Inject(method = "addInventoryAttachmentButtons()V", at = @At("HEAD"), cancellable = true)
    private void steelpact$populateAllAttachmentsInCreative(CallbackInfo ci) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || !player.isCreative()) {
            return;
        }
        AttachmentType currentType = RefitTransform.getCurrentTransformType();
        if (currentType == AttachmentType.NONE) {
            return;
        }
        ItemStack gunStack = player.getMainHandItem();
        IGun iGun = IGun.getIGunOrNull(gunStack);
        if (iGun == null) {
            return;
        }
        ci.cancel();

        Inventory inv = player.getInventory();
        Set<ResourceLocation> seen = new HashSet<>();
        List<ItemStack> compatible = new ArrayList<>();

        for (Map.Entry<ResourceLocation, CommonAttachmentIndex> entry : TimelessAPI.getAllCommonAttachmentIndex()) {
            ResourceLocation id = entry.getKey();
            CommonAttachmentIndex idx = entry.getValue();
            if (id == null || idx == null || idx.getType() != currentType) {
                continue;
            }
            if (AttachmentDebloatManager.isHiddenAttachment(id)) {
                continue;
            }
            if (!seen.add(id)) {
                continue;
            }
            ItemStack attStack = AttachmentItemBuilder.create().setId(id).build();
            if (attStack.isEmpty() || !iGun.allowAttachment(gunStack, attStack)) {
                continue;
            }
            compatible.add(attStack);
        }

        compatible.sort(Comparator.comparing(s -> s.getHoverName().getString().toLowerCase(java.util.Locale.ROOT)));

        int total = compatible.size();
        int maxPage = total <= 0 ? 0 : (total - 1) / 8;
        if (this.currentPage > maxPage) {
            this.currentPage = maxPage;
        } else if (this.currentPage < 0) {
            this.currentPage = 0;
        }

        int startX = this.width - 30;
        int startY = 50;
        int from = this.currentPage * 8;
        int to = Math.min(total, from + 8);
        int y = startY;

        for (int i = from; i < to; i++) {
            ItemStack attStack = compatible.get(i);
            ResourceLocation attId = com.tacz.guns.api.item.IAttachment.getIAttachmentOrNull(attStack) != null
                ? com.tacz.guns.api.item.IAttachment.getIAttachmentOrNull(attStack).getAttachmentId(attStack)
                : null;
            if (attId == null) {
                continue;
            }
            InventoryAttachmentSlot slot = new InventoryAttachmentSlot(startX, y, attStack, inv, btn -> {
                SoundPlayManager.playerRefitSound(attStack, player, SoundManager.INSTALL_SOUND);
                TarkovHealthNet.sendCreativeRefit(inv.selected, currentType, attId);
            });
            this.addRenderableWidget(slot);
            y += 18;
        }

        if (this.currentPage > 0) {
            this.addRenderableWidget(new RefitTurnPageButton(startX, startY - 10, true, btn -> {
                if (this.currentPage > 0) {
                    this.currentPage--;
                    this.init();
                }
            }));
        }
        if (this.currentPage < maxPage) {
            this.addRenderableWidget(new RefitTurnPageButton(startX, startY + 144 + 2, false, btn -> {
                if (this.currentPage < maxPage) {
                    this.currentPage++;
                    this.init();
                }
            }));
        }
    }
}
