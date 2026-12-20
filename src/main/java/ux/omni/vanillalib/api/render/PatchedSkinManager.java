package ux.omni.vanillalib.api.render;

import ux.omni.vanillalib.api.resources.Identifier;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

public class PatchedSkinManager {
    private static final Map<UUID, CompletableFuture<PlayerSkin>> skinCache = new HashMap<>();

    public static CompletableFuture<PlayerSkin> getOrLoadSkin(UUID uuid) {
        return skinCache.computeIfAbsent(uuid, k -> SkinDownloader.downloadSkin(uuid));
    }

    public static PlayerSkin getSkinNow(UUID uuid) {
        CompletableFuture<PlayerSkin> future = skinCache.get(uuid);
        if (future != null && future.isDone()) {
            return future.getNow(null);
        }
        return null;
    }
}
