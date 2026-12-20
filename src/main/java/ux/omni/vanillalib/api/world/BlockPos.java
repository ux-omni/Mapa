package ux.omni.vanillalib.api.world;

/**
 * Modern-style BlockPos for BTA.
 * Immutable and packable.
 */
public class BlockPos extends Vec3i {
    public static final BlockPos ZERO = new BlockPos(0, 0, 0);

    public BlockPos(int x, int y, int z) {
        super(x, y, z);
    }

    public static BlockPos of(long packed) {
        return new BlockPos(getX(packed), getY(packed), getZ(packed));
    }

    public static long pack(int x, int y, int z) {
        long l = 0L;
        l |= ((long)x & 67108863L) << 38;
        l |= ((long)y & 4095L);
        l |= ((long)z & 67108863L) << 12;
        return l;
    }

    public static int getX(long packed) { return (int)(packed >> 38); }
    public static int getY(long packed) { return (int)(packed & 4095L); }
    public static int getZ(long packed) { return (int)(packed << 26 >> 38); }

    public long asLong() {
        return pack(getX(), getY(), getZ());
    }

    public BlockPos offset(int x, int y, int z) {
        return new BlockPos(getX() + x, getY() + y, getZ() + z);
    }

    public BlockPos above() { return offset(0, 1, 0); }
    public BlockPos below() { return offset(0, -1, 0); }
    public BlockPos north() { return offset(0, 0, -1); }
    public BlockPos south() { return offset(0, 0, 1); }
    public BlockPos west() { return offset(-1, 0, 0); }
    public BlockPos east() { return offset(1, 0, 0); }

    public BlockPos immutable() {
        return this;
    }
}
