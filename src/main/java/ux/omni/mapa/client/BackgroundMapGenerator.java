package ux.omni.mapa.client;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.core.world.World;
import net.minecraft.core.world.chunk.Chunk;
import net.minecraft.core.world.generate.chunk.ChunkGenerator;
import ux.omni.mapa.core.LayerRegistry;
import ux.omni.mapa.core.MPPaths;
import ux.omni.mapa.core.chunk.ChunkRenderer;
import ux.omni.mapa.core.chunk.MPChunkBuilder;
import ux.omni.mapa.core.chunk.VirtualChunkWrapper;
import ux.omni.mapa.core.data.*;
import ux.omni.mapa.core.storage.MPRegionStorage;
import ux.omni.mapa.core.util.LogUtil;

import java.io.File;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public class BackgroundMapGenerator {

    private static final int RADIUS_BLOCKS = 3000;
    private static final int RADIUS_REGIONS = (RADIUS_BLOCKS / 512) + 1;

    private static BackgroundMapGenerator instance;
    private ExecutorService executor;
    private final ThreadLocal<ChunkGenerator> threadLocalGenerator = new ThreadLocal<>();

    private volatile boolean running = false;
    private final AtomicInteger generatedCount = new AtomicInteger(0);

    public static BackgroundMapGenerator get() {
        if (instance == null) instance = new BackgroundMapGenerator();
        return instance;
    }

    public synchronized void start() {
        if (running) return;
        running = true;

        int workerCount = Math.max(2, Runtime.getRuntime().availableProcessors() - 1);
        executor = Executors.newFixedThreadPool(workerCount, new ThreadFactory() {
            private int count = 1;
            @Override
            public Thread newThread(Runnable r) {
                Thread t = new Thread(r, "Map-Background-Worker-" + count++);
                t.setPriority(Math.max(Thread.MIN_PRIORITY, Thread.NORM_PRIORITY - 1));
                t.setDaemon(true);
                return t;
            }
        });

        CompletableFuture.runAsync(this::runGeneration, executor);
        LogUtil.info("[BackgroundGenerator] Started background map generation task with {} worker threads", workerCount);
    }

    public synchronized void stop() {
        if (!running) return;
        running = false;
        if (executor != null) {
            executor.shutdownNow();
            executor = null;
        }
        LogUtil.info("[BackgroundGenerator] Stopped background map generation task. Total generated: " + generatedCount.get());
        generatedCount.set(0);
    }

    private void runGeneration() {
        Minecraft mc = (Minecraft) FabricLoader.getInstance().getGameInstance();
        while (running) {
            if (mc.currentWorld == null || mc.thePlayer == null) {
                try { Thread.sleep(3000); } catch (InterruptedException e) { break; }
                continue;
            }

            try {
                World world = mc.currentWorld;
                int playerX = (int) mc.thePlayer.x;
                int playerZ = (int) mc.thePlayer.z;
                int startRX = (playerX >> 9);
                int startRZ = (playerZ >> 9);

                List<MPCoord> spiralCoords = new ArrayList<>();
                for (int dx = -RADIUS_REGIONS; dx <= RADIUS_REGIONS; dx++) {
                    for (int dz = -RADIUS_REGIONS; dz <= RADIUS_REGIONS; dz++) {
                        spiralCoords.add(MPCoord.from(startRX + dx, startRZ + dz));
                    }
                }
                // Sort spiral from center (player's region) outwards
                spiralCoords.sort(Comparator.comparingInt(c -> {
                    int ddx = c.x - startRX;
                    int ddz = c.z - startRZ;
                    return ddx * ddx + ddz * ddz;
                }));

                List<CompletableFuture<Void>> regionTasks = new ArrayList<>();

                for (MPCoord regionCoord : spiralCoords) {
                    if (!running) break;
                    if (mc.currentWorld == null) break;

                    if (isAnyLayerFileExists(regionCoord)) continue;

                    if (executor == null || executor.isShutdown()) break;

                    CompletableFuture<Void> task = CompletableFuture.runAsync(() -> {
                        if (!running) return;
                        ChunkGenerator generator = threadLocalGenerator.get();
                        if (generator == null) {
                            generator = world.getWorldType().createChunkGenerator(world);
                            threadLocalGenerator.set(generator);
                        }
                        MPChunkBuilder builder = LayerRegistry.get(LayerRegistry.BACKGROUND_LAYER).builder;
                        generateRegion(world, generator, builder, regionCoord);

                        int count = generatedCount.incrementAndGet();
                        if (count % 10 == 1) {
                            LogUtil.info("[BackgroundGenerator] Generated background region {} {} (Total: {})", regionCoord.x, regionCoord.z, count);
                        }
                    }, executor);

                    regionTasks.add(task);

                    if (regionTasks.size() >= 8) {
                        CompletableFuture.allOf(regionTasks.toArray(new CompletableFuture[0])).join();
                        regionTasks.clear();
                    }
                }

                if (!regionTasks.isEmpty()) {
                    CompletableFuture.allOf(regionTasks.toArray(new CompletableFuture[0])).join();
                    regionTasks.clear();
                }
            } catch (Exception e) {
                if (running) {
                    LogUtil.error("Error in background generation: {}", e.getMessage());
                }
            }

            try { Thread.sleep(5000); } catch (InterruptedException e) { break; }
        }
    }

    private boolean isAnyLayerFileExists(MPCoord coord) {
        Minecraft mc = (Minecraft) FabricLoader.getInstance().getGameInstance();
        if (mc.currentWorld == null) return true;
        int dim = mc.currentWorld.dimension.id;
        boolean isMultiplayer = mc.isMultiplayerWorld();

        for (MPLayer layer : LayerRegistry.getLayers()) {
            Path dir = MPPaths.getWorldMapStoragePath(layer.id, dim, !isMultiplayer);
            File file = dir.resolve("region_" + coord.x + "_" + coord.z + ".png").toFile();
            if (file.exists()) return true;
        }

        return false;
    }

    private void generateRegion(World world, ChunkGenerator generator, MPChunkBuilder builder, MPCoord regionCoord) {
        MPRegionPixelData data = new MPRegionPixelData();
        int startCX = regionCoord.x << 5;
        int startCZ = regionCoord.z << 5;

        for (int cx = 0; cx < 32; cx++) {
            for (int cz = 0; cz < 32; cz++) {
                if (!running) return;

                int chunkX = startCX + cx;
                int chunkZ = startCZ + cz;

                try {
                    Chunk chunk = generator.generate(chunkX, chunkZ);
                    VirtualChunkWrapper wrapper = new VirtualChunkWrapper(chunk);
                    MPChunk MPChunk = builder.build(MPCoord.from(chunkX, chunkZ), wrapper);
                    ChunkRenderer.render(data, MPCoord.from(chunkX, chunkZ), MPChunk, false);
                } catch (Exception ignored) {}
            }
        }

        Minecraft mc = (Minecraft) FabricLoader.getInstance().getGameInstance();
        int dim = world.dimension.id;
        boolean isMultiplayer = mc != null && mc.isMultiplayerWorld();
        Path dir = MPPaths.getWorldMapStoragePath(LayerRegistry.BACKGROUND_LAYER, dim, !isMultiplayer);
        File file = dir.resolve("region_" + regionCoord.x + "_" + regionCoord.z + ".png").toFile();

        MPRegionStorage.get().saveRegionBlocking(regionCoord, data, file);
    }
}
