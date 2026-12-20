package ux.omni.mapa.client.ui.screens.map;

import net.minecraft.client.Minecraft;
import net.minecraft.client.render.renderer.GLRenderer;
import net.minecraft.client.render.texture.Texture;
import net.minecraft.client.render.texture.TextureBuffered;
import net.minecraft.client.render.texture.TextureDownloaded;
import ux.omni.mapa.client.MPClient;
import ux.omni.mapa.client.platform.ClientWorldAccess;
import ux.omni.mapa.client.platform.NAPainter;
import ux.omni.mapa.core.MPConstants;
import ux.omni.mapa.core.data.MPEntity;
import ux.omni.mapa.client.ui.screens.settings.Settings;
import org.lwjgl.opengl.GL11;

import java.awt.image.BufferedImage;
import java.util.Set;

public class MapStageEntities implements MapStage {

    private static final double ENTITY_RENDER_RADIUS = 128.0;
    private static final int ENTITY_MAX_DEPTH = 32;

    private Settings.EntityDisplayMode displayMode = Settings.EntityDisplayMode.Player;

    public boolean showLabels = true;

    public void setDisplayMode(Settings.EntityDisplayMode mode) {
        displayMode = mode;
    }

    @Override
    public void draw(MapContext ctx, Set<Long> visibleRegions, int activeLayer) {
        drawEntities(ctx);
    }

    private void drawEntities(MapContext ctx) {
        if (displayMode == Settings.EntityDisplayMode.Nothing) return;

        MPEntity localPlayer = ClientWorldAccess.get().getPlayer();
        if (localPlayer == null) return;
        double px = localPlayer.x;
        double py = localPlayer.y;
        double pz = localPlayer.z;

        if (displayMode == Settings.EntityDisplayMode.All) {
            for (MPEntity e : ClientWorldAccess.get().getEntities()) {
                double dx = e.x - px;
                double dy = e.y - py;
                double dz = e.z - pz;
                double distSq = dx * dx + dy * dy + dz * dz;

                if (distSq > ENTITY_RENDER_RADIUS * ENTITY_RENDER_RADIUS) continue;

                int argb = getEntityHeightARGB(e, py);
                renderEntityIcon(ctx, e, argb);
            }
        }

        for (MPEntity p : ClientWorldAccess.get().getPlayers()) {
            if (p.name.equals(localPlayer.name)) continue;

            renderEntityHead(ctx, p, 0xFFFFFFFF);
            if (showLabels && Settings.showPlayerNames && p.name != null && !p.name.isEmpty()) {
                drawPlayerLabel(ctx, p);
            }
        }

        renderMapMarker(ctx, localPlayer);
    }

    private void drawPlayerLabel(MapContext ctx, MPEntity p) {
        double x = p.x * MPConstants.PIXELS_PER_CANVAS_UNIT;
        double z = p.z * MPConstants.PIXELS_PER_CANVAS_UNIT;
        double s = 1.0 / ctx.zoom;

        drawUpright(ctx, x, z, s, 0, () -> {
            NAPainter painter = MPClient.get().getPlatform().painter;
            int w = painter.getStringWidth(p.name);
            painter.drawString(p.name, -(w / 2), 6, 0xFFFFFFFF, true);
        });
    }

    private static int getEntityHeightARGB(MPEntity e, double py) {
        double entityHeightDiff = e.y - py;
        double brightness = (entityHeightDiff >= 0) ? 1.0 : Math.max(0.3, 1.0 - (-entityHeightDiff / ENTITY_MAX_DEPTH));
        int shade = (int) (brightness * 255);
        return (0xFF << 24) | (shade << 16) | (shade << 8) | shade;
    }

    private void renderEntityIcon(MapContext ctx, MPEntity e, int argb) {
        NAPainter p = MPClient.get().getPlatform().painter;
        double x = e.x * MPConstants.PIXELS_PER_CANVAS_UNIT;
        double z = e.z * MPConstants.PIXELS_PER_CANVAS_UNIT;

        double s = 20.0 / ctx.zoom;

        int mobsTexId = p.getMinecraftTextureId("/assets/mapa/textures/mobs.png");
        int iconIdx = getMobIconIndex(e);

        if (mobsTexId != -1 && iconIdx != -1) {
            final int atlasSize = 512;
            final int iconSizeInAtlas = 64;
            int iconsPerRow = atlasSize / iconSizeInAtlas;

            final int u = (iconIdx % iconsPerRow) * iconSizeInAtlas;
            final int v = (iconIdx / iconsPerRow) * iconSizeInAtlas;

            drawUpright(ctx, x, z, s, 0, () -> {
                p.drawTextureRegionAtlas(mobsTexId, -0.5f, -0.5f, u, v, iconSizeInAtlas, iconSizeInAtlas, atlasSize, atlasSize);
            });
        } else {
            final int color = argb;

            drawUpright(ctx, x, z, 3 / ctx.zoom, 0, () -> {
                p.drawRect(-1f, -1f, 1f, 1f, 0xFF000000);
                p.drawRect(-0.7f, -0.7f, 0.7f, 0.7f, color);
            });
        }
    }

    private int getMobIconIndex(MPEntity e) {
        if (e.color != -1) {



            return 10 + e.color;
        }

        String texPath = e.texturePath;
        if (texPath == null) return -1;
        String path = texPath.toLowerCase();

        if (path.contains("butterfly/blue")) return 0;
        if (path.contains("butterfly/orange")) return 1;
        if (path.contains("butterfly/pink")) return 2;
        if (path.contains("butterfly/silver")) return 3;
        if (path.contains("chicken")) return 4;
        if (path.contains("cow")) return 5;
        if (path.contains("creeper")) return 6;
        if (path.contains("deer")) return 7;
		if (path.contains("ghast")) return 8;
		if (path.contains("ghast_fire") || path.contains("ghast/fire")) return 9;

        if (path.contains("pigman")) return 14;
		if (path.contains("pig")) return 15;
		if (path.contains("pigzombie") || path.contains("pig_zombie")) return 16;
		if (path.contains("scorpion")) return 17;
        if (path.contains("sheep")) return 18;
        if (path.contains("skeleton")) return 19;
        if (path.contains("slime")) return 20;
        if (path.contains("snowman")) return 21;
        if (path.contains("spider")) return 22;
		if (path.contains("squid")) return 23;
		if (path.contains("wolf")) return 24;
        if (path.contains("wolf_angry") || path.contains("wolf/angry")) return 25;
        if (path.contains("wolf_tame") || path.contains("wolf/tame")) return 26;
        if (path.contains("zombie")) return 27;

        return -1;
    }

    private void renderEntityHead(MapContext ctx, MPEntity e, int argb) {
        Minecraft mc = Minecraft.getMinecraft();
        Texture skin = null;

        if (e.skinURL != null && !e.skinURL.isEmpty()) {
            skin = mc.textureManager.downloadedTextures.get(e.skinURL);
            if (skin == null) {
                skin = new TextureDownloaded(e.skinURL, null);
                mc.textureManager.downloadedTextures.put(e.skinURL, (TextureDownloaded) skin);
            }
        }

        if (skin == null) {
            String texPath = e.texturePath;
            if (texPath == null || texPath.isEmpty()) texPath = "/assets/minecraft/textures/entity/char.png";
            skin = mc.textureManager.loadTexture(texPath);
        }

        if (skin == null) {
            skin = mc.textureManager.loadTexture("/assets/minecraft/textures/entity/char.png");
        }

        if (skin == null) return;

        GL11.glBindTexture(GL11.GL_TEXTURE_2D, skin.id());

        double x = e.x * MPConstants.PIXELS_PER_CANVAS_UNIT;
        double z = e.z * MPConstants.PIXELS_PER_CANVAS_UNIT;

        double s = (5.0 * Settings.playerScale) / ctx.zoom;

        float tw = 64f;
        float th = 64f;

        if (skin instanceof TextureBuffered) {
            BufferedImage bufferedImage = ((TextureBuffered) skin).getBufferedImage();
            if (bufferedImage != null) {
                tw = bufferedImage.getWidth();
                th = bufferedImage.getHeight();
            }
        } else if (skin instanceof TextureDownloaded) {
            BufferedImage bufferedImage = ((TextureDownloaded) skin).image;
            if (bufferedImage != null) {
                tw = bufferedImage.getWidth();
                th = bufferedImage.getHeight();
            }
        }

        float u1 = 8f / tw;
        float v1 = 8f / th;
        float u2 = 16f / tw;
        float v2 = 16f / th;

        drawUpright(ctx, x, z, s, 0, () ->
                MPClient.get().getPlatform().painter.drawTexturedQuad(argb, u1, v1, u2, v2)
        );

        double s2 = s * 1.1;
        float hu1 = 40f / tw;
        float hv1 = 8f / th;
        float hu2 = 48f / tw;
        float hv2 = 16f / th;

        drawUpright(ctx, x, z, s2, 0, () ->
                MPClient.get().getPlatform().painter.drawTexturedQuad(argb, hu1, hv1, hu2, hv2)
        );
    }

    private void renderMapMarker(MapContext ctx, MPEntity e) {
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, MPClient.get().getPlatform().painter.getMinecraftTextureId("/misc/mapicons.png"));

        double x = e.x * MPConstants.PIXELS_PER_CANVAS_UNIT;
        double z = e.z * MPConstants.PIXELS_PER_CANVAS_UNIT;
        double s = (6.0 * Settings.playerScale) / ctx.zoom;

        float u1 = 0.0f;
        float v1 = 0.25f;
        float u2 = 0.25f;
        float v2 = 0.0f;

        float playerRotation = (float)Math.toRadians(e.yaw + 180.0);

        drawPlayerMarker(ctx, x, z, s, playerRotation, () ->
                MPClient.get().getPlatform().painter.drawTexturedQuad(u1, v1, u2, v2)
        );
    }


    private void drawPlayerMarker(MapContext ctx, double worldX, double worldZ, double scale, float yawRad, Runnable draw) {
        GLRenderer.pushFrame();
        GLRenderer.modelM4f().translate((float)worldX, (float)worldZ, 0);
        GLRenderer.modelM4f().rotate(yawRad, 0, 0, 1);
        GLRenderer.modelM4f().scale((float)scale, (float)scale, 1);
        draw.run();
        GLRenderer.popFrame();
    }


    private void drawUpright(MapContext ctx, double worldX, double worldZ, double scale, float yawDeg, Runnable draw) {
        GLRenderer.pushFrame();
        GLRenderer.modelM4f().translate((float)worldX, (float)worldZ, 0);
        GLRenderer.modelM4f().rotate(-ctx.rotation, 0, 0, 1);
        if (yawDeg != 0) GLRenderer.modelM4f().rotate((float)Math.toRadians(yawDeg), 0, 0, 1);
        GLRenderer.modelM4f().scale((float)scale, (float)scale, 1);
        draw.run();
        GLRenderer.popFrame();
    }
}
