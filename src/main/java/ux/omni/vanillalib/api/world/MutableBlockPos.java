package ux.omni.vanillalib.api.world;

public class MutableBlockPos extends BlockPos {
    public MutableBlockPos(int x, int y, int z) {
        super(x, y, z);
    }

    public MutableBlockPos set(int x, int y, int z) {
        this.x = x;
        this.y = y;
        this.z = z;
        return this;
    }

    public MutableBlockPos move(int x, int y, int z) {
        this.x += x;
        this.y += y;
        this.z += z;
        return this;
    }

    @Override
    public BlockPos immutable() {
        return new BlockPos(x, y, z);
    }
}
