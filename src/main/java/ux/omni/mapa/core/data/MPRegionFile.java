package ux.omni.mapa.core.data;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public final class MPRegionFile {

    public static final int CHUNKS_PER_REGION = 32;

    public final File file;
    public final MPCoord regionCoord;
    public final boolean[][] chunkExists = new boolean[CHUNKS_PER_REGION][CHUNKS_PER_REGION];

    public MPRegionFile(File file, MPCoord regionCoord) {
        this.file = file;
        this.regionCoord = regionCoord;
    }

    public boolean hasChunk(int cx, int cz) {
        return chunkExists[cx][cz];
    }

    public Iterable<MPCoord> iterateExistingChunks() {
        List<MPCoord> list = new ArrayList<>();

        for (int x = 0; x < CHUNKS_PER_REGION; x++) {
            for (int z = 0; z < CHUNKS_PER_REGION; z++) {
                if (chunkExists[x][z]) {
                    int worldX = regionCoord.x * CHUNKS_PER_REGION + x;
                    int worldZ = regionCoord.z * CHUNKS_PER_REGION + z;
                    list.add(MPCoord.from(worldX, worldZ));
                }
            }
        }
        return list;
    }
}
