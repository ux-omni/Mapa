package ux.omni.vanillalib.api.render;

import net.minecraft.client.render.ImageParser;
import java.awt.image.BufferedImage;

public class ImageParserPlayer implements ImageParser {
    @Override
    public BufferedImage parseImage(BufferedImage image) {
        if (image == null) return null;
        // Basic parser: just return the image.
        // Modern skins (64x64) work fine as is.
        return image;
    }
}
