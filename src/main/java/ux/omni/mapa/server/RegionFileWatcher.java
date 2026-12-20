package ux.omni.mapa.server;

import ux.omni.mapa.core.LayerRegistry;
import ux.omni.mapa.core.MPPaths;
import ux.omni.mapa.core.MPRegionGenerator;
import ux.omni.mapa.core.chunk.ChunkWrapper;
import ux.omni.mapa.core.data.MPCoord;
import ux.omni.mapa.core.data.MPLayer;
import ux.omni.mapa.core.data.MPRegionFile;
import ux.omni.mapa.core.util.LogUtil;

import java.io.File;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.TimeUnit;

public class RegionFileWatcher implements Runnable {

    private final ServerPlatform platform;
    private volatile boolean running;
    private Thread thread;
    private WatchService watcher;
    private Path regionDir;
    private int dim = 0;

    private final Queue<MPRegionFile> changedQueue = new ArrayDeque<>();
    private final Map<Path, Long> debounce = new HashMap<>();

    public RegionFileWatcher(ServerPlatform platform) {
        this.platform = platform;
    }

    public synchronized void start(int dim) {
        this.dim = dim;
        startWatcherThread();
    }

    public synchronized void setDimension(int newDim) {
        if (this.dim == newDim) return;
        this.dim = newDim;
        stopWatcher();
        startWatcherThread();
    }

    public synchronized void stopWatcher() {
        running = false;
        if (watcher != null) {
            try { watcher.close(); } catch (Exception ignored) {}
        }
        if (thread != null) {
            thread.interrupt();
            try {
                thread.join(1000);
            } catch (InterruptedException ignored) {}
            thread = null;
        }
    }

    private synchronized void startWatcherThread() {
        running = true;
        thread = new Thread(this, "RegionFileWatcher-" + dim);
        thread.setDaemon(true);
        thread.start();
    }

    @Override
    public void run() {
        try {
            watcher = FileSystems.getDefault().newWatchService();
            regionDir = platform.getRegionDirectory(dim);
            regionDir.register(watcher,
                    StandardWatchEventKinds.ENTRY_CREATE,
                    StandardWatchEventKinds.ENTRY_MODIFY,
                    StandardWatchEventKinds.ENTRY_DELETE
            );

            rescanAllRegions();
            processChangedRegions();

            while (running) {
                WatchKey key = watcher.poll(ServerConfig.regionUpdateTimerMs, TimeUnit.MILLISECONDS);
                if (key != null) {
                    handleWatchEvents(key);
                    key.reset();
                }
                if (!changedQueue.isEmpty()) {
                    processChangedRegions();
                }
            }

        } catch (Exception e) {
            LogUtil.error("RegionFileWatcher crashed for dim {}", dim, e);
            e.printStackTrace();
        }
    }

    private void handleWatchEvents(WatchKey key) {
        for (WatchEvent<?> event : key.pollEvents()) {
            if (event.kind() == StandardWatchEventKinds.OVERFLOW) {
                rescanAllRegions();
                continue;
            }

            Path relative = (Path) event.context();
            Path fullPath = regionDir.resolve(relative);
            String name = fullPath.getFileName().toString();
            if (!name.endsWith(".mca") && !name.endsWith(".mcr")) return;

            long now = System.currentTimeMillis();
            Long prev = debounce.get(fullPath);
            if (prev != null && now - prev < 200) return;
            debounce.put(fullPath, now);

            if (event.kind() == StandardWatchEventKinds.ENTRY_DELETE) {
                deleteOutputFilesForRegion(fullPath);
                return;
            }

            MPRegionFile region = platform.getRegionFile(fullPath.toFile());
            if (region != null) changedQueue.add(region);
        }
    }


    private ChunkWrapper getChunk(MPCoord chunkCoord, File dimDir) {
        return platform.getChunk(dim, chunkCoord);
    }

    private void processChangedRegions() {
        List<MPRegionFile> batch = new ArrayList<>();
        while (!changedQueue.isEmpty()) batch.add(changedQueue.poll());

        MPRegionGenerator generator = new MPRegionGenerator(
                batch,
                this::getChunk,
                this::buildOutputFile
        );

        generator.generateAll();
        LogUtil.debug("Updated {} regions (dim {})", batch.size(), dim);
    }

    private void rescanAllRegions() {
        changedQueue.addAll(platform.getRegionFiles(dim));
    }

    private void deleteOutputFilesForRegion(Path regionPath) {
        String fileName = regionPath.getFileName().toString();
        String core = fileName.substring(2, fileName.length() - 4);
        String[] parts = core.split("\\.");
        if (parts.length != 2) return;

        int rx = Integer.parseInt(parts[0]);
        int rz = Integer.parseInt(parts[1]);
        MPCoord coord = new MPCoord(rx, rz);

        for (MPLayer layer : LayerRegistry.getLayers()) {
            File out = buildOutputFile(layer.id, coord);
            if (out.exists()) out.delete();
        }
    }

    private File buildOutputFile(int layerId, MPCoord regionCoord) {
        File baseDir = MPPaths.getWorldMapStoragePath(layerId, dim, true).toFile();
        if (!baseDir.exists()) baseDir.mkdirs();
        return new File(baseDir, "region_" + regionCoord.x + "_" + regionCoord.z + ".png");
    }
}
