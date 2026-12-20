package ux.omni.mapa.core.chunk;

import ux.omni.mapa.core.data.MPChunk;
import ux.omni.mapa.core.data.MPCoord;
import ux.omni.mapa.core.data.MPRegionPixelData;

import static ux.omni.mapa.core.MPConstants.BLOCKS_PER_CANVAS_REGION;
import static ux.omni.mapa.core.MPConstants.BLOCKS_PER_MINECRAFT_CHUNK;

public class ChunkRenderer {

    private static final ChunkColorEngine colorEngine = new ChunkColorEngine();

    public static void render(MPRegionPixelData region, MPCoord chunkCoord, MPChunk chunk, boolean useBlockLight) {
        if (chunk == null) return;

        int[] pixels = region.getPixels();

        int regionBlockOffsetX = (chunkCoord.x & 31) * BLOCKS_PER_MINECRAFT_CHUNK;
        int regionBlockOffsetZ = (chunkCoord.z & 31) * BLOCKS_PER_MINECRAFT_CHUNK;

        for (int localZ = 0; localZ < BLOCKS_PER_MINECRAFT_CHUNK; localZ++) {
            int pixelRow = (regionBlockOffsetZ + localZ) * BLOCKS_PER_CANVAS_REGION;

            for (int localX = 0; localX < BLOCKS_PER_MINECRAFT_CHUNK; localX++) {
                int color = colorEngine.getColor(localX, localZ, chunk, useBlockLight);
                pixels[pixelRow + regionBlockOffsetX + localX] = color;
            }
        }
    }
}
