package ux.omni.vanillalib.api.render;

import net.minecraft.client.render.renderer.GLRenderer;
import net.minecraft.client.render.renderer.Shaders;
import net.minecraft.client.render.tessellator.TessellatorGeneral;

import java.nio.ByteBuffer;
import java.util.HashMap;
import java.util.Map;

public class MultiBufferSource {
    private final Map<RenderType, BufferBuilder> builders = new HashMap<>();

    public VertexConsumer getBuffer(RenderType type) {
        return builders.computeIfAbsent(type, t -> new BufferBuilder(4096));
    }

    public void endBatch() {
        for (Map.Entry<RenderType, BufferBuilder> entry : builders.entrySet()) {
            draw(entry.getKey(), entry.getValue());
        }
    }

    private void draw(RenderType type, BufferBuilder builder) {
        int vertexCount = builder.getVertexCount();
        if (vertexCount == 0) return;

        // Важно: в BTA нужно установить шейдер до начала работы тесселлятора
        if (type.texture != null) {
            GLRenderer.setShader(Shaders.INTERFACE);
        } else {
            GLRenderer.setShader(Shaders.COLOR);
        }

        type.setupRenderState();
        TessellatorGeneral t = GLRenderer.getTessellator();
        ByteBuffer data = builder.getBuffer();

        t.startDrawingQuads();
        while (data.hasRemaining()) {
            float x = data.getFloat();
            float y = data.getFloat();
            float z = data.getFloat();

            int r = data.get() & 0xFF;
            int g = data.get() & 0xFF;
            int b = data.get() & 0xFF;
            int a = data.get() & 0xFF;
            t.setColor4i(r, g, b, a);

            float u = data.getFloat();
            float v = data.getFloat();
            t.setTextureUV(u, v);

            // Skip lightmap
            data.getInt();
            data.getInt();

            t.addVertex(x, y, z);
        }
        t.draw();

        builder.clear();
        type.clearRenderState();
    }
}
