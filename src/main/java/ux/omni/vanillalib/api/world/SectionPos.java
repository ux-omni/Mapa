package ux.omni.vanillalib.api.world;

import ux.omni.vanillalib.api.util.Mth;

public record SectionPos(int x, int y, int z) {
    public static int blockToSectionCoord(int blockCoord) {
        return blockCoord >> 4;
    }

    public static int sectionToBlockCoord(int sectionCoord) {
        return sectionCoord << 4;
    }

    public static long asLong(int x, int y, int z) {
        long node = 0L;
        node |= ((long) (x & 4194303)) << 42;
        node |= ((long) (y & 1048575)) << 0;
        return node | ((long) (z & 4194303)) << 20;
    }

    public long asLong() {
        return asLong(x, y, z);
    }

    public int minBlockX() { return sectionToBlockCoord(x); }
    public int minBlockY() { return sectionToBlockCoord(y); }
    public int minBlockZ() { return sectionToBlockCoord(z); }

    public ChunkPos chunk() {
        return new ChunkPos(x, z);
    }
}
