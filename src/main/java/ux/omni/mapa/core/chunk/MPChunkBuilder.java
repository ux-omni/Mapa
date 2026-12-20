package ux.omni.mapa.core.chunk;

import ux.omni.mapa.core.data.MPChunk;
import ux.omni.mapa.core.data.MPCoord;

public interface MPChunkBuilder {
    MPChunk build(MPCoord chunkCoord, ChunkWrapper wrapper);
}
