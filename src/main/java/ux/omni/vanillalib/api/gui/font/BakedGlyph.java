package ux.omni.vanillalib.api.gui.font;

import ux.omni.vanillalib.api.chat.Style;
import ux.omni.vanillalib.api.gui.TextRenderable;
import ux.omni.vanillalib.api.render.VertexConsumer;
import org.joml.Matrix4fc;

public interface BakedGlyph {
    GlyphInfo info();

    void render(Matrix4fc pose, VertexConsumer buffer, int color, float x, float y);
}
