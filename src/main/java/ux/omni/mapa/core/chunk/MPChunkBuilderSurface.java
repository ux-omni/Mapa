package ux.omni.mapa.core.chunk;

import ux.omni.mapa.client.platform.BlockAccess;
import ux.omni.mapa.client.platform.ClientWorldAccess;
import ux.omni.mapa.core.data.MPBiome;
import ux.omni.mapa.core.data.MPChunk;
import ux.omni.mapa.core.data.MPCoord;

import static ux.omni.mapa.core.MPConstants.BLOCKS_PER_MINECRAFT_CHUNK;

public class MPChunkBuilderSurface implements MPChunkBuilder {


    @Override
    public MPChunk build(MPCoord chunkCoord, ChunkWrapper wrapper) {
        MPChunk nac = new MPChunk();
        for (int z = 0; z < BLOCKS_PER_MINECRAFT_CHUNK; z++) {
            for (int x = 0; x < BLOCKS_PER_MINECRAFT_CHUNK; x++) {
                int height = wrapper.getTopSolidBlockY(x, z) - 1;
                int aboveId = wrapper.getBlockId(x, height + 1, z);
                if (BlockAccess.get().isBlock(aboveId, BlockAccess.BlockIdentifier.SNOW)) {
                    height = height + 1;
                }

                int blockId = wrapper.getBlockId(x, height, z);
                int depth = wrapper.computeFluidDepth(x, height, z);
                int blockLight = wrapper.getBlockLight(x, height + 1, z);
                int meta = wrapper.getBlockMeta(x, height, z);

                int worldBlockX = chunkCoord.x * BLOCKS_PER_MINECRAFT_CHUNK + x;
                int worldBlockZ = chunkCoord.z * BLOCKS_PER_MINECRAFT_CHUNK + z;
                MPBiome biome = ClientWorldAccess.get().getBiome(MPCoord.from(worldBlockX, worldBlockZ));
                nac.set(x, z, height, blockId, depth, blockLight, meta, biome);
            }
        }
        return nac;
    }
}
