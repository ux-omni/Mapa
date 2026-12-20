package ux.omni.mapa.client.ui.screens.map;

import ux.omni.mapa.client.MPClient;
import ux.omni.mapa.client.platform.ClientWorldAccess;
import ux.omni.mapa.client.texture.TextureProvider;
import ux.omni.mapa.client.ui.screens.settings.Settings;
import ux.omni.mapa.core.MPConstants;
import ux.omni.mapa.core.data.MPCoord;

import java.util.Random;
import java.util.Set;

import static ux.omni.mapa.core.MPConstants.CHUNKS_PER_MINECRAFT_REGION;
import static ux.omni.mapa.core.MPConstants.PIXELS_PER_CANVAS_CHUNK;

public class MapStageSlime implements MapStage {
    @Override
    public void draw(MapContext ctx, Set<Long> visibleRegions, int activeLayer) {
        if (!Settings.showSlimeChunks) return;
        // LOD: Slime chunks are 16x16 blocks. At zoom < 0.25f chunks are indistinguishable
        // and checking 1024 chunks per region across hundreds of visible regions causes severe lag.
        if (ctx.zoom < 0.25f) return;
        if (ClientWorldAccess.get() == null || ClientWorldAccess.get().getWorldInfo() == null) return;
        long worldSeed = ClientWorldAccess.get().getWorldInfo().getSeed();

        for (long key : visibleRegions) {
            MPCoord coord = MPCoord.fromKey(key);
            int texId = TextureProvider.getTexture(coord, activeLayer);
            if (texId != -1) {
                for (int x = 0; x < CHUNKS_PER_MINECRAFT_REGION; x++) {
                    for (int z = 0; z < CHUNKS_PER_MINECRAFT_REGION; z++) {
                        int worldChunkX = coord.x * CHUNKS_PER_MINECRAFT_REGION + x;
                        int worldChunkZ = coord.z * CHUNKS_PER_MINECRAFT_REGION + z;
                        if (!isSlimeChunk(worldSeed, worldChunkX, worldChunkZ)) continue;
                        drawSlimeChunkSquare(worldChunkX, worldChunkZ);
                    }
                }
            }
        }
    }


    private static boolean isSlimeChunk(long worldSeed, int worldChunkX, int worldChunkZ) {
        long seed = worldSeed
                + (long) (worldChunkX * worldChunkX) * 4987142L
                + (long) worldChunkX * 5947611L
                + (long) (worldChunkZ * worldChunkZ) * 4392871L
                + (long) worldChunkZ * 389711L
                ^ 987234911L;

        long s = (seed ^ 0x5DEECE66DL) & ((1L << 48) - 1);
        int bits, val;
        do {
            s = (s * 0x5DEECE66DL + 0xBL) & ((1L << 48) - 1);
            bits = (int) (s >>> 17);
            val = bits % 10;
        } while (bits - val + 9 < 0);

        return val == 0;
    }

    private void drawSlimeChunkSquare(int chunkX, int chunkZ) {
        double worldX = chunkX * 16;
        double worldZ = chunkZ * 16;

        int px = (int) (worldX * MPConstants.PIXELS_PER_CANVAS_UNIT);
        int pz = (int) (worldZ * MPConstants.PIXELS_PER_CANVAS_UNIT);

        int size = PIXELS_PER_CANVAS_CHUNK;

        int x1 = px + size;
        int y1 = pz + size;
        int x2 = px;
        int y2 = pz;

        MPClient.get().getPlatform().painter.drawRect(
                x1, y1, x2, y2,
                0x8000FF00
        );
    }

}
