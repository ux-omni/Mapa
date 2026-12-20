package ux.omni.vanillalib.api.render;

import net.minecraft.client.render.tessellator.TessellatorGeneral;
import org.joml.Matrix4fc;
import org.joml.Vector3f;

public class TessellatorVertexConsumer implements VertexConsumer {
    private final TessellatorGeneral t;

    public TessellatorVertexConsumer(TessellatorGeneral tessellator) {
        this.t = tessellator;
    }

    @Override
    public VertexConsumer vertex(float x, float y, float z) {
        t.addVertex(x, y, z);
        return this;
    }

    @Override
    public VertexConsumer color(int r, int g, int b, int a) {
        t.setColor4i(r, g, b, a);
        return this;
    }

    @Override
    public VertexConsumer uv(float u, float v) {
        t.setTextureUV(u, v);
        return this;
    }

    @Override
    public VertexConsumer uv1(int u, int v) {
        return this;
    }

    @Override
    public VertexConsumer uv2(int u, int v) {
        t.setLightmapCoord2i(u, v);
        return this;
    }

    @Override
    public VertexConsumer normal(float x, float y, float z) {
        t.setNormal(x, y, z);
        return this;
    }

    @Override
    public void endVertex() {
        // TessellatorGeneral in BTA fixes vertex on addVertex,
        // so endVertex is a no-op here.
    }
}
