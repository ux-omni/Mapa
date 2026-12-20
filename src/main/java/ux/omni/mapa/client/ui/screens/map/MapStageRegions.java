package ux.omni.mapa.client.ui.screens.map;

import ux.omni.mapa.client.MPClient;
import ux.omni.mapa.client.texture.TextureProvider;
import ux.omni.mapa.core.LayerRegistry;
import ux.omni.mapa.core.data.MPCoord;

import java.util.Set;

import static ux.omni.mapa.core.MPConstants.PIXELS_PER_CANVAS_REGION;
import static ux.omni.mapa.core.MPConstants.PIXELS_PER_CANVAS_UNIT;

public class MapStageRegions implements MapStage {
    public float alpha = 1.0f;

    @Override
    public void draw(MapContext ctx, Set<Long> visibleRegions, int layerId) {



        boolean isDayOrNight = (layerId == LayerRegistry.DAY_LAYER || layerId == LayerRegistry.NIGHT_LAYER);

        for (long key : visibleRegions) {
            MPCoord coord = MPCoord.fromKey(key);
            if (isDayOrNight) {
                int bgTexId = TextureProvider.getTexture(coord, LayerRegistry.BACKGROUND_LAYER);
                if (bgTexId != -1) {
                    drawRegionTexture(coord.x, coord.z, bgTexId);
                }
            }

            int texId = TextureProvider.getTexture(coord, layerId);
            if (texId != -1) {
                drawRegionTexture(coord.x, coord.z, texId);
            }
        }
    }

    private void drawRegionTexture(int rx, int rz, int texId) {
        double worldX = rx * 32 * 16;
        double worldZ = rz * 32 * 16;

        int px = (int) (worldX * PIXELS_PER_CANVAS_UNIT);
        int pz = (int) (worldZ * PIXELS_PER_CANVAS_UNIT);

        MPClient.get().getPlatform().painter.drawTexture(texId, px, pz, PIXELS_PER_CANVAS_REGION, PIXELS_PER_CANVAS_REGION, alpha);
    }
}
