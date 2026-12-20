package ux.omni.vanillalib.api.render;

import ux.omni.vanillalib.api.resources.Identifier;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

public class PlayerSkinRenderCache {
    private static final PlayerSkin DEFAULT_SKIN = new PlayerSkin(
        Identifier.of("minecraft", "mob/char.png"), // Исправлен путь для BTA
        PlayerSkin.ModelType.WIDE
    );

    private final Map<UUID, CompletableFuture<PlayerSkin>> cache = new HashMap<>();

    public PlayerSkin get(UUID uuid) {
        if (uuid == null) return DEFAULT_SKIN;

        CompletableFuture<PlayerSkin> future = cache.computeIfAbsent(uuid, k -> SkinDownloader.downloadSkin(uuid));

        if (future.isDone()) {
            try {
                PlayerSkin skin = future.getNow(DEFAULT_SKIN);
                return skin != null ? skin : DEFAULT_SKIN;
            } catch (Exception e) {
                return DEFAULT_SKIN;
            }
        }
        return DEFAULT_SKIN;
    }

    public boolean isLoaded(UUID uuid) {
        CompletableFuture<PlayerSkin> future = cache.get(uuid);
        return future != null && future.isDone() && !future.isCompletedExceptionally();
    }
}
