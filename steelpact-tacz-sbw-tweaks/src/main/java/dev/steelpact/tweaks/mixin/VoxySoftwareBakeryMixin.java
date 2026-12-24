package dev.steelpact.tweaks.mixin;

import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.model.data.ModelData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.List;

/**
 * Neo-Voxy <-> Forge 1.20.1 / HBM block compatibility patch.
 *
 * Neo-Voxy's SoftwareModelTextureBakery.bakeBlockModel calls vanilla's 3-arg
 * BakedModel.getQuads(state, side, rand) instead of Forge's 5-arg overload
 * getQuads(state, side, rand, ModelData.EMPTY, renderType). Modded blocks
 * (especially HBM / Golem-Core connected textures, disguised blocks, and
 * multi-layer models) can return empty quads on the 3-arg call, causing
 * invisible blocks and visual artifacts in distant LODs.
 */
@Mixin(targets = "me.cortex.voxy.client.core.model.bakery.SoftwareModelTextureBakery", remap = false)
public abstract class VoxySoftwareBakeryMixin {

    @Redirect(
        method = "bakeBlockModel(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/client/renderer/RenderType;)Z",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/resources/model/BakedModel;m_213637_(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/Direction;Lnet/minecraft/util/RandomSource;)Ljava/util/List;",
            remap = false
        ),
        remap = false,
        require = 0
    )
    private List<BakedQuad> steelpact$getForgeQuads(
        BakedModel model,
        BlockState state,
        Direction side,
        RandomSource random,
        BlockState ownerState,
        RenderType renderType
    ) {
        if (model == null) {
            return List.of();
        }
        try {
            // 1. Forge 5-arg overload with the requested RenderType
            List<BakedQuad> quads = model.getQuads(state, side, random, ModelData.EMPTY, renderType);
            if (quads != null && !quads.isEmpty()) {
                return quads;
            }
            // 2. Fallback to null RenderType (catches HBM/Golem-Core multi-layer & custom RenderType blocks)
            if (renderType != null) {
                quads = model.getQuads(state, side, random, ModelData.EMPTY, null);
                if (quads != null && !quads.isEmpty()) {
                    return quads;
                }
            }
        } catch (Throwable ignored) {
            // Fall back safely to vanilla 3-arg call below
        }
        return model.getQuads(state, side, random);
    }
}
