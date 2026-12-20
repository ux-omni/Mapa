package ux.omni.vanillalib.api.render;

import net.minecraft.client.render.renderer.DrawMode;
import org.lwjgl.BufferUtils;

import java.nio.ByteBuffer;

public class BufferBuilder implements VertexConsumer {
    private ByteBuffer buffer;
    private int vertexCount;
    private final int vertexSize = 32; // 3 pos (12) + 1 color (4) + 2 uv (8) + 2 uv2 (8) = 32 bytes
    private DrawMode currentMode;

    // Current vertex data
    private float curX, curY, curZ;
    private float curU, curV;
    private int curLU, curLV;
    private int curR = 255, curG = 255, curB = 255, curA = 255;

    public BufferBuilder(int initialCapacity) {
        this.buffer = BufferUtils.createByteBuffer(initialCapacity * vertexSize);
    }

    public void begin(DrawMode mode) {
        this.clear();
        this.currentMode = mode;
    }

    public void end() {
        // No-op for compatibility with old code, MultiBufferSource handles drawing
    }

    @Override
    public VertexConsumer vertex(float x, float y, float z) {
        this.curX = x; this.curY = y; this.curZ = z;
        return this;
    }

    @Override
    public VertexConsumer color(int r, int g, int b, int a) {
        this.curR = r; this.curG = g; this.curB = b; this.curA = a;
        return this;
    }

    @Override
    public VertexConsumer uv(float u, float v) {
        this.curU = u; this.curV = v;
        return this;
    }

    @Override
    public VertexConsumer uv1(int u, int v) {
        return this;
    }

    @Override
    public VertexConsumer uv2(int u, int v) {
        this.curLU = u; this.curLV = v;
        return this;
    }

    @Override
    public VertexConsumer normal(float x, float y, float z) { return this; }

    @Override
    public void endVertex() {
        buffer.putFloat(curX).putFloat(curY).putFloat(curZ);
        buffer.put((byte)curR).put((byte)curG).put((byte)curB).put((byte)curA);
        buffer.putFloat(curU).putFloat(curV);
        buffer.putInt(curLU).putInt(curLV);
        vertexCount++;
    }

    public void clear() {
        buffer.clear();
        vertexCount = 0;
    }

    public int getVertexCount() { return vertexCount; }
    public ByteBuffer getBuffer() {
        ByteBuffer copy = buffer.duplicate();
        copy.flip();
        return copy;
    }
    public DrawMode getDrawMode() { return currentMode; }
}
