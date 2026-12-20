package ux.omni.mapa.client.texture;

import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import java.awt.image.BufferedImage;
import java.nio.IntBuffer;

import static ux.omni.mapa.core.MPConstants.BLOCKS_PER_CANVAS_REGION;

public final class TextureUtils {

    private static final IntBuffer REGION_BUFFER = BufferUtils.createIntBuffer(BLOCKS_PER_CANVAS_REGION * BLOCKS_PER_CANVAS_REGION);

    public static BufferedImage pixelsToBufferedImage(int[] pixels, int width, int height) {
        BufferedImage img = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        img.setRGB(0, 0, width, height, pixels, 0, width);
        return img;
    }

    public static int createBlankTexture(int width, int height) {
        int textureId = GL11.glGenTextures();
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, textureId);

        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_NEAREST);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_NEAREST);

        GL11.glTexImage2D(
                GL11.GL_TEXTURE_2D,
                0,
                GL11.GL_RGBA,
                width,
                height,
                0,
                GL11.GL_RGBA,
                GL11.GL_UNSIGNED_BYTE,
                (IntBuffer) null
        );

        return textureId;
    }

    public static int createTextureFromBufferedImage(BufferedImage image) {
        int width = image.getWidth();
        int height = image.getHeight();
        int textureId = createBlankTexture(width, height);

        int[] pixels = new int[width * height];
        image.getRGB(0, 0, width, height, pixels, 0, width);
        updateTexture(textureId, width, height, pixels);

        return textureId;
    }

    public static synchronized void updateTexture(int textureId, int width, int height, int[] pixels) {
        if (textureId <= 0 || pixels == null || pixels.length < width * height) return;

        IntBuffer buffer;
        if (width == BLOCKS_PER_CANVAS_REGION && height == BLOCKS_PER_CANVAS_REGION) {
            REGION_BUFFER.clear();
            REGION_BUFFER.put(pixels);
            REGION_BUFFER.flip();
            buffer = REGION_BUFFER;
        } else {
            buffer = BufferUtils.createIntBuffer(pixels.length);
            buffer.put(pixels);
            buffer.flip();
        }

        GL11.glBindTexture(GL11.GL_TEXTURE_2D, textureId);

        GL11.glPixelStorei(GL11.GL_UNPACK_ALIGNMENT, 1);

        GL11.glTexSubImage2D(
                GL11.GL_TEXTURE_2D,
                0,
                0,
                0,
                width,
                height,
                GL12.GL_BGRA,
                GL12.GL_UNSIGNED_INT_8_8_8_8_REV,
                buffer
        );
    }

    public static void deleteTexture(int textureId) {
        if (textureId > 0) {
            GL11.glDeleteTextures(textureId);
        }
    }
}
