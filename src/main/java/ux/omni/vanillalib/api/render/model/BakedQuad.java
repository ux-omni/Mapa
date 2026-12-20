package ux.omni.vanillalib.api.render.model;

import net.minecraft.core.util.helper.Side;

public class BakedQuad {
    protected final int[] vertexData;
    protected final int tintIndex;
    protected final Side side;

    public BakedQuad(int[] vertexData, int tintIndex, Side side) {
        this.vertexData = vertexData;
        this.tintIndex = tintIndex;
        this.side = side;
    }

    public int[] getVertexData() {
        return vertexData;
    }

    public boolean hasTint() {
        return tintIndex != -1;
    }

    public int getTintIndex() {
        return tintIndex;
    }

    public Side getSide() {
        return side;
    }

    public void pipe(MutableQuadView quad) {
        // Unpack vertexData into the MutableQuadView
        // Assumes vertexData format: 4 vertices * (3 float pos + 1 int color + 2 float uv + 1 int light)
        for (int i = 0; i < 4; i++) {
            int offset = i * 8; // 8 ints per vertex
            float x = Float.intBitsToFloat(vertexData[offset]);
            float y = Float.intBitsToFloat(vertexData[offset + 1]);
            float z = Float.intBitsToFloat(vertexData[offset + 2]);
            int color = vertexData[offset + 3];
            float u = Float.intBitsToFloat(vertexData[offset + 4]);
            float v = Float.intBitsToFloat(vertexData[offset + 5]);
            int lm = vertexData[offset + 6];

            quad.pos(i, x, y, z);
            quad.color(i, color);
            quad.uv(i, u, v);
            quad.lightmap(i, lm);
        }
    }
}
