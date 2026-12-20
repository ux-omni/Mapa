package ux.omni.mapa.core.data;

import ux.omni.mapa.core.chunk.MPChunkBuilder;

public final class MPLayer {
    public final int id;
    public final String name;
    public final MPChunkBuilder builder;
    public final boolean usesBlockLight;
    public final boolean generateFromExisting;

    public MPLayer(int id, String name, MPChunkBuilder builder, boolean usesBlockLight, boolean generateFromExisting) {
        this.id = id;
        this.name = name;
        this.builder = builder;
        this.usesBlockLight = usesBlockLight;
        this.generateFromExisting = generateFromExisting;
    }
}
