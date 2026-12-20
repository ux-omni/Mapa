package ux.omni.mapa.server;

import ux.omni.mapa.core.chunk.ChunkWrapper;
import ux.omni.mapa.core.data.MPCoord;
import ux.omni.mapa.core.data.MPEntity;
import ux.omni.mapa.core.data.MPRegionFile;

import java.io.File;
import java.nio.file.Path;
import java.util.List;

public interface ServerPlatform {

    String getLevelName();

    MPRegionFile getRegionFile(File regionFile);

    List<MPRegionFile> getRegionFiles(int dim);

    Path getRegionDirectory(int dim);

    List<MPEntity> getPlayers(int dim);

    ChunkWrapper getChunk(int dim, MPCoord chunkCoord);
}
