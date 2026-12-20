package ux.omni.mapa.core;

import ux.omni.mapa.core.util.LogUtil;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class MPPaths {
    private static Path mcPath;
    private static Path dataPath;
    private static Path worldDataPath;
    private static Path worldSavePath;
    private static String worldSaveName;


    public static String getWorldSaveName() {
        return worldSaveName;
    }

    public static Path getMinecraftPath() {
        return mcPath;
    }

    public static void setBasePaths(Path _mcPath) {
        mcPath = _mcPath;
        dataPath = ensurePathExists(mcPath.resolve("mapa"));
        LogUtil.info("Set mcPath to {}", mcPath);
        LogUtil.info("Set dataPath to {}", dataPath);
    }

    public static String sanitizeFileName(String name) {
        if (name == null) return "unknown";
        return name.replaceAll("[\\\\/:*?\"<>|]", "_");
    }

    public static void setWorldPaths(String saveName, boolean isMultiplayerWorld) {
        String safeName = sanitizeFileName(saveName);
        worldSaveName = safeName;
        if (isMultiplayerWorld) {
            worldDataPath = ensurePathExists(dataPath.resolve("servers").resolve(safeName));
            worldSavePath = worldDataPath;
        } else {
            worldDataPath = ensurePathExists(dataPath.resolve("worlds").resolve(safeName));
            worldSavePath = ensurePathExists(mcPath.resolve("saves").resolve(safeName));
        }
        LogUtil.info("Set worldDataPath to {}", worldDataPath);
        LogUtil.info("Set worldSavePath to {}", worldSavePath);
    }

    public static Path ensurePathExists(Path path) {

        if (Files.exists(path)) {
            return path;
        }

        try {
            Files.createDirectories(path);
            LogUtil.debug("Created directories for {}", path);
        } catch (IOException e) {
            LogUtil.error("Failed to create directories for {}", path);
        }
        return path;
    }

    public static Path getDataPath() {
        return dataPath;
    }

    public static Path getWorldDataPath() {
        return worldDataPath;
    }

    public static Path getWorldSavePath() {
        return worldSavePath;
    }

    public static Path getWorldMapStoragePath(int layerId, int dim, boolean useSaveFolder) {
        Path basePath;
        if (useSaveFolder) {
            basePath = worldSavePath.resolve("mapa");
        } else {
            basePath = worldDataPath;
        }
        return ensurePathExists(basePath.resolve(String.format("regions/DIM%d/layer_%d", dim, layerId)));
    }
}
