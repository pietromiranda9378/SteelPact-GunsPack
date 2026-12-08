package dev.steelpact.tweaks.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.tacz.guns.client.model.bedrock.BedrockPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemDisplayContext;
import org.spongepowered.asm.mixin.Mixin;

/**
 * Provides TaCZ 1.2.0 BedrockPart.render(..., MultiBufferSource) overload on TaCZ 1.1.8.
 */
@Mixin(value = BedrockPart.class, remap = false)
public abstract class TaczBedrockPartCompatMixin {

    public void render(
        PoseStack poseStack,
        ItemDisplayContext transformType,
        VertexConsumer consumer,
        int light,
        int overlay,
        float red,
        float green,
        float blue,
        float alpha,
        MultiBufferSource bufferSource
    ) {
        ((BedrockPart) (Object) this).render(poseStack, transformType, consumer, light, overlay, red, green, blue, alpha);
    }
}
