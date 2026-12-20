package ux.omni.mapa.client;

import ux.omni.mapa.client.platform.ClientWorldAccess;
import ux.omni.mapa.core.chunk.ChunkWrapper;
import ux.omni.mapa.core.data.*;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.Mob;
import net.minecraft.core.entity.animal.MobAnimal;
import net.minecraft.core.entity.animal.MobFireflyCluster;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.enums.LightLayer;
import net.minecraft.core.lang.text.TranslatableText;
import net.minecraft.core.world.biome.Biome;
import net.minecraft.core.world.chunk.Chunk;
import net.minecraft.core.world.chunk.ChunkLoaderRegion;
import net.minecraft.core.world.save.mcregion.RegionFile;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class BTAClientWorldAccess extends ClientWorldAccess {
    private static final Minecraft mc = (Minecraft) FabricLoader.getInstance().getGameInstance();

    @Override
    public MPWorldInfo getWorldInfo() {
        if (mc.currentWorld == null) return null;
        int worldHeight = 256;
        String name = mc.currentWorld.getLevelData().getWorldName();
        long time = mc.currentWorld.getWorldTime();
        long seed = mc.currentWorld.getRandomSeed();
        int dimensionId = mc.currentWorld.dimension.id;
        boolean hasCeiling = mc.currentWorld.getWorldType().hasCeiling();
        boolean multiplayer = mc.isMultiplayerWorld();

        return new MPWorldInfo(worldHeight, name, time, seed, dimensionId, hasCeiling, multiplayer);
    }

    @Override
    public String getOfflineSaveName() {
        if (mc.isMultiplayerWorld()) return null;
        File dataFile = mc.currentWorld.getLevelStorage().getDataFile("fake");
        if (dataFile == null) return "world";
        return dataFile.getParentFile().getParentFile().getName();
    }

    @Override
    public File getDimDirectory(File worldDir) {
        int dim = getWorldInfo().getDimensionId();
        return new File(worldDir, String.format("dimensions/%d", dim));
    }

    private final java.util.Map<Biome, MPBiome> biomeCache = new java.util.concurrent.ConcurrentHashMap<>();

    @Override
    public MPBiome getBiome(MPCoord blockCoord) {
        if (mc.currentWorld == null || mc.currentWorld.getBiomeProvider() == null) return null;
        Biome biome = mc.currentWorld.getBiomeProvider().getBiome(blockCoord.x, 50, blockCoord.z);
        if (biome == null) return null;
        return biomeCache.computeIfAbsent(biome, b ->
                new MPBiome(b.color, b.color, TranslatableText.text().trans(b.translationKey).toString())
        );
    }

    @Override
    public List<MPEntity> getEntities() {
        List<MPEntity> entities = new ArrayList<>();
        if (mc.currentWorld == null) return entities;

        for (Entity e : mc.currentWorld.entities) {
            if (e == null || e.removed || !e.isAlive()) continue;
            if (!(e instanceof Mob)) continue;
            if (e instanceof Player) continue;

            Mob mob = (Mob) e;
            MPEntity.NAEntityType type = (mob instanceof MobAnimal) ? MPEntity.NAEntityType.Animal : MPEntity.NAEntityType.Mob;

            MPEntity MPEntity = new MPEntity(mob.x, mob.y, mob.z, mob.yRot, type).setTexturePath(mob.getEntityTexture());

            if (mob instanceof MobFireflyCluster) {
                MobFireflyCluster firefly = (MobFireflyCluster) mob;
                MobFireflyCluster.FireflyColor colour = firefly.getColor();
                if (colour == MobFireflyCluster.FireflyColor.BLUE) MPEntity.color = 0;
                else if (colour == MobFireflyCluster.FireflyColor.ORANGE) MPEntity.color = 1;
                else if (colour == MobFireflyCluster.FireflyColor.RED) MPEntity.color = 2;
                else if (colour == MobFireflyCluster.FireflyColor.GREEN) MPEntity.color = 3;
            }

            entities.add(MPEntity);
        }

        return entities;
    }

    @Override
    public List<MPEntity> getPlayers() {
        List<MPEntity> players = new ArrayList<>();
        if (mc.currentWorld == null) return players;

        for (Player p : mc.currentWorld.players) {
            if (p == null || p.removed || !p.isAlive()) continue;

            MPEntity player = new MPEntity(p.x, p.y, p.z, p.yRot, MPEntity.NAEntityType.Player);
            String displayName = p.getDisplayName();
            player.setName(displayName != null && !displayName.isEmpty() ? displayName : p.username);

            player.setTexturePath(p.getEntityTexture());
            player.skinURL = p.skinURL;

            if (p.isSneaking()) player.isCrouching = true;
            players.add(player);
        }

        return players;
    }

    @Override
    public MPEntity getPlayer() {
        Player p = mc.thePlayer;
        if (p == null || p.removed) return null;
        MPEntity player = new MPEntity(p.x, p.y, p.z, p.yRot, MPEntity.NAEntityType.Player);
        String displayName = p.getDisplayName();
        player.setName(displayName != null && !displayName.isEmpty() ? displayName : p.username);
        player.setTexturePath(p.getEntityTexture());
        player.skinURL = p.skinURL;
        return player;
    }


    @Override
    public ChunkWrapper getChunk(MPCoord chunkCoord) {
        if (mc.currentWorld == null) return null;
        Chunk chunk = mc.currentWorld.getChunkFromChunkCoords(chunkCoord.x, chunkCoord.z);
        if (chunk == null) return null;

        return new ChunkWrapper(chunk, 256) {
            @Override
            public int getHeightValue(int x, int z) { return ((Chunk) chunk).getHeightValue(x, z); }
            @Override
            public int getBlockId(int x, int y, int z) { return ((Chunk) chunk).getBlockID(x, y, z); }
            @Override
            public int getBlockMeta(int x, int y, int z) { return ((Chunk) chunk).getBlockMetadata(x, y, z); }
            @Override
            public int getBlockLight(int x, int y, int z) { return ((Chunk) chunk).getBrightness(LightLayer.Block, x, y, z); }
            @Override
            public int getSkyLight(int x, int y, int z) { return ((Chunk) chunk).getBrightness(LightLayer.Sky, x, y, z); }
        };
    }

    @Override
    public ChunkWrapper getChunkFromDisk(MPCoord chunkCoord, File dimDir) {
        try {
            ChunkLoaderRegion loader = new ChunkLoaderRegion(dimDir);
            Chunk mcChunk = loader.loadChunk(mc.currentWorld, chunkCoord.x, chunkCoord.z);
            if (mcChunk == null) return null;

            return new ChunkWrapper(mcChunk, 256) {
                @Override
                public int getHeightValue(int x, int z) { return mcChunk.getHeightValue(x, z); }
                @Override
                public int getBlockId(int x, int y, int z) { return mcChunk.getBlockID(x, y, z); }
                @Override
                public int getBlockMeta(int x, int y, int z) { return mcChunk.getBlockMetadata(x, y, z); }
                @Override
                public int getBlockLight(int x, int y, int z) { return mcChunk.getBrightness(LightLayer.Block, x, y, z); }
                @Override
                public int getSkyLight(int x, int y, int z) { return mcChunk.getBrightness(LightLayer.Sky, x, y, z); }
            };
        } catch (Exception e) { return null; }
    }

    @Override
    public List<MPRegionFile> getRegionFiles(File dimDir) {
        List<MPRegionFile> result = new ArrayList<>();
        File regionDir = new File(dimDir, "region");
        File[] regionFiles = regionDir.listFiles((dir, name) -> name.endsWith(".mcr") || name.endsWith(".mca"));
        if (regionFiles == null) return result;

        for (File regionFile : regionFiles) {
            try {
                String name = regionFile.getName();
                String[] parts = name.substring(2, name.length() - 4).split("\\.");
                if (parts.length != 2) continue;

                int rx = Integer.parseInt(parts[0]);
                int rz = Integer.parseInt(parts[1]);
                MPRegionFile naRegion = new MPRegionFile(regionFile, new MPCoord(rx, rz));

                RegionFile rf = new RegionFile(regionFile);
                for (int x = 0; x < MPRegionFile.CHUNKS_PER_REGION; x++) {
                    for (int z = 0; z < MPRegionFile.CHUNKS_PER_REGION; z++) {
                        if (rf.chunkExists(x, z)) naRegion.chunkExists[x][z] = true;
                    }
                }
                rf.close();
                result.add(naRegion);
            } catch (Exception ignored) {}
        }
        return result;
    }
}
