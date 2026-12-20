package ux.omni.mapa.core;

import ux.omni.mapa.core.chunk.ChunkRenderer;
import ux.omni.mapa.core.chunk.ChunkWrapper;
import ux.omni.mapa.core.data.*;
import ux.omni.mapa.core.storage.MPRegionStorage;
import ux.omni.mapa.core.util.LogUtil;

import java.io.File;
import java.util.List;
import java.util.function.BiFunction;

public class MPRegionGenerator {

    private final List<MPRegionFile> regions;
    private final BiFunction<MPCoord, File, ChunkWrapper> chunkProvider;
    private final BiFunction<Integer, MPCoord, File> outputFileProvider;

    public MPRegionGenerator(
            List<MPRegionFile> regions,
            BiFunction<MPCoord, File, ChunkWrapper> chunkProvider,
            BiFunction<Integer, MPCoord, File> outputFileProvider
    ) {
        this.regions = regions;
        this.chunkProvider = chunkProvider;
        this.outputFileProvider = outputFileProvider;
    }

    public void generateAll() {
        int counter = 0;
        final int total = regions.size();
        for (MPRegionFile regionFile : regions) {
            generateRegion(regionFile);
            LogUtil.info("[{}/{}] Generated data for region {}", ++counter, total, regionFile.regionCoord);
        }
    }

    private void generateRegion(MPRegionFile regionFile) {

        for (MPLayer layer : LayerRegistry.getLayers()) {
            if (!layer.generateFromExisting) continue;

            MPRegionPixelData regionPixels = buildRegionPixels(regionFile, layer.id);
            File out = outputFileProvider.apply(layer.id, regionFile.regionCoord);
            MPRegionStorage.get().saveRegionBlocking(regionFile.regionCoord, regionPixels, out);
        }
    }

    private MPRegionPixelData buildRegionPixels(MPRegionFile regionFile, int layerId) {
        MPRegionPixelData region = new MPRegionPixelData();
        MPLayer layer = LayerRegistry.get(layerId);
        for (MPCoord chunkCoord : regionFile.iterateExistingChunks()) {
            ChunkWrapper wrapper = chunkProvider.apply(chunkCoord, regionFile.file.getParentFile().getParentFile());
            if (wrapper == null) continue;

            MPChunk chunk = layer.builder.build(chunkCoord, wrapper);
            ChunkRenderer.render(region, chunkCoord, chunk, layer.usesBlockLight);
        }
        return region;
    }
}
