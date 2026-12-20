package ux.omni.vanillalib.api.render.block;

import ux.omni.vanillalib.api.render.VertexConsumer;
import ux.omni.vanillalib.api.render.PoseStack;
import ux.omni.vanillalib.api.render.light.LightPipeline;
import ux.omni.vanillalib.api.render.light.QuadLightData;
import ux.omni.vanillalib.api.render.model.BakedModel;
import ux.omni.vanillalib.api.render.model.BakedQuad;
import ux.omni.vanillalib.api.render.model.VanillaQuad;
import ux.omni.vanillalib.api.world.BlockPos;
import net.minecraft.core.block.Block;
import net.minecraft.core.util.helper.Side;

import java.util.List;
import java.util.Random;

public class BlockRenderer {
    private final QuadLightData lightData = new QuadLightData();
    private final VanillaQuad quad = new VanillaQuad();
    private final Random random = new Random();

    /**
     * Renders a block using a modern BakedModel system.
     */
    public void renderModel(PoseStack poseStack, Block<?> block, BlockPos pos, BakedModel model, LightPipeline pipeline, VertexConsumer buffer) {
        random.setSeed(42L); // Fixed seed for consistent block randomization if needed

        // 1. Render sided quads (cullable)
        for (Side side : Side.values()) {
            // In a real world, here we would check block.shouldSideBeRendered
            renderQuads(poseStack, block, pos, model.getQuads(block, side, random), pipeline, buffer, side);
        }

        // 2. Render non-sided quads (general)
        renderQuads(poseStack, block, pos, model.getQuads(block, null, random), pipeline, buffer, null);
    }

    private void renderQuads(PoseStack poseStack, Block<?> block, BlockPos pos, List<BakedQuad> quads, LightPipeline pipeline, VertexConsumer buffer, Side side) {
        if (quads == null || quads.isEmpty()) return;

        for (BakedQuad bakedQuad : quads) {
            // Unpack baked data into our mutable quad
            bakedQuad.pipe(quad);

            // Apply block color if necessary
            if (bakedQuad.hasTint()) {
                applyTint(quad, block, pos, bakedQuad.getTintIndex());
            }

            // Calculate lighting
            pipeline.calculate(quad, pos, lightData, side != null ? side : bakedQuad.getSide());

            // Emit to vertex buffer
            quad.emit(poseStack.last().pose, buffer, lightData);
        }
    }

    private void applyTint(VanillaQuad quad, Block<?> block, BlockPos pos, int tintIndex) {
        // Here we would call block.getColorMultiplier(pos) or similar
        int color = 0xFFFFFFFF; // Placeholder
        for (int i = 0; i < 4; i++) {
            quad.color(i, color);
        }
    }
}
