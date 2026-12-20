package ux.omni.mapa.client.cache;

import ux.omni.mapa.client.platform.ClientWorldAccess;
import ux.omni.mapa.core.LayerRegistry;
import ux.omni.mapa.core.MPPaths;
import ux.omni.mapa.core.data.MPCoord;
import ux.omni.mapa.core.data.MPRegionPixelData;
import ux.omni.mapa.core.storage.MPRegionStorage;

import java.io.File;
import java.nio.file.Path;
import java.util.*;

public class NARegionPixelCache {

    private final Queue<Long> dirtyQueue = new ArrayDeque<>();
    private final Set<Long> dirtySet = new HashSet<>();
    private final Set<Long> missingFiles = Collections.synchronizedSet(new HashSet<>());

    private static final int CACHE_SIZE = 1024;

    private static NARegionPixelCache instance;

    private NARegionPixelCache() {
    }

    public static NARegionPixelCache get() {
        if (instance == null) {
            instance = new NARegionPixelCache();
        }
        return instance;
    }

    private final Map<Long, MPRegionPixelData[]> regions =
            new LinkedHashMap<Long, MPRegionPixelData[]>(CACHE_SIZE, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<Long, MPRegionPixelData[]> eldest) {
                    if (size() > CACHE_SIZE) {
                        MPRegionPixelData[] arr = eldest.getValue();
                        if (arr != null) {
                            for (MPRegionPixelData r : arr) {
                                if (r != null) r.deleteTexture();
                            }
                        }
                        return true;
                    }
                    return false;
                }
            };


    public MPRegionPixelData getOrCreateRegion(int layerId, MPCoord region) {
        MPRegionPixelData r = getRegionInternal(layerId, region);
        if (r == null) {
            r = new MPRegionPixelData();
            put(layerId, region, r);
        }
        return r;
    }

    public MPRegionPixelData getRegion(int layerId, MPCoord coord) {
        MPRegionPixelData data = getRegionInternal(layerId, coord);

        if (data == null && (layerId == LayerRegistry.DAY_LAYER || layerId == LayerRegistry.NIGHT_LAYER)) {
            data = getRegionInternal(LayerRegistry.BACKGROUND_LAYER, coord);
        }

        return data;
    }


    private MPRegionPixelData getRegionInternal(int layerId, MPCoord coord) {
        long key = coord.toKey();

        MPRegionPixelData[] arr = regions.get(key);
        if (arr != null && layerId < arr.length && arr[layerId] != null)
            return arr[layerId];

        long fileKey = ((long) layerId << 52) ^ key;
        if (missingFiles.contains(fileKey)) return null;

        if (ClientWorldAccess.get() == null || ClientWorldAccess.get().getWorldInfo() == null) return null;

        int dim = ClientWorldAccess.get().getWorldInfo().getDimensionId();
        boolean isMultiplayer = ClientWorldAccess.get().getWorldInfo().isMultiplayer();
        Path dir = MPPaths.getWorldMapStoragePath(layerId, dim, !isMultiplayer);
        File rFile = dir.resolve("region_" + coord.x + "_" + coord.z + ".png").toFile();

        if (!rFile.exists()) {
            missingFiles.add(fileKey);
            return null;
        }

        Optional<MPRegionPixelData> loaded = MPRegionStorage.get().loadRegion(coord, rFile);
        if (loaded.isPresent()) {
            if (arr == null) {
                arr = new MPRegionPixelData[LayerRegistry.getLayers().size() + 1];
                regions.put(key, arr);
            } else if (layerId >= arr.length) {
                arr = Arrays.copyOf(arr, LayerRegistry.getLayers().size() + 1);
                regions.put(key, arr);
            }

            arr[layerId] = loaded.get();
            return arr[layerId];
        }

        missingFiles.add(fileKey);
        return null;
    }

    public void invalidateMissingFile(int layerId, MPCoord coord) {
        long fileKey = ((long) layerId << 52) ^ coord.toKey();
        missingFiles.remove(fileKey);
    }

    public void put(int layerId, MPCoord coord, MPRegionPixelData region) {
        long key = coord.toKey();
        MPRegionPixelData[] arr = regions.get(key);
        if (arr == null || layerId >= arr.length) {
            arr = new MPRegionPixelData[LayerRegistry.getLayers().size() + 1];
            regions.put(key, arr);
        }
        arr[layerId] = region;
        invalidateMissingFile(layerId, coord);
    }

    public void markDirty(MPCoord coord) {
        long key = coord.toKey();
        if (dirtySet.add(key)) {
            dirtyQueue.add(key);
        }
    }

    public Long pollDirty() {
        Long key = dirtyQueue.poll();
        if (key != null) dirtySet.remove(key);
        return key;
    }

    public void clear() {
        for (MPRegionPixelData[] arr : regions.values()) {
            if (arr == null) continue;
            for (MPRegionPixelData r : arr) {
                if (r != null) r.deleteTexture();
            }
            Arrays.fill(arr, null);
        }

        regions.clear();
        dirtyQueue.clear();
        dirtySet.clear();
        missingFiles.clear();
    }

    public int getRegionCount() {
        return regions.size();
    }

    public int getTotalCount() {
        int total = 0;
        for (MPRegionPixelData[] arr : regions.values()) {
            if (arr == null) continue;
            for (MPRegionPixelData region : arr) {
                if (region != null) total++;
            }
        }
        return total;
    }

    public int getDirtyQueueSize() {
        return dirtyQueue.size();
    }
}
