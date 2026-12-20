package ux.omni.vanillalib.api.render;

import net.minecraft.client.Minecraft;
import net.minecraft.client.render.renderer.GLRenderer;
import ux.omni.vanillalib.api.resources.Identifier;
import java.util.Objects;

public class RenderType {
    protected final String name;
    protected final RenderPipeline pipeline;
    protected final Identifier texture;

    protected RenderType(String name, RenderPipeline pipeline, Identifier texture) {
        this.name = name;
        this.pipeline = pipeline;
        this.texture = texture;
    }

    public static RenderType create(String name, RenderPipeline pipeline, Identifier texture) {
        return new RenderType(name, pipeline, texture);
    }

    public void setupRenderState() {
        pipeline.setupState();
        if (texture != null) {
            // В BTA Core Profile TEXTURE_2D не нужно включать через glEnable,
            // шейдер INTERFACE автоматически использует привязанную текстуру.
            String path;
            if (texture.namespace().equals("minecraft")) {
                path = texture.path().startsWith("/") ? texture.path() : "/" + texture.path();
            } else {
                path = "/" + texture.namespace() + "/" + texture.path();
            }
            Minecraft.getMinecraft().textureManager.loadTexture(path).bind();
        }
        GLRenderer.setColor4f(1.0f, 1.0f, 1.0f, 1.0f);
    }

    public void clearRenderState() {
        pipeline.clearState();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        RenderType that = (RenderType) o;
        return Objects.equals(name, that.name) && Objects.equals(pipeline, that.pipeline) && Objects.equals(texture, that.texture);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, pipeline, texture);
    }
}
