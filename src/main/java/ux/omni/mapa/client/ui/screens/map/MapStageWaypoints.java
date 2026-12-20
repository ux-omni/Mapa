package ux.omni.mapa.client.ui.screens.map;

import net.minecraft.client.render.renderer.GLRenderer;
import ux.omni.mapa.client.MPClient;
import ux.omni.mapa.client.ui.screens.settings.Settings;
import ux.omni.mapa.client.ui.screens.waypoint.Waypoint;
import ux.omni.mapa.client.ui.screens.waypoint.Waypoints;
import ux.omni.mapa.core.MPConstants;
import ux.omni.mapa.client.platform.NAPainter;

import java.util.Set;

public class MapStageWaypoints implements MapStage {

    public boolean showLabels = true;


    private static final int[] ICONS_PER_ROW = {11, 15, 11, 15, 12, 4, 11, 9};

    @Override
    public void draw(MapContext ctx, Set<Long> visibleRegions, int activeLayer) {
        drawWaypointIcons(ctx);
        if (showLabels && Settings.showWaypointLabels) {
            drawWaypointLabels(ctx);
        }
    }

    private void drawWaypointIcons(MapContext ctx) {
        NAPainter p = MPClient.get().getPlatform().painter;

        for (Waypoint wp : Waypoints.getAll()) {
            if (!wp.visible) continue;

            double x = wp.x * MPConstants.PIXELS_PER_CANVAS_UNIT;
            double z = wp.z * MPConstants.PIXELS_PER_CANVAS_UNIT;

            float s = (float)((8.0 * Settings.waypointScale) / ctx.zoom);
            int argb = 0xFF000000 | (wp.color & 0xFFFFFF);

            int[] pos = getIconPosition(wp.iconIndex);
            final int col = pos[0];
            final int row = pos[1];

            drawUpright(ctx, x, z, s, 0, () -> {
                p.drawMapIcon(col, row, -0.5f, -0.5f, 1.0f, argb);
            });
        }
    }

    private int[] getIconPosition(int linearIndex) {
        int current = linearIndex;
        for (int r = 0; r < ICONS_PER_ROW.length; r++) {
            if (current < ICONS_PER_ROW[r]) {
                return new int[]{current, r};
            }
            current -= ICONS_PER_ROW[r];
        }
        return new int[]{0, 0};
    }

    private void drawWaypointLabels(MapContext ctx) {
        for (Waypoint wp : Waypoints.getAll()) {
            if (!wp.visible) continue;

            double x = wp.x * MPConstants.PIXELS_PER_CANVAS_UNIT;
            double z = wp.z * MPConstants.PIXELS_PER_CANVAS_UNIT;
            double s = 1.0 / ctx.zoom;

            drawUpright(ctx, x, z, (float)s, 0, () -> {
                int w = MPClient.get().getPlatform().painter.getStringWidth(wp.name);
                MPClient.get().getPlatform().painter.drawString(wp.name, -(w / 2) + 1, 11, 0xFF000000);
                MPClient.get().getPlatform().painter.drawString(wp.name, -(w / 2), 10, 0xFFFFFFFF);
            });
        }
    }

    private void drawUpright(MapContext ctx, double worldX, double worldZ, float scale, float yawRad, Runnable draw) {
        GLRenderer.pushFrame();
        GLRenderer.modelM4f().translate((float)worldX, (float)worldZ, 0);
        GLRenderer.modelM4f().rotate(-ctx.rotation, 0, 0, 1);
        if (yawRad != 0) GLRenderer.modelM4f().rotate(yawRad, 0, 0, 1);
        GLRenderer.modelM4f().scale(scale, scale, 1);
        draw.run();
        GLRenderer.popFrame();
    }
}
