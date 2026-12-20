package ux.omni.vanillalib.mixin.accessor;

import net.minecraft.client.render.TextureManager;
import net.minecraft.client.render.texture.Texture;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Map;

@Mixin(value = TextureManager.class, remap = false)
public interface TextureManagerAccessor {
    @Accessor("textureMap")
    Map<String, Texture> getTextureMap();
}
