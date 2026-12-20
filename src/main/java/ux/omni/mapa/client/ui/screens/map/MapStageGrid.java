package ux.omni.mapa.client.ui.screens.map;

import net.minecraft.client.render.renderer.BlendFactor;
import net.minecraft.client.render.renderer.DrawMode;
import net.minecraft.client.render.renderer.GLRenderer;
import net.minecraft.client.render.renderer.Shaders;
import net.minecraft.client.render.renderer.State;
import net.minecraft.client.render.tessellator.TessellatorShader;
import ux.omni.mapa.client.MPClient;
import ux.omni.mapa.client.ui.screens.settings.Settings;

import ux.omni.mapa.core.MPConstants;

import java.util.Set;

import static ux.omni.mapa.core.MPConstants.PIXELS_PER_CANVAS_CHUNK;

public class MapStageGrid implements MapStage {
    @Override
    public void draw(MapContext ctx, Set<Long> visibleRegions, int activeLayer) {
        if (!Settings.mapGrid) return;

        if (ctx.zoom < 0.08f) {
            // Extreme zoom out: grid lines would overlap completely and murder FPS
            return;
        } else if (ctx.zoom < 0.25f) {
            // Medium-low zoom: draw clean 32-chunk region grid (512 blocks)
            drawGrid(MPConstants.PIXELS_PER_CANVAS_REGION, 0x664488aa, ctx);
        } else {
            // Close zoom: draw standard chunk grid (16 blocks)
            drawGrid(PIXELS_PER_CANVAS_CHUNK, 0xFF5b5b5b, ctx);
        }
    }


    public void drawGrid(double cellSize, int argbColor, MapContext ctx) {
        float fCell = (float) cellSize;

        float pivotX = ctx.canvasW / 2f;
        float pivotY = ctx.canvasH / 2f;

        float left = ctx.scrollX + (0f - pivotX) / ctx.zoom;
        float top = ctx.scrollY + (0f - pivotY) / ctx.zoom;
        float right = ctx.scrollX + (ctx.canvasW - pivotX) / ctx.zoom;
        float bottom = ctx.scrollY + (ctx.canvasH - pivotY) / ctx.zoom;

        // Limit padding to only what is needed for rotation
        int paddingCells = Math.min(8, (int) Math.ceil(Math.max(ctx.canvasW, ctx.canvasH) / (fCell * ctx.zoom * 2f)));
        float pad = paddingCells * fCell;

        left -= pad;
        right += pad;
        top -= pad;
        bottom += pad;

        float startX = (float) Math.floor(left / fCell) * fCell;
        float startY = (float) Math.floor(top / fCell) * fCell;

        float maxX = right + fCell;
        float maxY = bottom + fCell;

        float a = (argbColor >> 24 & 255) / 255f;
        float r = (argbColor >> 16 & 255) / 255f;
        float g = (argbColor >> 8 & 255) / 255f;
        float b = (argbColor & 255) / 255f;

        GLRenderer.disableState(State.DITHER);
        GLRenderer.pushFrame();
        GLRenderer.setShader(Shaders.COLOR);
        GLRenderer.enableState(State.BLEND);
        GLRenderer.setBlendFunc(BlendFactor.SRC_ALPHA, BlendFactor.ONE_MINUS_SRC_ALPHA);

        TessellatorShader t = GLRenderer.getTessellator();
        t.startDrawing(DrawMode.LINES);
        t.setColor4f(r, g, b, a);

        for (float x = startX; x <= maxX; x += fCell) {
            t.addVertex(x, top - fCell, 0.0);
            t.addVertex(x, bottom + fCell, 0.0);
        }

        for (float y = startY; y <= maxY; y += fCell) {
            t.addVertex(left - fCell, y, 0.0);
            t.addVertex(right + fCell, y, 0.0);
        }

        t.draw();
        GLRenderer.popFrame();

        GLRenderer.setColor4f(1f, 1f, 1f, 1f);
        Shaders.INTERFACE.bind();
        GLRenderer.globalSetUniforms(Shaders.INTERFACE);
    }
}
