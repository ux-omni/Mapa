package ux.omni.vanillalib.mixin;

import net.minecraft.client.render.TextureManager;
import net.minecraft.client.render.texture.TextureDownloaded;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import ux.omni.vanillalib.api.render.ITextureManager;

import java.util.Map;

@Mixin(value = TextureManager.class, remap = false)
public abstract class TextureManagerMixin implements ITextureManager {

    @Shadow public Map<String, TextureDownloaded> downloadedTextures;

    @Override
    public Map<String, TextureDownloaded> vanillalib$getDownloadedTextures() {
        return downloadedTextures;
    }
}
