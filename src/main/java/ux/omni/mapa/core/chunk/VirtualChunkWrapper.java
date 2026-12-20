package ux.omni.mapa.core.chunk;

import net.minecraft.core.world.chunk.Chunk;
import net.minecraft.core.enums.LightLayer;

import ux.omni.mapa.client.platform.BlockAccess;

public class VirtualChunkWrapper extends ChunkWrapper {

    private final Chunk chunk;

    public VirtualChunkWrapper(Chunk chunk) {
        super(chunk, 256);
        this.chunk = chunk;
    }

    @Override
    public int getTopSolidBlockY(int x, int z) {
        int height = chunk.getHeightValue(x & 15, z & 15);
        int y = Math.min(height + 2, worldHeight - 1);
        x &= 15;
        int z0 = z & 15;

        BlockAccess blocks = BlockAccess.get();

        for (; y > 0; --y) {
            int blockId = chunk.getBlockID(x, y, z0);
            if (blocks.isBlock(blockId, BlockAccess.BlockIdentifier.GLASS)) continue;
            if (blocks.blocksMovement(blockId) || blocks.isFluid(blockId)) return y + 1;
        }

        return -1;
    }

    @Override
    public int getBlockId(int x, int y, int z) {
        return chunk.getBlockID(x, y, z);
    }

    @Override
    public int getBlockMeta(int x, int y, int z) {
        return chunk.getBlockMetadata(x, y, z);
    }

    @Override
    public int getBlockLight(int x, int y, int z) {
        return chunk.getBrightness(LightLayer.Block, x, y, z);
    }

    @Override
    public int getSkyLight(int x, int y, int z) {
        return chunk.getBrightness(LightLayer.Sky, x, y, z);
    }
}
