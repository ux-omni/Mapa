package ux.omni.vanillalib.api.world;

import net.minecraft.core.block.Block;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.block.entity.TileEntity;
import java.util.HashMap;
import java.util.Map;

/**
 * A lightweight schematic storage for Litematica-like mods.
 */
public class Schematic implements LevelView {
    private final Vec3i size;
    private final short[] blocks; // Block IDs
    private final byte[] metadata;
    private final Map<BlockPos, TileEntity> tileEntities = new HashMap<>();

    public Schematic(int width, int height, int length) {
        this.size = new Vec3i(width, height, length);
        this.blocks = new short[width * height * length];
        this.metadata = new byte[width * height * length];
    }

    public void setBlock(int x, int y, int z, Block<?> block, int meta) {
        int index = getIndex(x, y, z);
        if (index >= 0 && index < blocks.length) {
            blocks[index] = (short) block.id();
            metadata[index] = (byte) meta;
        }
    }

    @Override
    public Block<?> getBlock(BlockPos pos) {
        int index = getIndex(pos.getX(), pos.getY(), pos.getZ());
        if (index >= 0 && index < blocks.length) {
            return Blocks.blocksList[blocks[index]];
        }
        return null;
    }

    @Override
    public int getBlockMetadata(BlockPos pos) {
        int index = getIndex(pos.getX(), pos.getY(), pos.getZ());
        return (index >= 0 && index < metadata.length) ? metadata[index] : 0;
    }

    @Override
    public TileEntity getTileEntity(BlockPos pos) {
        return tileEntities.get(pos);
    }

    private int getIndex(int x, int y, int z) {
        return (y * size.getZ() + z) * size.getX() + x;
    }

    public Vec3i getSize() {
        return size;
    }
}
