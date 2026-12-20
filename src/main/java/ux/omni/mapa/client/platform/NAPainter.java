package ux.omni.mapa.client.platform;

import net.minecraft.client.render.renderer.GLRenderer;
import net.minecraft.client.render.renderer.State;
import net.minecraft.client.render.renderer.BlendFactor;
import net.minecraft.client.render.renderer.Shaders;
import net.minecraft.client.render.tessellator.TessellatorShader;
import ux.omni.mapa.client.texture.TextureProvider;
import org.lwjgl.opengl.GL11;

public abstract class NAPainter {
    public void drawRect(int x1, int y1, int x2, int y2, int argbColor) {
        drawRect((float)x1, (float)y1, (float)x2, (float)y2, argbColor);
    }

    public void drawRect(float x1, float y1, float x2, float y2, int argbColor) {
        float a = (argbColor >> 24 & 255) / 255f;
        float r = (argbColor >> 16 & 255) / 255f;
        float g = (argbColor >> 8 & 255) / 255f;
        float b = (argbColor & 255) / 255f;

        GLRenderer.pushFrame();
        GLRenderer.setShader(Shaders.COLOR);
        GLRenderer.enableState(State.BLEND);
        GLRenderer.setBlendFunc(BlendFactor.SRC_ALPHA, BlendFactor.ONE_MINUS_SRC_ALPHA);

        TessellatorShader t = GLRenderer.getTessellator();
        t.startDrawingQuads();
        t.setColor4f(r, g, b, a);
        t.addVertex(x1, y2, 0.0);
        t.addVertex(x2, y2, 0.0);
        t.addVertex(x2, y1, 0.0);
        t.addVertex(x1, y1, 0.0);
        t.draw();
        GLRenderer.popFrame();

        GLRenderer.setColor4f(1f, 1f, 1f, 1f);
        Shaders.INTERFACE.bind();
        GLRenderer.globalSetUniforms(Shaders.INTERFACE);
    }

    public void drawLine(float x1, float y1, float x2, float y2) {
        GLRenderer.pushFrame();
        GLRenderer.setShader(Shaders.COLOR);
        TessellatorShader t = GLRenderer.getTessellator();
        t.startDrawing(net.minecraft.client.render.renderer.DrawMode.LINES);
        t.addVertex(x1, y1, 0.0);
        t.addVertex(x2, y2, 0.0);
        t.draw();
        GLRenderer.popFrame();
        GLRenderer.setColor4f(1f, 1f, 1f, 1f);
        Shaders.INTERFACE.bind();
        GLRenderer.globalSetUniforms(Shaders.INTERFACE);
    }

    public void drawTexture(int textureId, int x, int y, int width, int height) {
        drawTexture(textureId, x, y, width, height, 1.0f);
    }

    public void drawTexture(int textureId, int x, int y, int width, int height, float alpha) {
        if (textureId == -1) return;
        GLRenderer.pushFrame();
        GLRenderer.setShader(Shaders.INTERFACE);
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, textureId);
        GLRenderer.enableState(State.BLEND);
        GLRenderer.setBlendFunc(BlendFactor.SRC_ALPHA, BlendFactor.ONE_MINUS_SRC_ALPHA);
        GLRenderer.setColor4f(1f, 1f, 1f, alpha);

        TessellatorShader t = GLRenderer.getTessellator();
        t.startDrawingQuads();
        t.setColor4f(1f, 1f, 1f, alpha);
        t.addVertexWithUV(x, y + height, 0, 0, 1);
        t.addVertexWithUV(x + width, y + height, 0, 1, 1);
        t.addVertexWithUV(x + width, y, 0, 1, 0);
        t.addVertexWithUV(x, y, 0, 0, 0);
        t.draw();
        GLRenderer.popFrame();
        GLRenderer.setColor4f(1f, 1f, 1f, 1f);
        Shaders.INTERFACE.bind();
        GLRenderer.globalSetUniforms(Shaders.INTERFACE);
    }

    public void drawTexturedQuad(int argb, float u1, float v1, float u2, float v2) {
        GLRenderer.setShader(Shaders.INTERFACE);
        GLRenderer.enableState(State.BLEND);
        GLRenderer.setBlendFunc(BlendFactor.SRC_ALPHA, BlendFactor.ONE_MINUS_SRC_ALPHA);
        GLRenderer.setColor1i(argb);

        TessellatorShader t = GLRenderer.getTessellator();
        t.startDrawingQuads();
        t.addVertexWithUV(-1, -1, 0, u1, v1);
        t.addVertexWithUV(-1, 1, 0, u1, v2);
        t.addVertexWithUV(1, 1, 0, u2, v2);
        t.addVertexWithUV(1, -1, 0, u2, v1);
        t.draw();
        GLRenderer.setColor4f(1f, 1f, 1f, 1f);
    }

    public void drawTexturedQuad(float u1, float v1, float u2, float v2) {
        drawTexturedQuad(0xFFFFFFFF, u1, v1, u2, v2);
    }

    public void drawTextureRegion(int textureId, float x, float y, int u, int v, int w, int h, int texW, int texH) {
        if (textureId == -1) return;
        GLRenderer.pushFrame();
        GLRenderer.setShader(Shaders.INTERFACE);
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, textureId);
        float u1 = u / (float)texW;
        float v1 = v / (float)texH;
        float u2 = (u + w) / (float)texW;
        float v2 = (v + h) / (float)texH;

        GLRenderer.enableState(State.BLEND);
        GLRenderer.setBlendFunc(BlendFactor.SRC_ALPHA, BlendFactor.ONE_MINUS_SRC_ALPHA);
        GLRenderer.setColor4f(1, 1, 1, 1);

        TessellatorShader t = GLRenderer.getTessellator();
        t.startDrawingQuads();
        t.addVertexWithUV(x, y + h, 0, u1, v2);
        t.addVertexWithUV(x + w, y + h, 0, u2, v2);
        t.addVertexWithUV(x + w, y, 0, u2, v1);
        t.addVertexWithUV(x, y, 0, u1, v1);
        t.draw();
        GLRenderer.popFrame();
        GLRenderer.setColor4f(1f, 1f, 1f, 1f);
        Shaders.INTERFACE.bind();
        GLRenderer.globalSetUniforms(Shaders.INTERFACE);
    }

    public void drawTextureRegionAtlas(int textureId, float x, float y, int u, int v, int w, int h, int texW, int texH) {
        if (textureId == -1) return;
        GLRenderer.setShader(Shaders.INTERFACE);
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, textureId);
        float u1 = u / (float)texW;
        float v1 = v / (float)texH;
        float u2 = (u + w) / (float)texW;
        float v2 = (v + h) / (float)texH;

        GLRenderer.enableState(State.BLEND);
        GLRenderer.setBlendFunc(BlendFactor.SRC_ALPHA, BlendFactor.ONE_MINUS_SRC_ALPHA);
        GLRenderer.setColor4f(1, 1, 1, 1);

        TessellatorShader t = GLRenderer.getTessellator();
        t.startDrawingQuads();
        t.addVertexWithUV(x, y + 1.0f, 0, u1, v2);
        t.addVertexWithUV(x + 1.0f, y + 1.0f, 0, u2, v2);
        t.addVertexWithUV(x + 1.0f, y, 0, u2, v1);
        t.addVertexWithUV(x, y, 0, u1, v1);
        t.draw();
        GLRenderer.setColor4f(1f, 1f, 1f, 1f);
    }

    public void drawMapIcon(int col, int row, float x, float y, float size, int argbColor) {
        int texId = TextureProvider.getMapIconsAtlas();
        if (texId == -1) return;
        GLRenderer.pushFrame();
        GLRenderer.setShader(Shaders.INTERFACE);
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, texId);

        final int CELL_SIZE = 16;
        final int ATLAS_W = 256;
        final int ATLAS_H = 128;

        float u1 = (col * CELL_SIZE) / (float) ATLAS_W;
        float v1 = (row * CELL_SIZE) / (float) ATLAS_H;
        float u2 = ((col + 1) * CELL_SIZE) / (float) ATLAS_W;
        float v2 = ((row + 1) * CELL_SIZE) / (float) ATLAS_H;

        GLRenderer.enableState(State.BLEND);
        GLRenderer.setBlendFunc(BlendFactor.SRC_ALPHA, BlendFactor.ONE_MINUS_SRC_ALPHA);
        GLRenderer.setColor1i(argbColor);

        TessellatorShader t = GLRenderer.getTessellator();
        t.startDrawingQuads();
        t.addVertexWithUV(x, y + size, 0, u1, v2);
        t.addVertexWithUV(x + size, y + size, 0, u2, v2);
        t.addVertexWithUV(x + size, y, 0, u2, v1);
        t.addVertexWithUV(x, y, 0, u1, v1);
        t.draw();
        GLRenderer.popFrame();
        GLRenderer.setColor4f(1f, 1f, 1f, 1f);
        Shaders.INTERFACE.bind();
        GLRenderer.globalSetUniforms(Shaders.INTERFACE);
    }


    public void drawIcon(int iconIndex, int x, int y, int size, int argbColor) {
        int texId = TextureProvider.getIconTexture();
        if (texId == -1) return;
        GLRenderer.pushFrame();
        GLRenderer.setShader(Shaders.INTERFACE);
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, texId);

        final int ICON_SIZE = 16;
        final int SHEET_SIZE = 128;
        final int ICONS_PER_ROW = SHEET_SIZE / ICON_SIZE;

        int iconX = (iconIndex % ICONS_PER_ROW) * ICON_SIZE;
        int iconY = (iconIndex / ICONS_PER_ROW) * ICON_SIZE;

        float u1 = iconX / (float) SHEET_SIZE;
        float v1 = iconY / (float) SHEET_SIZE;
        float u2 = (iconX + ICON_SIZE) / (float) SHEET_SIZE;
        float v2 = (iconY + ICON_SIZE) / (float) SHEET_SIZE;

        GLRenderer.enableState(State.BLEND);
        GLRenderer.setBlendFunc(BlendFactor.SRC_ALPHA, BlendFactor.ONE_MINUS_SRC_ALPHA);
        GLRenderer.setColor1i(argbColor);

        TessellatorShader t = GLRenderer.getTessellator();
        t.startDrawingQuads();
        t.addVertexWithUV(x, y + size, 0, u1, v2);
        t.addVertexWithUV(x + size, y + size, 0, u2, v2);
        t.addVertexWithUV(x + size, y, 0, u2, v1);
        t.addVertexWithUV(x, y, 0, u1, v1);
        t.draw();
        GLRenderer.popFrame();
        GLRenderer.setColor4f(1f, 1f, 1f, 1f);
        Shaders.INTERFACE.bind();
        GLRenderer.globalSetUniforms(Shaders.INTERFACE);
    }

    public void drawIconWithShadow(int iconIndex, int x, int y, int size, int argbColor) {
        int alpha = argbColor & 0xFF000000;
        int shadowRGB = (argbColor & 0x00FCFCFC) >> 2;
        int shadowColor = alpha | shadowRGB;
        drawIcon(iconIndex, x + 1, y + 1, size, shadowColor);
        drawIcon(iconIndex, x, y, size, argbColor);
    }

    public abstract int getStringWidth(String text);
    public abstract void drawString(String text, int x, int y, int color);
    public abstract void drawString(String text, int x, int y, int color, boolean shadow);
    public abstract void drawCenteredString(String text, int centerX, int y, int color);
    public abstract int getMinecraftTextureId(String string);

    public void drawStringWithShadow(String text, int x, int y, int argbColor) {
        int alpha = argbColor & 0xFF000000;
        int shadowRGB = (argbColor & 0x00FCFCFC) >> 2;
        int shadowColor = alpha | shadowRGB;
        drawString(text, x + 1, y + 1, shadowColor);
        drawString(text, x, y, argbColor);
    }
}
