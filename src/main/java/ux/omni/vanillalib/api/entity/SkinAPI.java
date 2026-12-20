package ux.omni.vanillalib.api.entity;

import net.minecraft.core.entity.player.Player;
import ux.omni.vanillalib.api.render.PlayerSkin;
import ux.omni.vanillalib.api.render.PlayerSkinRenderCache;

import java.util.UUID;

public class SkinAPI {
    private static final PlayerSkinRenderCache CACHE = new PlayerSkinRenderCache();

    public static PlayerSkin getSkin(Player player) {
        return CACHE.get(player.uuid);
    }

    public static PlayerSkin getSkin(UUID uuid) {
        return CACHE.get(uuid);
    }

    /**
     * Checks if a custom skin is already loaded and ready to be used.
     */
    public static boolean hasCustomSkin(Player player) {
        if (player.uuid == null) return false;
        return CACHE.isLoaded(player.uuid);
    }
}
