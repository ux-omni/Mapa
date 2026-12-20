package ux.omni.mapa.client.io;

import ux.omni.mapa.client.cache.NARegionPixelCache;
import ux.omni.mapa.client.platform.ClientWorldAccess;
import ux.omni.mapa.core.LayerRegistry;
import ux.omni.mapa.core.MPPaths;
import ux.omni.mapa.core.data.MPCoord;
import ux.omni.mapa.core.data.MPLayer;
import ux.omni.mapa.core.data.MPRegionPixelData;
import ux.omni.mapa.core.storage.MPRegionStorage;

import java.io.File;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

public class MapSaver {

    private static MapSaver instance;

    public static MapSaver get() {
        if (instance == null) instance = new MapSaver();
        return instance;
    }

    private static final int BATCH_SIZE = 4;

    private final NARegionPixelCache cache = NARegionPixelCache.get();
    private final MPRegionStorage storage = MPRegionStorage.get();

    private final BlockingQueue<SaveTask> queue = new LinkedBlockingQueue<>();
    private final Map<String, SaveTask> pending = new java.util.concurrent.ConcurrentHashMap<>();

    private Thread workerThread;
    private volatile boolean running = false;
    private volatile boolean shutdownRequested = false;

    private MapSaver() {
    }

    public void start() {
        if (running) return;
        running = true;
        shutdownRequested = false;

        workerThread = new Thread(this::processTasks, "NA-SaveWorker");
        workerThread.setDaemon(true);
        workerThread.start();
    }

    private static final long SAVE_INTERVAL_MS = 2000;
    private long lastSaveTime = 0;

    public void stop() {
        flushAll();
        shutdownRequested = true;
        running = false;

        if (workerThread != null) {
            workerThread.interrupt();
            try {
                workerThread.join();
            } catch (InterruptedException ignored) {
            }
        }

        workerThread = null;
        pending.clear();
    }

    public void flushAll() {
        while (true) {
            Long key = cache.pollDirty();
            if (key == null) break;
            enqueueRegion(MPCoord.fromKey(key));
        }
    }

    public void saveNextBatch() {
        if (!running) return;

        long now = System.currentTimeMillis();
        if (now - lastSaveTime < SAVE_INTERVAL_MS) return;
        lastSaveTime = now;

        for (int i = 0; i < BATCH_SIZE; i++) {
            Long key = cache.pollDirty();
            if (key == null) break;
            enqueueRegion(MPCoord.fromKey(key));
        }
    }

    public int getPendingCount() {
        return pending.size();
    }

    private void enqueueRegion(MPCoord coord) {
        if (ClientWorldAccess.get().getWorldInfo() == null) return;

        int dim = ClientWorldAccess.get().getWorldInfo().getDimensionId();
        boolean isMultiplayer = ClientWorldAccess.get().getWorldInfo().isMultiplayer();

        for (MPLayer layer : LayerRegistry.getLayers()) {
            MPRegionPixelData region = cache.getRegion(layer.id, coord);
            if (region == null) continue;

            region.updateTexture();

            Path baseDir = MPPaths.getWorldMapStoragePath(layer.id, dim, !isMultiplayer);
            File file = baseDir.resolve("region_" + coord.x + "_" + coord.z + ".png").toFile();

            enqueueTask(new SaveTask(storage, layer.id, coord, region.getPixels().clone(), file));
        }
    }

    private synchronized void enqueueTask(SaveTask task) {
        if (shutdownRequested) return;

        String key = task.regionFile.getAbsolutePath();
        SaveTask existing = pending.get(key);

        if (existing != null) {
            existing.pixels = task.pixels;
            return;
        }

        pending.put(key, task);
        queue.offer(task);
    }

    private void processTasks() {
        while (true) {
            SaveTask task;

            try {
                if (running) {
                    task = queue.take();
                } else {
                    task = queue.poll();
                    if (task == null) break;
                }
            } catch (InterruptedException e) {
                if (!running) break;
                continue;
            }

            task.storage.saveRegionBlocking(task.coord, task.pixels, task.regionFile);
            cache.invalidateMissingFile(task.layerId, task.coord);
            pending.remove(task.regionFile.getAbsolutePath());
        }
    }

    private static final class SaveTask {
        final MPRegionStorage storage;
        final int layerId;
        final MPCoord coord;
        final File regionFile;
        int[] pixels;

        SaveTask(MPRegionStorage storage, int layerId, MPCoord coord, int[] pixels, File regionFile) {
            this.storage = storage;
            this.layerId = layerId;
            this.coord = coord;
            this.pixels = pixels;
            this.regionFile = regionFile;
        }
    }
}
