package ux.omni.vanillalib.api.world;

import ux.omni.vanillalib.api.util.Mth;

import java.util.stream.Stream;

public record ChunkPos(int x, int z) {
    public static final long INVALID_CHUNK_POS = pack(1875066, 1875066);

    public long pack() {
        return pack(this.x, this.z);
    }

    public static long pack(int x, int z) {
        return (long)x & 4294967295L | ((long)z & 4294967295L) << 32;
    }

    public static ChunkPos unpack(long pos) {
        return new ChunkPos(getX(pos), getZ(pos));
    }

    public static int getX(long pos) {
        return (int)(pos & 4294967295L);
    }

    public static int getZ(long pos) {
        return (int)(pos >>> 32 & 4294967295L);
    }

    public int getMinBlockX() { return x << 4; }
    public int getMinBlockZ() { return z << 4; }
    public int getMaxBlockX() { return (x << 4) + 15; }
    public int getMaxBlockZ() { return (z << 4) + 15; }

    @Override
    public String toString() {
        return "[" + this.x + ", " + this.z + "]";
    }
}
