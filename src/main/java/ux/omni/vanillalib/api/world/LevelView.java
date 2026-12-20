package ux.omni.vanillalib.api.world;

import net.minecraft.core.block.Block;
import net.minecraft.core.block.entity.TileEntity;

/**
 * A read-only view of a world, similar to BlockGetter in modern MC.
 * Useful for schematics, world editors and renderers.
 */
public interface LevelView {
    Block<?> getBlock(BlockPos pos);
    int getBlockMetadata(BlockPos pos);
    TileEntity getTileEntity(BlockPos pos);

    default Block<?> getBlock(int x, int y, int z) {
        return getBlock(new BlockPos(x, y, z));
    }
}
