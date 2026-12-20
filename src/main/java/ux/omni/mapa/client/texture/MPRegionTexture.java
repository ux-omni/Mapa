package ux.omni.mapa.client.texture;

import ux.omni.mapa.core.data.MPRegionPixelData;

import static ux.omni.mapa.core.MPConstants.BLOCKS_PER_CANVAS_REGION;

public class MPRegionTexture {

    private int textureId = -1;
    private final MPRegionPixelData data;

    public MPRegionTexture(MPRegionPixelData data) {
        this.data = data;
    }

    public int getTextureId() {
        return textureId;
    }

    public void update() {
        if (textureId == -1) {
            textureId = TextureUtils.createBlankTexture(BLOCKS_PER_CANVAS_REGION, BLOCKS_PER_CANVAS_REGION);
        }

        TextureUtils.updateTexture(textureId, BLOCKS_PER_CANVAS_REGION, BLOCKS_PER_CANVAS_REGION, data.getPixels());
    }

    public void delete() {
        if (textureId != -1) {
            TextureUtils.deleteTexture(textureId);
            textureId = -1;
        }
    }
}
