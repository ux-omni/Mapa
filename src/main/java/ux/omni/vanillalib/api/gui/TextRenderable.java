package ux.omni.vanillalib.api.gui;

import org.joml.Matrix4fc;
import ux.omni.vanillalib.api.render.VertexConsumer;

public interface TextRenderable {
    void render(Matrix4fc pose, VertexConsumer buffer, int packedLightCoords, boolean flat);

    float left();
    float top();
    float right();
    float bottom();

    interface Styled extends TextRenderable {
        @Override
        default float left() { return 0; }
        @Override
        default float top() { return 0; }
        @Override
        default float right() { return 0; }
        @Override
        default float bottom() { return 0; }
    }
}
