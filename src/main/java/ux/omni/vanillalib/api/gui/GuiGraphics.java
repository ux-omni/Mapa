package ux.omni.vanillalib.api.gui;

import ux.omni.vanillalib.api.chat.Component;
import ux.omni.vanillalib.api.render.PoseStack;
import ux.omni.vanillalib.api.render.VertexConsumer;
import ux.omni.vanillalib.api.render.MultiBufferSource;
import ux.omni.vanillalib.api.render.RenderTypes;
import ux.omni.vanillalib.api.resources.Identifier;
import org.joml.Matrix4f;

public class GuiGraphics {
    private final PoseStack poseStack;
    private final MultiBufferSource bufferSource;
    private final Font font;

    public GuiGraphics(PoseStack poseStack, MultiBufferSource bufferSource, Font font) {
        this.poseStack = poseStack;
        this.bufferSource = bufferSource;
        this.font = font;
    }

    public PoseStack pose() { return poseStack; }

    public void drawString(String text, float x, float y, int color, boolean shadow) {
        font.drawInBatch(text, x, y, color, shadow, poseStack, bufferSource);
    }

    public void drawCenteredString(String text, float x, float y, int color) {
        drawString(text, x - font.width(text) / 2f, y, color, true);
    }

    public void drawCenteredSystemString(String text, float x, float y, int color) {
        drawCenteredString(text, x, y, color);
    }

    public void blit(Identifier texture, int x, int y, float u, float v, int width, int height, int textureWidth, int textureHeight) {
        VertexConsumer consumer = bufferSource.getBuffer(RenderTypes.guiTextured(texture));
        Matrix4f matrix = poseStack.last().pose;

        float u0 = u / (float)textureWidth;
        float v0 = v / (float)textureHeight;
        float u1 = (u + width) / (float)textureWidth;
        float v1 = (v + height) / (float)textureHeight;

        consumer.vertex(matrix, (float)x, (float)(y + height), 0).uv(u0, v1).endVertex();
        consumer.vertex(matrix, (float)(x + width), (float)(y + height), 0).uv(u1, v1).endVertex();
        consumer.vertex(matrix, (float)(x + width), (float)y, 0).uv(u1, v0).endVertex();
        consumer.vertex(matrix, (float)x, (float)y, 0).uv(u0, v0).endVertex();
    }

    public void blit(Identifier texture, int x, int y, int u, int v, int width, int height, int uWidth, int vWidth, int textureWidth, int textureHeight) {
        VertexConsumer consumer = bufferSource.getBuffer(RenderTypes.guiTextured(texture));
        Matrix4f matrix = poseStack.last().pose;

        float u0 = (float)u / (float)textureWidth;
        float v0 = (float)v / (float)textureHeight;
        float u1 = (float)(u + uWidth) / (float)textureWidth;
        float v1 = (float)(v + vWidth) / (float)textureHeight;

        consumer.vertex(matrix, (float)x, (float)(y + height), 0).uv(u0, v1).endVertex();
        consumer.vertex(matrix, (float)(x + width), (float)(y + height), 0).uv(u1, v1).endVertex();
        consumer.vertex(matrix, (float)(x + width), (float)y, 0).uv(u1, v0).endVertex();
        consumer.vertex(matrix, (float)x, (float)y, 0).uv(u0, v0).endVertex();
    }

    public void fill(int x1, int y1, int x2, int y2, int color) {
        VertexConsumer consumer = bufferSource.getBuffer(RenderTypes.GUI_COLOR);
        Matrix4f matrix = poseStack.last().pose;

        consumer.vertex(matrix, (float)x1, (float)y2, 0).color(color).endVertex();
        consumer.vertex(matrix, (float)x2, (float)y2, 0).color(color).endVertex();
        consumer.vertex(matrix, (float)x2, (float)y1, 0).color(color).endVertex();
        consumer.vertex(matrix, (float)x1, (float)y1, 0).color(color).endVertex();
    }
}
