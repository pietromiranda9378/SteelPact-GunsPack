package dev.steelpact.tweaks.health;

import me.xjqsh.lrtactical.api.item.IConsumable;
import me.xjqsh.lrtactical.init.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.IItemDecorator;
import net.minecraftforge.client.event.RegisterItemDecorationsEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;

import java.util.List;

public final class MedicalItemClientHandler {
    private MedicalItemClientHandler() {}

    public static void onRegisterItemDecorations(RegisterItemDecorationsEvent event) {
        event.register(ModItems.CONSUMABLE.get(), new MedicalUsesDecorator());
    }

    public static void onItemTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        IConsumable consumable = IConsumable.of(stack);
        if (consumable == null) return;

        String id = consumable.getId(stack).toString();
        List<Component> lines = event.getToolTip();

        switch (id) {
            case "lrtactical:ai2" -> {
                int max = Math.max(1, stack.getMaxDamage());
                int rem = Math.max(0, max - stack.getDamageValue());
                lines.add(Component.literal("Sistema Médico:").withStyle(ChatFormatting.GOLD));
                lines.add(Component.literal("• Cura até 60 HP por uso (1 durabilidade gasta por 1 HP curado)").withStyle(ChatFormatting.GRAY));
                lines.add(Component.literal("• Estanca 1 sangramento leve").withStyle(ChatFormatting.GRAY));
                lines.add(Component.literal("• Durabilidade: " + rem + " / " + max).withStyle(ChatFormatting.GREEN));
            }
            case "lrtactical:carfak" -> {
                int max = Math.max(1, stack.getMaxDamage());
                int rem = Math.max(0, max - stack.getDamageValue());
                lines.add(Component.literal("Sistema Médico:").withStyle(ChatFormatting.GOLD));
                lines.add(Component.literal("• Cura até 100 HP por uso (1 durabilidade gasta por 1 HP curado)").withStyle(ChatFormatting.GRAY));
                lines.add(Component.literal("• Estanca 1 sangramento pesado + todos os sangramentos leves").withStyle(ChatFormatting.GRAY));
                lines.add(Component.literal("• Durabilidade: " + rem + " / " + max).withStyle(ChatFormatting.GREEN));
            }
            case "lrtactical:blood_pack" -> {
                lines.add(Component.literal("Sistema Médico:").withStyle(ChatFormatting.GOLD));
                lines.add(Component.literal("• Transfusão: cura até 50 HP de membros").withStyle(ChatFormatting.GRAY));
                lines.add(Component.literal("• Recupera 50% do HP máximo perdido por cirurgia").withStyle(ChatFormatting.GRAY));
                lines.add(Component.literal("• Uso único (empilhável até 2)").withStyle(ChatFormatting.DARK_GRAY));
            }
            case "lrtactical:cms" -> {
                addUsesHeader(lines, stack);
                lines.add(Component.literal("• Cirurgia: restaura membro zerado (25 HP, -30% HP máx.)").withStyle(ChatFormatting.GRAY));
                lines.add(Component.literal("• Também cura fratura ou aplica cura leve (+20 HP)").withStyle(ChatFormatting.GRAY));
            }
            case "lrtactical:surv12" -> {
                addUsesHeader(lines, stack);
                lines.add(Component.literal("• Cirurgia avançada: restaura membro zerado (40 HP, -15% HP máx.)").withStyle(ChatFormatting.GRAY));
                lines.add(Component.literal("• Também cura fratura ou aplica cura leve (+30 HP)").withStyle(ChatFormatting.GRAY));
            }
            case "lrtactical:goldenstar", "stimshot:golden_star" -> {
                addUsesHeader(lines, stack);
                lines.add(Component.literal("• Analgésico: 10 min sem mancar ou tremer com dor/fratura").withStyle(ChatFormatting.GRAY));
                lines.add(Component.literal("• Correr com perna zerada/fraturada ainda causa dano a cada 2 passos").withStyle(ChatFormatting.DARK_GRAY));
            }
            case "stimshot:adrenaline_stim" -> {
                lines.add(Component.literal("Sistema Médico (Imunossupressor):").withStyle(ChatFormatting.GOLD));
                lines.add(Component.literal("• Regeneração lenta por 2 min (vida vanilla + membros)").withStyle(ChatFormatting.GRAY));
                lines.add(Component.literal("• Analgésico (Painkiller) por 2 min").withStyle(ChatFormatting.GRAY));
                lines.add(Component.literal("• Cura sangramentos leves/pesados ativos e dá imunidade por 1 min").withStyle(ChatFormatting.GREEN));
            }
            case "stimshot:cigars" -> {
                lines.add(Component.literal("Combate:").withStyle(ChatFormatting.GOLD));
                lines.add(Component.literal("• Imunidade à supressão por 3 segundos").withStyle(ChatFormatting.AQUA));
            }
            case "lrtactical:ibuprofen" -> {
                addUsesHeader(lines, stack);
                lines.add(Component.literal("• Analgésico: 5 min sem mancar ou tremer com dor/fratura").withStyle(ChatFormatting.GRAY));
                lines.add(Component.literal("• Correr com perna zerada/fraturada ainda causa dano a cada 2 passos").withStyle(ChatFormatting.DARK_GRAY));
            }
            case "lrtactical:vaseline" -> {
                addUsesHeader(lines, stack);
                lines.add(Component.literal("• Analgésico: 3 min sem mancar ou tremer com dor/fratura").withStyle(ChatFormatting.GRAY));
                lines.add(Component.literal("• Correr com perna zerada/fraturada ainda causa dano a cada 2 passos").withStyle(ChatFormatting.DARK_GRAY));
            }
            case "lrtactical:amoxycillin" -> {
                addUsesHeader(lines, stack);
                lines.add(Component.literal("• Reservado para tratamento de radiação HBM (em breve)").withStyle(ChatFormatting.GRAY));
            }
            default -> {}
        }
    }

    private static void addUsesHeader(List<Component> lines, ItemStack stack) {
        lines.add(Component.literal("Sistema Médico:").withStyle(ChatFormatting.GOLD));
        int max = stack.getMaxDamage();
        if (max > 0) {
            int rem = Math.max(0, max - stack.getDamageValue());
            lines.add(Component.literal("• Usos restantes: " + rem + " / " + max).withStyle(ChatFormatting.GREEN));
        }
    }

    private static final class MedicalUsesDecorator implements IItemDecorator {
        @Override
        public boolean render(GuiGraphics gg, Font font, ItemStack stack, int xOffset, int yOffset) {
            int max = stack.getMaxDamage();
            if (max <= 0) return false;
            int rem = Math.max(0, max - stack.getDamageValue());
            String text = (max <= 99) ? (rem + "/" + max) : String.valueOf(rem);
            float ratio = (float) rem / (float) max;
            int color = ratio > 0.5f ? 0xFF55FF55 : (ratio > 0.2f ? 0xFFFFFF55 : 0xFFFF5555);

            float scale = 0.52f;
            int textWidth = Math.round(font.width(text) * scale);
            int drawX = xOffset + 16 - textWidth;
            int drawY = yOffset + 9;

            gg.pose().pushPose();
            gg.pose().translate(drawX, drawY, 200);
            gg.pose().scale(scale, scale, 1.0f);
            gg.drawString(font, text, 0, 0, color, true);
            gg.pose().popPose();
            return true;
        }
    }
}
