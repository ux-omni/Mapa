package ux.omni.mapa.client;

import ux.omni.mapa.client.platform.ClientWorldAccess;
import ux.omni.mapa.core.chunk.ChunkWrapper;
import ux.omni.mapa.core.chunk.MPChunkBuilder;
import ux.omni.mapa.core.data.MPBiome;
import ux.omni.mapa.core.data.MPChunk;
import ux.omni.mapa.core.data.MPCoord;
import ux.omni.mapa.core.data.MPEntity;
import ux.omni.mapa.core.data.MPWorldInfo;

public class MPChunkBuilderCave implements MPChunkBuilder {
    @Override
    public MPChunk build(MPCoord chunkCoord, ChunkWrapper wrapper) {
        MPEntity player = ClientWorldAccess.get().getPlayer();
        int playerY = (player != null) ? (int) player.y : 64;
        MPChunk chunk = new MPChunk();

        for (int z = 0; z < 16; z++) {
            for (int x = 0; x < 16; x++) {

                int floorY = findTopmostCaveFloor(wrapper, x, z, playerY);

                if (floorY < 0) {
                    chunk.set(x, z, -1, 0, 0, 0, 0, null);
                    continue;
                }

                int blockId = wrapper.getBlockId(x, floorY, z);
                int blockLight = wrapper.getBlockLight(x, floorY, z);
                int meta = wrapper.getBlockMeta(x, floorY, z);

                int worldX = chunkCoord.x * 16 + x;
                int worldZ = chunkCoord.z * 16 + z;
                MPBiome biome = ClientWorldAccess.get().getBiome(MPCoord.from(worldX, worldZ));
                chunk.set(x, z, floorY, blockId, 0, blockLight, meta, biome);
            }
        }
        return chunk;
    }


    private static int findTopmostCaveFloor(ChunkWrapper chunk, int x, int z, int playerY) {
        MPWorldInfo worldInfo = ClientWorldAccess.get().getWorldInfo();
        int worldHeight = (worldInfo != null) ? worldInfo.getWorldHeight() : 256;
        int startY = Math.min(playerY, worldHeight - 1);

        for (int y = startY; y > 1; y--) {

            int block = chunk.getBlockId(x, y, z);

            if (block != 0) continue;

            if (chunk.getSkyLight(x, y, z) > 0) continue;

            for (int fy = y - 1; fy > 0; fy--) {
                int floorBlock = chunk.getBlockId(x, fy, z);
                if (floorBlock != 0) {
                    return fy;
                }
            }

            return -1;
        }

        return -1;
    }
}
