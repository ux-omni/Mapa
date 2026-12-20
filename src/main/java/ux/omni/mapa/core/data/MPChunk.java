package ux.omni.mapa.core.data;

import static ux.omni.mapa.core.MPConstants.BLOCKS_PER_MINECRAFT_CHUNK;

public class MPChunk {
    public final int[] blockIds;
    public final int[] heights;
    public final int[] waterDepths;
    public final int[] meta;
    public final int[] blockLight;
    public final MPBiome[] biome;
    public boolean isEmpty = true;

    public MPChunk() {
        this.blockIds = new int[BLOCKS_PER_MINECRAFT_CHUNK * BLOCKS_PER_MINECRAFT_CHUNK];
        this.heights = new int[BLOCKS_PER_MINECRAFT_CHUNK * BLOCKS_PER_MINECRAFT_CHUNK];
        this.waterDepths = new int[BLOCKS_PER_MINECRAFT_CHUNK * BLOCKS_PER_MINECRAFT_CHUNK];
        this.blockLight = new int[BLOCKS_PER_MINECRAFT_CHUNK * BLOCKS_PER_MINECRAFT_CHUNK];
        this.meta = new int[BLOCKS_PER_MINECRAFT_CHUNK * BLOCKS_PER_MINECRAFT_CHUNK];
        this.biome = new MPBiome[BLOCKS_PER_MINECRAFT_CHUNK * BLOCKS_PER_MINECRAFT_CHUNK];
    }

    public static int index(int x, int z) {
        return z * BLOCKS_PER_MINECRAFT_CHUNK + x;
    }

    public void set(int x, int z, int height, int blockId, int depth, int blockLight, int meta, MPBiome biome) {
        int i = index(x, z);
        this.heights[i] = height;
        this.blockIds[i] = blockId;
        this.waterDepths[i] = depth;
        this.blockLight[i] = blockLight;
        this.meta[i] = meta;
        this.biome[i] = biome;
        if (blockId != 0) {
            isEmpty = false;
        }
    }

}
