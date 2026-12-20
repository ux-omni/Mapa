package ux.omni.mapa.core;

import ux.omni.mapa.core.chunk.MPChunkBuilderSurface;
import ux.omni.mapa.client.MPChunkBuilderCave;
import ux.omni.mapa.core.data.MPLayer;

import java.util.ArrayList;
import java.util.List;

public class LayerRegistry {

    private static final List<MPLayer> LAYERS = new ArrayList<>();

    public static final int DAY_LAYER = 0;
    public static final int NIGHT_LAYER = 1;
    public static final int CAVE_LAYER = 2;
    public static final int BACKGROUND_LAYER = 3;

    static {
        LAYERS.add(new MPLayer(DAY_LAYER, "Day", new MPChunkBuilderSurface(), false, true));
        LAYERS.add(new MPLayer(NIGHT_LAYER, "Night", new MPChunkBuilderSurface(), true, true ));
        LAYERS.add(new MPLayer(CAVE_LAYER, "Cave", new MPChunkBuilderCave(), true, false));
        LAYERS.add(new MPLayer(BACKGROUND_LAYER, "Background", new MPChunkBuilderSurface(), false, false));
    }

    public static List<MPLayer> getLayers() {
        return LAYERS;
    }

    public static MPLayer get(int id) {
        for (MPLayer layer : LAYERS) {
            if (layer.id == id) return layer;
        }
        return LAYERS.get(0);
    }
}
