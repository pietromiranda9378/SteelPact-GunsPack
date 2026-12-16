package dev.steelpact.tweaks.mixin;

import dev.steelpact.tweaks.health.TarkovHealthHandler;
import me.xjqsh.lrtactical.api.item.IConsumable;
import me.xjqsh.lrtactical.item.ConsumableItem;
import me.xjqsh.lrtactical.item.index.ConsumableIndex;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ConsumableItem.class, remap = false)
public abstract class ConsumableItemMixin {
    private static final ResourceLocation CARFAK_ID = new ResourceLocation("lrtactical", "carfak");
    private static final ResourceLocation AI2_ID = new ResourceLocation("lrtactical", "ai2");

    @Inject(method = "getMaxDamage", at = @At("HEAD"), cancellable = true)
    private void steelpact$carfakMaxDamage(ItemStack stack, CallbackInfoReturnable<Integer> cir) {
        IConsumable c = IConsumable.of(stack);
        if (c == null) return;
        ResourceLocation id = c.getId(stack);
        if (CARFAK_ID.equals(id)) {
            cir.setReturnValue(2000);
        } else if (AI2_ID.equals(id)) {
            cir.setReturnValue(200);
        }
    }

    @Inject(method = "consumeAfterUse", at = @At("HEAD"), cancellable = true)
    private void steelpact$carfakConsumeByHp(ItemStack stack, LivingEntity entity, ConsumableIndex index, CallbackInfo ci) {
        if (index != null && (CARFAK_ID.equals(index.getId()) || AI2_ID.equals(index.getId()))) {
            if (entity instanceof ServerPlayer player) {
                int cost = TarkovHealthHandler.consumeLastCarHealCost(player.getUUID());
                if (cost > 0) {
                    stack.hurtAndBreak(cost, player, e -> e.broadcastBreakEvent(EquipmentSlot.MAINHAND));
                }
            }
            ci.cancel();
        }
    }
}
