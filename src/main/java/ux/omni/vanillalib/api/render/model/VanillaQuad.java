package ux.omni.vanillalib.api.render.model;

import ux.omni.vanillalib.api.render.VertexConsumer;
import ux.omni.vanillalib.api.render.light.QuadLightData;
import org.joml.Matrix4fc;

public class VanillaQuad implements MutableQuadView {
    private final float[] x = new float[4];
    private final float[] y = new float[4];
    private final float[] z = new float[4];
    private final int[] color = new int[4];
    private final float[] u = new float[4];
    private final float[] v = new float[4];
    private final int[] lightmap = new int[4];

    @Override public float x(int i) { return x[i]; }
    @Override public float y(int i) { return y[i]; }
    @Override public float z(int i) { return z[i]; }
    @Override public int color(int i) { return color[i]; }
    @Override public float u(int i) { return u[i]; }
    @Override public float v(int i) { return v[i]; }
    @Override public int lightmap(int i) { return lightmap[i]; }

    @Override
    public MutableQuadView pos(int i, float x, float y, float z) {
        this.x[i] = x; this.y[i] = y; this.z[i] = z;
        return this;
    }

    @Override
    public MutableQuadView color(int i, int color) {
        this.color[i] = color;
        return this;
    }

    @Override
    public MutableQuadView uv(int i, float u, float v) {
        this.u[i] = u; this.v[i] = v;
        return this;
    }

    @Override
    public MutableQuadView lightmap(int i, int light) {
        this.lightmap[i] = light;
        return this;
    }

    @Override
    public void emit(Matrix4fc matrix, VertexConsumer buffer) {
        for (int i = 0; i < 4; i++) {
            buffer.vertex(matrix, x[i], y[i], z[i])
                  .color(color[i])
                  .uv(u[i], v[i])
                  .uv2(lightmap[i] & 0xFFFF, (lightmap[i] >> 16) & 0xFFFF)
                  .endVertex();
        }
    }

    public void emit(Matrix4fc matrix, VertexConsumer buffer, QuadLightData light) {
        for (int i = 0; i < 4; i++) {
            int c = color[i];
            float br = light.br[i];
            int r = (int) (((c >> 16) & 0xFF) * br);
            int g = (int) (((c >> 8) & 0xFF) * br);
            int b = (int) ((c & 0xFF) * br);
            int a = (c >> 24) & 0xFF;

            buffer.vertex(matrix, x[i], y[i], z[i])
                  .color(r, g, b, a)
                  .uv(u[i], v[i])
                  .uv2(light.lm[i] & 0xFFFF, (light.lm[i] >> 16) & 0xFFFF)
                  .endVertex();
        }
    }
}
