package dev.steelpact.tweaks.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.tacz.guns.client.model.BedrockAnimatedModel;
import com.tacz.guns.client.model.bedrock.BedrockModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.item.ItemDisplayContext;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(value = BedrockAnimatedModel.class, remap = false)
public abstract class TaczBedrockAnimatedModelCompatMixin {
    public void render(
        PoseStack matrixStack,
        ItemDisplayContext transformType,
        RenderType renderType,
        int light,
        int overlay,
        MultiBufferSource bufferSource
    ) {
        ((BedrockModel) (Object) this).render(matrixStack, transformType, renderType, light, overlay);
    }
}
