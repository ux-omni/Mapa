package ux.omni.mapa.client.platform;

import ux.omni.mapa.core.chunk.ChunkWrapper;
import ux.omni.mapa.core.data.*;

import java.io.File;
import java.util.List;

public abstract class ClientWorldAccess {

    private static ClientWorldAccess instance;

    public static void set(ClientWorldAccess worldAccess) {
        instance = worldAccess;
    }

    public static ClientWorldAccess get() {
        return instance;
    }


    public abstract MPWorldInfo getWorldInfo();

    public abstract String getOfflineSaveName();

    public abstract File getDimDirectory(File worldDir);

    public abstract MPBiome getBiome(MPCoord blockCoord);

    public abstract List<MPEntity> getEntities();

    public abstract List<MPEntity> getPlayers();

    public abstract MPEntity getPlayer();

    public abstract ChunkWrapper getChunk(MPCoord chunkCoord);

    public abstract ChunkWrapper getChunkFromDisk(MPCoord chunkCoord, File dimDir);

    public abstract List<MPRegionFile> getRegionFiles(File dimDir);
}
