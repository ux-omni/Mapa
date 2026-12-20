package ux.omni.mapa.core.data;

import ux.omni.mapa.client.texture.TextureUtils;

import static ux.omni.mapa.core.MPConstants.BLOCKS_PER_CANVAS_REGION;

public class MPRegionPixelData {

    private final int[] pixels = new int[BLOCKS_PER_CANVAS_REGION * BLOCKS_PER_CANVAS_REGION];
    private int textureId = -1;
    private volatile boolean textureDirty = false;

    public MPRegionPixelData() {
    }

    public int[] getPixels() {
        return pixels;
    }

    public void markTextureDirty() {
        this.textureDirty = true;
    }

    public int getTextureId() {
        if (textureId == -1) {
            textureId = TextureUtils.createBlankTexture(BLOCKS_PER_CANVAS_REGION, BLOCKS_PER_CANVAS_REGION);
            TextureUtils.updateTexture(textureId, BLOCKS_PER_CANVAS_REGION, BLOCKS_PER_CANVAS_REGION, pixels);
            textureDirty = false;
        } else if (textureDirty) {
            TextureUtils.updateTexture(textureId, BLOCKS_PER_CANVAS_REGION, BLOCKS_PER_CANVAS_REGION, pixels);
            textureDirty = false;
        }
        return textureId;
    }

    public void updateTexture() {
        if (textureId == -1) {
            textureId = TextureUtils.createBlankTexture(BLOCKS_PER_CANVAS_REGION, BLOCKS_PER_CANVAS_REGION);
        }

        TextureUtils.updateTexture(textureId, BLOCKS_PER_CANVAS_REGION, BLOCKS_PER_CANVAS_REGION, pixels);
        textureDirty = false;
    }

    public void deleteTexture() {
        if (textureId != -1) {
            TextureUtils.deleteTexture(textureId);
            textureId = -1;
            textureDirty = false;
        }
    }
}

