package ux.omni.mapa.client.ui.hud;

import ux.omni.mapa.client.MPClient;
import ux.omni.mapa.client.platform.ClientWorldAccess;
import ux.omni.mapa.client.platform.NAPainter;
import ux.omni.mapa.client.ui.elements.UIScaleInfo;
import ux.omni.mapa.client.ui.screens.map.*;
import ux.omni.mapa.client.ui.screens.settings.Settings;
import ux.omni.mapa.client.ui.screens.waypoint.Waypoint;
import ux.omni.mapa.client.ui.screens.waypoint.Waypoints;
import ux.omni.mapa.core.MPConstants;
import ux.omni.mapa.core.chunk.ChunkWrapper;
import ux.omni.mapa.core.data.MPBiome;
import ux.omni.mapa.core.data.MPCoord;
import ux.omni.mapa.core.data.MPEntity;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class MinimapRenderer {
    private final MapViewport viewport = new MapViewport();
    private final MapStageRegions stageRegions = new MapStageRegions();
    private final MapStageGrid stageGrid = new MapStageGrid();
    private final MapStageEntities stageEntities = new MapStageEntities();
    private final MapStageWaypoints stageWaypoints = new MapStageWaypoints();
    private int activeLayer = 0;

    private static final int[] ICONS_PER_ROW = {11, 15, 11, 15, 12, 4, 11, 9};
    private static final String[] DIRECTIONS_8 = {"S", "SW", "W", "NW", "N", "NE", "E", "SE"};

    private void chooseMinimapActiveLayer() {
        if (ClientWorldAccess.get().getWorldInfo().hasCeiling()) {
            activeLayer = 2;
        } else {
            switch (Settings.minimapRenderMode) {
                case Day: activeLayer = 0; break;
                case Night: activeLayer = 1; break;
                case Cave: activeLayer = 2; break;
                case Auto: {
                    long time = ClientWorldAccess.get().getWorldInfo().getTime() % 24000L;
                    boolean day = time < 12000L;
                    MPEntity player = ClientWorldAccess.get().getPlayer();
                    if (player == null) return;
                    ChunkWrapper chunk = ClientWorldAccess.get().getChunk(MPCoord.from(player.chunkX, player.chunkZ));
                    int skyLight = chunk != null ? chunk.getSkyLight(player.localX, (int) Math.floor(player.y), player.localZ) : 0;
                    activeLayer = (skyLight == 0) ? 2 : (day ? 0 : 1);
                }
                break;
                default: break;
            }
        }
    }

    private boolean isEnlarged = false;

    public void toggleEnlarge() {
        this.isEnlarged = !this.isEnlarged;
    }

    public boolean isEnlarged() {
        return isEnlarged;
    }

    public void setEnlarged(boolean enlarged) {
        this.isEnlarged = enlarged;
    }

    public void tick() {
        stageWaypoints.showLabels = false;
        stageEntities.showLabels = false;
        stageEntities.setDisplayMode(Settings.minimapEntityDisplayMode);
        chooseMinimapActiveLayer();
    }

    public void render(UIScaleInfo scaleInfo) {
        if (!Settings.minimapEnabled) return;
        setupViewport(scaleInfo);
        drawBackground();
        drawMinimap(scaleInfo);
        drawWaypointEdgeIndicators();
        drawHudInfo();
    }


    private void setupViewport(UIScaleInfo scaleInfo) {
        int viewportSize;
        int startX;
        int startY;

        if (isEnlarged) {
            int maxDim = Math.min(scaleInfo.scaledWidth, scaleInfo.scaledHeight);
            viewportSize = (int) (maxDim * Settings.enlargedMinimapScale);
            startX = (scaleInfo.scaledWidth - viewportSize) / 2;
            startY = (scaleInfo.scaledHeight - viewportSize) / 2;
            viewport.initViewport(startX, startY, viewportSize, viewportSize);
            viewport.setZoom(Settings.enlargedMinimapZoom);
        } else {
            Settings.MinimapPosition position = Settings.minimapPosition;
            int minimapPadding = 10;
            viewportSize = (int) (100 * Settings.minimapScale);
            int maxAllowed = Math.min(scaleInfo.scaledWidth - minimapPadding * 2, scaleInfo.scaledHeight - minimapPadding * 2);
            viewportSize = Math.min(viewportSize, maxAllowed);
            startX = 0;
            startY = 0;

            switch (position) {
                case TopLeft: startX = minimapPadding; startY = minimapPadding; break;
                case TopRight: startX = scaleInfo.scaledWidth - viewportSize - minimapPadding; startY = minimapPadding; break;
                case BottomLeft: startX = minimapPadding; startY = scaleInfo.scaledHeight - viewportSize - minimapPadding; break;
                case BottomRight: startX = scaleInfo.scaledWidth - viewportSize - minimapPadding; startY = scaleInfo.scaledHeight - viewportSize - minimapPadding; break;
            }

            viewport.initViewport(startX, startY, viewportSize, viewportSize);
            viewport.setZoom(Settings.minimapZoom);
        }

        MPEntity player = ClientWorldAccess.get().getPlayer();
        if (player != null) {
            viewport.centerOn((float) player.x * MPConstants.PIXELS_PER_CANVAS_UNIT, (float) player.z * MPConstants.PIXELS_PER_CANVAS_UNIT);
            if (Settings.minimapRotateWithPlayer && !isEnlarged) {
                float rotation = (float) Math.toRadians(-(player.yaw - 180f));
                viewport.setRotation(rotation);
            } else {
                viewport.setRotation(0);
            }
        }
    }


    private float[] worldToMinimap(MapContext ctx, float worldPx, float worldPz) {
        float halfW = ctx.canvasW * 0.5f; float halfH = ctx.canvasH * 0.5f;
        float localX = worldPx - ctx.scrollX; float localY = worldPz - ctx.scrollY;
        localX -= halfW; localY -= halfH;
        localX *= ctx.zoom; localY *= ctx.zoom;
        float cosR = (float) Math.cos(ctx.rotation); float sinR = (float) Math.sin(ctx.rotation);
        float rotX = localX * cosR - localY * sinR; float rotY = localX * sinR + localY * cosR;
        return new float[]{rotX + halfW, rotY + halfH};
    }

    private float[] raycastToEdge(MapContext ctx, float startX, float startY, float dirX, float dirY) {
        float bestT = Float.MAX_VALUE; float hitX = startX; float hitY = startY;
        if (dirX < 0) { float t = -startX / dirX; if (t > 0 && t < bestT) { bestT = t; hitX = startX + dirX * t; hitY = startY + dirY * t; } }
        if (dirX > 0) { float t = (ctx.canvasW - startX) / dirX; if (t > 0 && t < bestT) { bestT = t; hitX = startX + dirX * t; hitY = startY + dirY * t; } }
        if (dirY < 0) { float t = -startY / dirY; if (t > 0 && t < bestT) { bestT = t; hitX = startX + dirX * t; hitY = startY + dirY * t; } }
        if (dirY > 0) { float t = (ctx.canvasH - startY) / dirY; if (t > 0 && t < bestT) { bestT = t; hitX = startX + dirX * t; hitY = startY + dirY * t; } }
        return new float[]{hitX, hitY};
    }

    private void drawBackground() {
        MapContext ctx = viewport.getContext();
        NAPainter painter = MPClient.get().getPlatform().painter;
        float alpha = Settings.minimapOpacity;

        if (Settings.minimapFrame == Settings.MinimapFrame.Vanilla) {
            int texId = painter.getMinecraftTextureId("/misc/mapbg.png");
            float scale = ctx.canvasW / 128f;
            int border = Math.round(7 * scale);
            int x1 = ctx.canvasX - border; int y1 = ctx.canvasY - border;
            int x2 = ctx.canvasX + ctx.canvasW + border; int y2 = ctx.canvasY + ctx.canvasH + border;
            painter.drawTexture(texId, x1, y1, x2 - x1, y2 - y1, alpha);
        } else if (Settings.minimapFrame == Settings.MinimapFrame.Simple) {
            int bgAlpha = Math.max(0, Math.min(255, (int)(0xD0 * alpha)));
            painter.drawRect(ctx.canvasX, ctx.canvasY, ctx.canvasX + ctx.canvasW, ctx.canvasY + ctx.canvasH, (bgAlpha << 24) | 0x101010);
            int borderAlpha = Math.max(0, Math.min(255, (int)(0xFF * alpha)));
            int borderCol = (borderAlpha << 24) | 0x888888;
            int bx1 = ctx.canvasX - 1;
            int by1 = ctx.canvasY - 1;
            int bx2 = ctx.canvasX + ctx.canvasW + 1;
            int by2 = ctx.canvasY + ctx.canvasH + 1;
            painter.drawRect(bx1, by1, bx2, by1 + 1, borderCol);
            painter.drawRect(bx1, by2 - 1, bx2, by2, borderCol);
            painter.drawRect(bx1, by1, bx1 + 1, by2, borderCol);
            painter.drawRect(bx2 - 1, by1, bx2, by2, borderCol);
        } else {
            int noneAlpha = Math.max(0, Math.min(255, (int)(0x80 * alpha)));
            painter.drawRect(ctx.canvasX, ctx.canvasY, ctx.canvasX + ctx.canvasW, ctx.canvasY + ctx.canvasH, (noneAlpha << 24));
        }
    }

    private void drawMinimap(UIScaleInfo scaleInfo) {
        MapContext ctx = viewport.getContext();
        viewport.begin(scaleInfo);
        Set<Long> visible = viewport.computeVisibleRegions();
        stageRegions.alpha = Settings.minimapOpacity;
        stageRegions.draw(ctx, visible, activeLayer);
        if (Settings.minimapGrid) {
            stageGrid.draw(ctx, visible, activeLayer);
        }
        if (Settings.minimapShowWaypoints) {
            stageWaypoints.draw(ctx, visible, activeLayer);
        }
        stageEntities.draw(ctx, visible, activeLayer);
        viewport.end();
    }

    private void drawWaypointEdgeIndicators() {
        if (!Settings.minimapShowWaypoints || !Settings.minimapWaypointEdge) return;
        MapContext ctx = viewport.getContext();
        MPEntity player = ClientWorldAccess.get().getPlayer();
        if (player == null) return;

        float playerPx = (float) player.x * MPConstants.PIXELS_PER_CANVAS_UNIT;
        float playerPz = (float) player.z * MPConstants.PIXELS_PER_CANVAS_UNIT;
        float[] playerMap = worldToMinimap(ctx, playerPx, playerPz);
        float mapPlayerX = playerMap[0]; float mapPlayerY = playerMap[1];

        for (Waypoint wp : Waypoints.getAll()) {
            if (!wp.visible) continue;
            float wpPx = wp.x * MPConstants.PIXELS_PER_CANVAS_UNIT;
            float wpPz = wp.z * MPConstants.PIXELS_PER_CANVAS_UNIT;
            float[] wpMap = worldToMinimap(ctx, wpPx, wpPz);
            float mapWpX = wpMap[0]; float mapWpY = wpMap[1];

            if (mapWpX >= 0 && mapWpX <= ctx.canvasW && mapWpY >= 0 && mapWpY <= ctx.canvasH) continue;

            float dirX = mapWpX - mapPlayerX; float dirY = mapWpY - mapPlayerY;
            float[] edge = raycastToEdge(ctx, mapPlayerX, mapPlayerY, dirX, dirY);
            drawWaypointIconAt(ctx.canvasX + edge[0], ctx.canvasY + edge[1], wp);
        }
    }

    private void drawWaypointIconAt(float screenX, float screenY, Waypoint wp) {
        NAPainter p = MPClient.get().getPlatform().painter;
        int argb = 0xFF000000 | (wp.color & 0xFFFFFF);

        int[] pos = getIconPosition(wp.iconIndex);
        float wpSize = Math.max(4f, 8f * Settings.waypointScale);
        float half = wpSize / 2f;

        p.drawMapIcon(pos[0], pos[1], screenX - half, screenY - half, wpSize, argb);
    }

    private int[] getIconPosition(int linearIndex) {
        int current = linearIndex;
        for (int r = 0; r < ICONS_PER_ROW.length; r++) {
            if (current < ICONS_PER_ROW[r]) return new int[]{current, r};
            current -= ICONS_PER_ROW[r];
        }
        return new int[]{0, 0};
    }

    private void drawHudInfo() {
        boolean showCoords = Settings.minimapShowCoordinates;
        boolean showBiome = Settings.minimapShowBiome;
        boolean showDir = Settings.minimapShowDirection;
        if (!showCoords && !showBiome && !showDir) return;

        MPEntity player = ClientWorldAccess.get().getPlayer();
        if (player == null) return;

        float yaw = (float) ((player.yaw % 360.0 + 360.0) % 360.0);
        int dirIndex = (int) Math.floor((yaw + 22.5f) / 45.0f) & 7;
        String dirStr = DIRECTIONS_8[dirIndex];

        int bx = (int) Math.floor(player.x);
        int by = (int) Math.floor(player.y);
        int bz = (int) Math.floor(player.z);

        List<String> lines = new ArrayList<>(2);

        if (showCoords && showDir) {
            lines.add(String.format("%d, %d, %d (%s)", bx, by, bz, dirStr));
        } else if (showCoords) {
            lines.add(String.format("%d, %d, %d", bx, by, bz));
        } else if (showDir) {
            lines.add(dirStr);
        }

        if (showBiome) {
            MPBiome biome = ClientWorldAccess.get().getBiome(MPCoord.from(bx, bz));
            if (biome != null && biome.name != null && !biome.name.isEmpty()) {
                lines.add(biome.name);
            }
        }

        if (lines.isEmpty()) return;

        MapContext ctx = viewport.getContext();
        NAPainter p = MPClient.get().getPlatform().painter;
        int centerX = ctx.canvasX + ctx.canvasW / 2;
        boolean isBottom = !isEnlarged && (Settings.minimapPosition == Settings.MinimapPosition.BottomLeft || Settings.minimapPosition == Settings.MinimapPosition.BottomRight);

        int totalH = lines.size() * 10;
        int y = isBottom ? (ctx.canvasY - totalH - 4) : (ctx.canvasY + ctx.canvasH + 5);

        for (String line : lines) {
            int textW = p.getStringWidth(line);
            p.drawRect(centerX - textW / 2 - 3, y - 1, centerX + textW / 2 + 3, y + 9, 0x70000000);
            p.drawStringWithShadow(line, centerX - textW / 2, y, 0xFFFFFFFF);
            y += 10;
        }
    }
}
