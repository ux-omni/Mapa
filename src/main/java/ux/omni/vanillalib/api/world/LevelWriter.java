package ux.omni.vanillalib.api.world;

import net.minecraft.core.block.Block;

/**
 * Interface for modifying world blocks.
 */
public interface LevelWriter {
    boolean setBlock(BlockPos pos, Block<?> block, int metadata, int flags);

    default boolean setBlock(BlockPos pos, Block<?> block, int metadata) {
        return setBlock(pos, block, metadata, 3); // 3 is default notify + update
    }
}
