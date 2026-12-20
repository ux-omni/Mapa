package ux.omni.vanillalib.api.render.model;

import ux.omni.vanillalib.api.render.VertexConsumer;
import org.joml.Matrix4fc;

public interface MutableQuadView extends QuadView {
    MutableQuadView pos(int vertexIndex, float x, float y, float z);
    MutableQuadView color(int vertexIndex, int color);
    MutableQuadView uv(int vertexIndex, float u, float v);
    MutableQuadView lightmap(int vertexIndex, int light);

    /**
     * Emits the quad to the vertex consumer.
     */
    void emit(Matrix4fc matrix, VertexConsumer buffer);
}
