package ux.omni.vanillalib.api.gui.render;

import ux.omni.vanillalib.api.render.PoseStack;
import ux.omni.vanillalib.api.render.RenderPipeline;
import ux.omni.vanillalib.api.render.VertexConsumer;
import ux.omni.vanillalib.api.resources.Identifier;
import org.joml.Matrix4f;

public class GuiRenderer {

    public void blit(PoseStack poseStack, Identifier texture, int x, int y, float u, float v, int width, int height, int textureWidth, int textureHeight) {
        // Here we build vertices in a modern way
        Matrix4f matrix = poseStack.last().pose;
        float u0 = u / (float)textureWidth;
        float v0 = v / (float)textureHeight;
        float u1 = (u + width) / (float)textureWidth;
        float v1 = (v + height) / (float)textureHeight;

        // In 26_2, we would get a VertexConsumer from a BufferSource
        // We'll simulate this for now.
    }

    public void fill(PoseStack poseStack, int x1, int y1, int x2, int y2, int color) {
        // Implementation for filling color
    }
}
