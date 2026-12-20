package ux.omni.mapa.client.ui.screens.map;

import net.minecraft.client.render.renderer.GLRenderer;
import ux.omni.mapa.client.ui.elements.UIScaleInfo;
import ux.omni.mapa.core.MPConstants;
import ux.omni.mapa.core.data.MPCoord;
import org.lwjgl.opengl.GL11;

import java.util.HashSet;
import java.util.Set;

public class MapViewport {

    private final MapContext ctx = new MapContext();

    private boolean dragging = false;
    private int dragStartX = -1;
    private int dragStartY = -1;

    private boolean rotating = false;
    private int rotateStartX = -1;
    private float rotateStartAngle = 0f;


    private final Set<Long> visibleRegions = new HashSet<>();

    public void initViewport(int x, int y, int w, int h) {
        ctx.canvasX = x;
        ctx.canvasY = y;
        ctx.canvasW = w;
        ctx.canvasH = h;
    }

    public void updateMouse(int mouseX, int mouseY) {
        ctx.mouseX = mouseX;
        ctx.mouseY = mouseY;
    }

    public void dragStart(int mouseX, int mouseY) {
        dragging = true;
        dragStartX = mouseX;
        dragStartY = mouseY;
    }

    public void dragMove(int mouseX, int mouseY) {
        if (!dragging) return;

        float dx = mouseX - dragStartX;
        float dy = mouseY - dragStartY;

        float cos = (float) Math.cos(-ctx.rotation);
        float sin = (float) Math.sin(-ctx.rotation);

        float worldDX = (dx * cos - dy * sin) / ctx.zoom;
        float worldDY = (dx * sin + dy * cos) / ctx.zoom;

        ctx.scrollX -= worldDX;
        ctx.scrollY -= worldDY;

        dragStartX = mouseX;
        dragStartY = mouseY;
    }

    public void dragEnd() {
        dragging = false;
    }

    public void rotateStart(int mouseX, int mouseY) {
        rotating = true;
        rotateStartX = mouseX;
        rotateStartAngle = ctx.rotation;
    }

    public void rotateMove(int mouseX, int mouseY) {
        if (!rotating) return;

        float dx = mouseX - rotateStartX;


        float deltaAngle = -dx * (float) Math.PI / 200f;

        ctx.rotation = rotateStartAngle + deltaAngle;
    }

    public void rotateEnd() {
        rotating = false;
    }

    public void setRotation(float rot) {
        this.ctx.rotation = rot;
    }


    public void setZoom(float zoom) {
        ctx.zoom = zoom;
    }

    public void zoom(int amount) {
        if (amount == 0) return;

        float oldZoom = ctx.zoom;
        ctx.zoom *= (amount > 0) ? 1.1f : 1f / 1.1f;
        ctx.zoom = Math.max(MapConfig.MIN_ZOOM, Math.min(MapConfig.MAX_ZOOM, ctx.zoom));

        float localX = ctx.mouseX - ctx.canvasX - ctx.canvasW / 2f;
        float localY = ctx.mouseY - ctx.canvasY - ctx.canvasH / 2f;

        float cos = (float) Math.cos(ctx.rotation);
        float sin = (float) Math.sin(ctx.rotation);

        float rotatedX = localX * cos + localY * sin;
        float rotatedY = -localX * sin + localY * cos;

        float worldX = ctx.scrollX + rotatedX / oldZoom;
        float worldY = ctx.scrollY + rotatedY / oldZoom;

        ctx.scrollX = worldX - rotatedX / ctx.zoom;
        ctx.scrollY = worldY - rotatedY / ctx.zoom;
    }


    public void centerOn(float worldX, float worldY) {
        ctx.scrollX = worldX - (ctx.canvasW / 2f);
        ctx.scrollY = worldY - (ctx.canvasH / 2f);
    }

    public void begin(UIScaleInfo scaleInfo) {
        GL11.glEnable(GL11.GL_SCISSOR_TEST);

        GL11.glScissor(
                ctx.canvasX * scaleInfo.scaleFactor,
                (scaleInfo.scaledHeight - (ctx.canvasY + ctx.canvasH)) * scaleInfo.scaleFactor,
                ctx.canvasW * scaleInfo.scaleFactor,
                ctx.canvasH * scaleInfo.scaleFactor
        );

        GLRenderer.pushFrame();

        GLRenderer.modelM4f().translate(ctx.canvasX, ctx.canvasY, 0);

        float pivotX = ctx.canvasW / 2f;
        float pivotY = ctx.canvasH / 2f;

        GLRenderer.modelM4f().translate(pivotX, pivotY, 0);
        GLRenderer.modelM4f().rotate(ctx.rotation, 0, 0, 1);
        GLRenderer.modelM4f().scale(ctx.zoom, ctx.zoom, 1);
        GLRenderer.modelM4f().translate(-pivotX, -pivotY, 0);

        GLRenderer.modelM4f().translate(-ctx.scrollX, -ctx.scrollY, 0);
    }


    public void end() {
        GLRenderer.popFrame();
        GL11.glDisable(GL11.GL_SCISSOR_TEST);
    }


    public Set<Long> computeVisibleRegions() {
        visibleRegions.clear();

        float pivotX = ctx.canvasW / 2f;
        float pivotY = ctx.canvasH / 2f;

        float[][] corners = {
                {0, 0},
                {ctx.canvasW, 0},
                {0, ctx.canvasH},
                {ctx.canvasW, ctx.canvasH}
        };

        float cos = (float) Math.cos(ctx.rotation);
        float sin = (float) Math.sin(ctx.rotation);

        float minX = Float.MAX_VALUE;
        float maxX = -Float.MAX_VALUE;
        float minY = Float.MAX_VALUE;
        float maxY = -Float.MAX_VALUE;

        for (float[] p : corners) {
            float x = p[0];
            float y = p[1];

            x -= pivotX;
            y -= pivotY;

            x /= ctx.zoom;
            y /= ctx.zoom;

            float rx = x * cos - y * sin;
            float ry = x * sin + y * cos;

            rx += pivotX;
            ry += pivotY;

            rx += ctx.scrollX;
            ry += ctx.scrollY;

            minX = Math.min(minX, rx);
            maxX = Math.max(maxX, rx);
            minY = Math.min(minY, ry);
            maxY = Math.max(maxY, ry);
        }

        double leftBlock = minX / MPConstants.PIXELS_PER_CANVAS_UNIT;
        double rightBlock = maxX / MPConstants.PIXELS_PER_CANVAS_UNIT;
        double topBlock = minY / MPConstants.PIXELS_PER_CANVAS_UNIT;
        double bottomBlock = maxY / MPConstants.PIXELS_PER_CANVAS_UNIT;

        int startChunkX = (int) Math.floor(leftBlock / MPConstants.BLOCKS_PER_MINECRAFT_CHUNK);
        int endChunkX = (int) Math.floor(rightBlock / MPConstants.BLOCKS_PER_MINECRAFT_CHUNK);
        int startChunkZ = (int) Math.floor(topBlock / MPConstants.BLOCKS_PER_MINECRAFT_CHUNK);
        int endChunkZ = (int) Math.floor(bottomBlock / MPConstants.BLOCKS_PER_MINECRAFT_CHUNK);

        int startRegionX = Math.floorDiv(startChunkX, MPConstants.CHUNKS_PER_MINECRAFT_REGION);
        int endRegionX = Math.floorDiv(endChunkX, MPConstants.CHUNKS_PER_MINECRAFT_REGION);
        int startRegionZ = Math.floorDiv(startChunkZ, MPConstants.CHUNKS_PER_MINECRAFT_REGION);
        int endRegionZ = Math.floorDiv(endChunkZ, MPConstants.CHUNKS_PER_MINECRAFT_REGION);

        // Clamp maximum visible region span per axis to 40 to protect framerate at extreme zoom
        final int MAX_SPAN = 40;
        if (endRegionX - startRegionX > MAX_SPAN) {
            int midX = (startRegionX + endRegionX) / 2;
            startRegionX = midX - MAX_SPAN / 2;
            endRegionX = midX + MAX_SPAN / 2;
        }
        if (endRegionZ - startRegionZ > MAX_SPAN) {
            int midZ = (startRegionZ + endRegionZ) / 2;
            startRegionZ = midZ - MAX_SPAN / 2;
            endRegionZ = midZ + MAX_SPAN / 2;
        }

        for (int rx = startRegionX; rx <= endRegionX; rx++) {
            for (int rz = startRegionZ; rz <= endRegionZ; rz++) {
                visibleRegions.add(MPCoord.toKey(rx, rz));
            }
        }

        return visibleRegions;
    }

    public MapContext getContext() {
        return ctx;
    }
}
