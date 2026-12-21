package ux.omni.mapa.client.ui.screens.generate;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.core.lang.I18n;
import net.minecraft.core.world.World;
import net.minecraft.core.world.chunk.Chunk;
import net.minecraft.core.world.generate.chunk.ChunkGenerator;
import ux.omni.mapa.client.MPClient;
import ux.omni.mapa.client.platform.ClientWorldAccess;
import ux.omni.mapa.client.platform.NAPainter;
import ux.omni.mapa.client.ui.elements.UIElementButton;
import ux.omni.mapa.client.ui.elements.UIScaleInfo;
import ux.omni.mapa.client.ui.elements.UIScreen;
import ux.omni.mapa.client.ui.screens.map.*;
import ux.omni.mapa.client.ui.themes.UITheme;
import ux.omni.mapa.core.LayerRegistry;
import ux.omni.mapa.core.MPPaths;
import ux.omni.mapa.core.chunk.ChunkRenderer;
import ux.omni.mapa.core.chunk.MPChunkBuilder;
import ux.omni.mapa.core.chunk.VirtualChunkWrapper;
import ux.omni.mapa.core.data.*;
import ux.omni.mapa.core.storage.MPRegionStorage;

import java.io.File;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

public class GenerateScreen extends UIScreen {

    private final AtomicInteger current = new AtomicInteger(0);
    private int max = 1;
    private static final int SEED_RADIUS = 8; // 17x17 = 289 regions

    private final MapViewport viewport = new MapViewport();
    private final MapStageRegions regionPainter = new MapStageRegions();

    private ExecutorService workerPool;
    private final ThreadLocal<ChunkGenerator> threadLocalGenerator = new ThreadLocal<>();
    private final AtomicBoolean isFinished = new AtomicBoolean(false);
    private final AtomicBoolean isCancelled = new AtomicBoolean(false);
    private volatile MPCoord lastActiveCoord = MPCoord.from(0, 0);

    public GenerateScreen(UIScreen parent) {
        super(parent);

        Minecraft mc = (Minecraft) FabricLoader.getInstance().getGameInstance();
        if (mc.currentWorld == null) return;

        World world = mc.currentWorld;
        int playerX = mc.thePlayer != null ? (int) mc.thePlayer.x : 0;
        int playerZ = mc.thePlayer != null ? (int) mc.thePlayer.z : 0;
        int startRX = (playerX >> 9);
        int startRZ = (playerZ >> 9);

        List<MPCoord> coords = new ArrayList<>();
        for (int dx = -SEED_RADIUS; dx <= SEED_RADIUS; dx++) {
            for (int dz = -SEED_RADIUS; dz <= SEED_RADIUS; dz++) {
                coords.add(MPCoord.from(startRX + dx, startRZ + dz));
            }
        }
        coords.sort(Comparator.comparingInt(c -> {
            int ddx = c.x - startRX;
            int ddz = c.z - startRZ;
            return ddx * ddx + ddz * ddz;
        }));

        max = coords.size();

        int workerThreads = Math.max(2, Runtime.getRuntime().availableProcessors() - 1);
        workerPool = Executors.newFixedThreadPool(workerThreads, new ThreadFactory() {
            private int count = 1;
            @Override
            public Thread newThread(Runnable r) {
                Thread t = new Thread(r, "GenerateScreen-Worker-" + count++);
                t.setPriority(Math.max(Thread.MIN_PRIORITY, Thread.NORM_PRIORITY - 1));
                t.setDaemon(true);
                return t;
            }
        });

        CompletableFuture.runAsync(() -> {
            List<CompletableFuture<Void>> runningTasks = new ArrayList<>();

            for (MPCoord coord : coords) {
                if (isCancelled.get()) break;

                if (!isBackgroundExists(coord)) {
                    CompletableFuture<Void> task = CompletableFuture.runAsync(() -> {
                        if (isCancelled.get()) return;
                        lastActiveCoord = coord;
                        ChunkGenerator gen = threadLocalGenerator.get();
                        if (gen == null) {
                            gen = world.getWorldType().createChunkGenerator(world);
                            threadLocalGenerator.set(gen);
                        }
                        generateSeedRegion(world, gen, coord);
                        current.incrementAndGet();
                    }, workerPool);

                    runningTasks.add(task);

                    if (runningTasks.size() >= 8) {
                        CompletableFuture.allOf(runningTasks.toArray(new CompletableFuture[0])).join();
                        runningTasks.clear();
                    }
                } else {
                    current.incrementAndGet();
                }
            }

            if (!runningTasks.isEmpty()) {
                CompletableFuture.allOf(runningTasks.toArray(new CompletableFuture[0])).join();
                runningTasks.clear();
            }

            if (!isCancelled.get()) {
                isFinished.set(true);
            }
        }, workerPool);
    }

    @Override
    public void init(int width, int height) {
        super.init(width, height);
        viewport.initViewport(0, 0, width, height);
        viewport.setZoom(MapConfig.MIN_ZOOM);

        UIElementButton cancelButton = new UIElementButton(200, width / 2 - 50, height - 30, 100, 20, I18n.getInstance().translateKey("mapa.ui.cancel"));
        cancelButton.setHandler(btn -> {
            cancelAndExit();
        });
        addButton(cancelButton);
    }

    private void cancelAndExit() {
        isCancelled.set(true);
        if (workerPool != null) {
            workerPool.shutdownNow();
        }
        MPClient.get().getPlatform().screen.openNacScreen(parent);
    }

    @Override
    public void onClose() {
        super.onClose();
        isCancelled.set(true);
        if (workerPool != null) {
            workerPool.shutdownNow();
        }
    }

    @Override
    public void tick() {
        super.tick();

        if (lastActiveCoord != null) {
            viewport.centerOn(lastActiveCoord.x * 512f + 256f, lastActiveCoord.z * 512f + 256f);
        }

        if (isFinished.get()) {
            if (workerPool != null) {
                workerPool.shutdown();
            }
            MPClient.get().getPlatform().screen.openNacScreen(new MapScreen(null));
        }
    }

    private boolean isBackgroundExists(MPCoord coord) {
        ClientWorldAccess access = ClientWorldAccess.get();
        if (access == null || access.getWorldInfo() == null) return true;

        int dim = access.getWorldInfo().getDimensionId();
        boolean isMultiplayer = access.getWorldInfo().isMultiplayer();
        Path dir = MPPaths.getWorldMapStoragePath(LayerRegistry.BACKGROUND_LAYER, dim, !isMultiplayer);
        return dir.resolve("region_" + coord.x + "_" + coord.z + ".png").toFile().exists();
    }

    private void generateSeedRegion(World world, ChunkGenerator generator, MPCoord regionCoord) {
        if (generator == null || isCancelled.get()) return;

        MPRegionPixelData data = new MPRegionPixelData();
        MPChunkBuilder builder = LayerRegistry.get(LayerRegistry.BACKGROUND_LAYER).builder;

        int startCX = regionCoord.x << 5;
        int startCZ = regionCoord.z << 5;

        for (int cx = 0; cx < 32; cx++) {
            for (int cz = 0; cz < 32; cz++) {
                if (isCancelled.get()) return;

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

        if (isCancelled.get()) return;

        Minecraft mc = (Minecraft) FabricLoader.getInstance().getGameInstance();
        int dim = world.dimension.id;
        boolean isMultiplayer = mc != null && mc.isMultiplayerWorld();
        Path dir = MPPaths.getWorldMapStoragePath(LayerRegistry.BACKGROUND_LAYER, dim, !isMultiplayer);
        File file = dir.resolve("region_" + regionCoord.x + "_" + regionCoord.z + ".png").toFile();
        MPRegionStorage.get().saveRegionBlocking(regionCoord, data, file);
    }

    @Override
    public void render(int mouseX, int mouseY, float delta, UIScaleInfo scaleInfo) {
        NAPainter p = MPClient.get().getPlatform().painter;
        p.drawRect(0, 0, width, height, UITheme.PANEL_BG);
        MPClient client = MPClient.get();
        if (client != null && client.isInWorld() && MPPaths.getWorldDataPath() != null) {
            viewport.begin(scaleInfo);
            regionPainter.draw(viewport.getContext(), viewport.computeVisibleRegions(), 0);
            viewport.end();
        }

        int curVal = Math.min(current.get(), max);
        float percent = max > 0 ? (float) curVal / (float) max : 0f;
        p.drawRect(width / 2 - 100, height - 70, width / 2 + 100, height - 50, 0xAA000000);
        p.drawRect(width / 2 - 100, height - 70, (width / 2 - 100) + (int)(200 * percent), height - 50, 0xFF00AAFF);

        I18n i18n = I18n.getInstance();
        p.drawCenteredString(i18n.translateKey("mapa.ui.generate.title"), width / 2, height - 85, 0xFFFFFFFF);
        p.drawCenteredString(curVal + " / " + max, width / 2, height - 64, 0xFFFFFFFF);
        super.render(mouseX, mouseY, delta, scaleInfo);
    }
}
