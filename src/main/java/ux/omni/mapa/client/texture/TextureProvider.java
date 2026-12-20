package ux.omni.mapa.client.texture;

import ux.omni.mapa.client.cache.NARegionPixelCache;
import ux.omni.mapa.core.data.MPCoord;
import ux.omni.mapa.core.data.MPRegionPixelData;
import ux.omni.mapa.core.util.LogUtil;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.Objects;

public final class TextureProvider {

    public static final int ICON_SLIME_ENABLED = 0;
    public static final int ICON_SLIME_DISABLED = 1;

    public static final int ICON_GRID_ENABLED = 2;
    public static final int ICON_GRID_DISABLED = 3;

    public static final int ICON_DAY = 4;
    public static final int ICON_NIGHT = 5;
    public static final int ICON_CAVE = 6;
    public static final int ICON_AUTO = 7;

    public static final int ICON_COG = 8;
    public static final int ICON_HELP = 9;
    public static final int ICON_WAYPOINTS = 10;

    public static final int ICON_BACK = 11;
    public static final int ICON_FORWARD = 12;

    public static final int ICON_CROSS = 13;
    public static final int ICON_CHECK = 14;
    public static final int ICON_PLUS = 15;
    public static final int ICON_MINUS = 16;

    public static final int ICON_EYE_OPEN = 17;
    public static final int ICON_EYE_CLOSED = 18;

    public static final int ICON_ENTITY_PLAYER = 19;
    public static final int ICON_ENTITY_ALL = 20;
    public static final int ICON_ENTITY_NONE = 21;


    private TextureProvider() {
    }


    private static int iconsTextureId = -1;
    private static int mapIconsAtlasId = -1;

    public static int getIconTexture() {
        if (iconsTextureId == -1) {
            try (InputStream is = TextureProvider.class.getClassLoader().getResourceAsStream("assets/mapa/textures/ui.png")) {
                if (is == null) {
                    LogUtil.error("ui.png resource stream was null!");
                    return -1;
                }
                BufferedImage img = ImageIO.read(is);
                iconsTextureId = TextureUtils.createTextureFromBufferedImage(img);
            } catch (Exception e) {
                LogUtil.error("Failed to load ui.png texture!, error={}", e);
                return -1;
            }
        }
        return iconsTextureId;
    }

    public static int getMapIconsAtlas() {
        if (mapIconsAtlasId == -1) {
            try (InputStream is = TextureProvider.class.getClassLoader().getResourceAsStream("assets/mapa/textures/Icons_Map.png")) {
                if (is == null) {
                    LogUtil.error("Icons_Map.png resource stream was null!");
                    return -1;
                }
                BufferedImage img = ImageIO.read(is);
                mapIconsAtlasId = TextureUtils.createTextureFromBufferedImage(img);
                LogUtil.info("Icons_Map.png loaded successfully");
            } catch (Exception e) {
                LogUtil.error("Failed to load Icons_Map.png!, error={}", e);
                return -1;
            }
        }
        return mapIconsAtlasId;
    }

    public static int getTexture(MPCoord coord, int layerId) {
        MPRegionPixelData pixelData = NARegionPixelCache.get().getRegion(layerId, coord);
        if (pixelData == null) return -1;
        return pixelData.getTextureId();
    }
}
