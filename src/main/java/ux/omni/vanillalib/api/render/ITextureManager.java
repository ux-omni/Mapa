package ux.omni.vanillalib.api.render;

import net.minecraft.client.render.texture.TextureDownloaded;
import java.util.Map;

public interface ITextureManager {
    Map<String, TextureDownloaded> vanillalib$getDownloadedTextures();
}
