package ux.omni.mapa.client;

import ux.omni.mapa.client.cache.NARegionPixelCache;
import ux.omni.mapa.client.platform.ClientWorldAccess;
import ux.omni.mapa.core.LayerRegistry;
import ux.omni.mapa.core.chunk.ChunkRenderer;
import ux.omni.mapa.core.chunk.ChunkWrapper;
import ux.omni.mapa.core.data.*;
import ux.omni.mapa.core.util.LogUtil;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Queue;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;

public class MapUpdater {

    private static final int RADIUS = 8;
    private static final int BATCH_SIZE = 5;
    private static MapUpdater instance;

    public static MapUpdater get() {
        if (instance == null) instance = new MapUpdater();
        return instance;
    }

    private final List<MPCoord> scanOrder = new ArrayList<>();
    private final Queue<MPCoord> priorityQueue = new ConcurrentLinkedQueue<>();
    private final Set<Long> prioritySet = ConcurrentHashMap.newKeySet();

    private int scanIndex = 0;
    private int lastPlayerChunkX = Integer.MIN_VALUE;
    private int lastPlayerChunkZ = Integer.MIN_VALUE;

    private MapUpdater() {
        for (int dx = -RADIUS; dx <= RADIUS; dx++) {
            for (int dz = -RADIUS; dz <= RADIUS; dz++) {
                if (dx * dx + dz * dz <= RADIUS * RADIUS) {
                    scanOrder.add(MPCoord.from(dx, dz));
                }
            }
        }
        // Spiral sort from center (player) outwards so nearest chunks update first
        scanOrder.sort(Comparator.comparingInt(c -> c.x * c.x + c.z * c.z));
    }

    public void queuePriorityChunk(int chunkX, int chunkZ) {
        long key = MPCoord.toKey(chunkX, chunkZ);
        if (prioritySet.add(key)) {
            priorityQueue.add(MPCoord.from(chunkX, chunkZ));
        }
    }

    public void tick() {
        MPEntity player = ClientWorldAccess.get().getPlayer();
        if (player == null) return;

        // Reset scan index to closest chunks when moving across chunk boundaries
        if (player.chunkX != lastPlayerChunkX || player.chunkZ != lastPlayerChunkZ) {
            lastPlayerChunkX = player.chunkX;
            lastPlayerChunkZ = player.chunkZ;
            scanIndex = 0;
        }

        int processed = 0;

        // 1. Process reactive priority chunks first (instant block placement/breaking)
        while (processed < BATCH_SIZE && !priorityQueue.isEmpty()) {
            MPCoord pc = priorityQueue.poll();
            if (pc == null) break;
            prioritySet.remove(pc.toKey());

            ChunkWrapper chunk = ClientWorldAccess.get().getChunk(pc);
            if (chunk != null) {
                updateChunk(pc, chunk);
                processed++;
            }
        }

        // 2. Process background scan order up to BATCH_SIZE
        if (scanOrder.isEmpty()) return;

        for (int i = processed; i < BATCH_SIZE; i++) {
            if (scanIndex >= scanOrder.size()) {
                scanIndex = 0;
                LogUtil.trace("[MapUpdater] Completed full scan cycle");
            }

            MPCoord offset = scanOrder.get(scanIndex++);
            MPCoord chunkCoord = MPCoord.from(player.chunkX + offset.x, player.chunkZ + offset.z);

            ChunkWrapper chunk = ClientWorldAccess.get().getChunk(chunkCoord);
            if (chunk != null) {
                updateChunk(chunkCoord, chunk);
            }
        }
    }

    public void updateChunk(MPCoord chunkCoord, ChunkWrapper wrapper) {
        MPCoord regionCoord = MPCoord.from(chunkCoord.x >> 5, chunkCoord.z >> 5);

        for (MPLayer layer : LayerRegistry.getLayers()) {
            if (layer.id == LayerRegistry.BACKGROUND_LAYER) continue;
            updateLayer(regionCoord, chunkCoord, wrapper, layer);
        }

        NARegionPixelCache.get().markDirty(regionCoord);
    }

    private void updateLayer(MPCoord regionCoord, MPCoord chunkCoord, ChunkWrapper wrapper, MPLayer layer) {
        MPRegionPixelData region = NARegionPixelCache.get().getOrCreateRegion(layer.id, regionCoord);

        MPChunk chunk = layer.builder.build(chunkCoord, wrapper);
        if (chunk.isEmpty) return;

        ChunkRenderer.render(region, chunkCoord, chunk, layer.usesBlockLight);
        region.markTextureDirty();
    }
}
