package ux.omni.vanillalib.api.render;

import org.joml.Matrix4fc;
import org.joml.Vector3f;

public interface VertexConsumer {
    VertexConsumer vertex(float x, float y, float z);
    VertexConsumer color(int r, int g, int b, int a);
    VertexConsumer uv(float u, float v);
    VertexConsumer uv1(int u, int v);
    VertexConsumer uv2(int u, int v);
    VertexConsumer normal(float x, float y, float z);
    void endVertex();

    default VertexConsumer color(int color) {
        return color((color >> 16) & 0xFF, (color >> 8) & 0xFF, color & 0xFF, (color >> 24) & 0xFF);
    }

    default VertexConsumer vertex(Matrix4fc matrix, float x, float y, float z) {
        Vector3f pos = matrix.transformPosition(x, y, z, new Vector3f());
        return this.vertex(pos.x(), pos.y(), pos.z());
    }

    // Compatibility methods for old code
    default VertexConsumer addVertex(float x, float y, float z) { return vertex(x, y, z); }
    default VertexConsumer addVertex(Matrix4fc m, float x, float y, float z) { return vertex(m, x, y, z); }
    default VertexConsumer setColor(int c) { return color(c); }
    default VertexConsumer setColor(int r, int g, int b, int a) { return color(r, g, b, a); }
    default VertexConsumer setUv(float u, float v) { return uv(u, v); }
    default VertexConsumer setUv1(int u, int v) { return uv1(u, v); }
    default VertexConsumer setUv2(int u, int v) { return uv2(u, v); }
    default VertexConsumer setNormal(float x, float y, float z) { return normal(x, y, z); }
}
