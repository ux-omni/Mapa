package ux.omni.vanillalib.api.gui.font;

import org.joml.Matrix4fc;
import ux.omni.vanillalib.api.chat.Style;
import ux.omni.vanillalib.api.gui.TextRenderable;
import ux.omni.vanillalib.api.render.VertexConsumer;

public record BakedSheetGlyph(
    GlyphInfo info,
    float u0, float u1, float v0, float v1,
    float left, float right, float up, float down
) implements BakedGlyph {

    @Override
    public void render(Matrix4fc pose, VertexConsumer buffer, int color, float x, float y) {
        // Simple render
        render(false, x, y, 0.0f, pose, buffer, color);
    }

    public void render(boolean italic, float x, float y, float z, Matrix4fc pose, VertexConsumer builder, int color) {
        float x0 = x + this.left;
        float x1 = x + this.right;
        float y0 = y + this.up;
        float y1 = y + this.down;
        float shear0 = italic ? 1.0f : 0.0f;
        float shear1 = italic ? 0.0f : 0.0f; // BTA might not support shearing easily here

        builder.addVertex(pose, x0 + shear0, y0, z).setColor(color).setUv(u0, v0).setUv2(15, 15);
        builder.addVertex(pose, x0 + shear1, y1, z).setColor(color).setUv(u0, v1).setUv2(15, 15);
        builder.addVertex(pose, x1 + shear1, y1, z).setColor(color).setUv(u1, v1).setUv2(15, 15);
        builder.addVertex(pose, x1 + shear0, y0, z).setColor(color).setUv(u1, v0).setUv2(15, 15);
    }

    public TextRenderable.Styled createGlyph(float x, float y, int color, int shadowColor, Style style, float boldOffset, float shadowOffset) {
        return new TextRenderable.Styled() {
            @Override
            public void render(Matrix4fc pose, VertexConsumer buffer, int packedLightCoords, boolean flat) {
                BakedSheetGlyph.this.render(style.isItalic(), x, y, 0, pose, buffer, color);
            }
        };
    }
}
