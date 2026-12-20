package ux.omni.vanillalib.api.gui;

import ux.omni.vanillalib.api.chat.Component;
import ux.omni.vanillalib.api.chat.Style;
import ux.omni.vanillalib.api.gui.font.BakedGlyph;
import ux.omni.vanillalib.api.gui.font.FontSet;
import ux.omni.vanillalib.api.gui.font.VanillaFontSet;
import ux.omni.vanillalib.api.render.MultiBufferSource;
import ux.omni.vanillalib.api.render.PoseStack;
import ux.omni.vanillalib.api.render.RenderPipeline;
import ux.omni.vanillalib.api.render.VertexConsumer;
import ux.omni.vanillalib.api.util.StringDecomposer;

public class Font {
    private final FontSet fontSet;
    private final StringSplitter splitter;
    private static final Font DEFAULT = new Font(new VanillaFontSet());

    public Font(FontSet fontSet) {
        this.fontSet = fontSet;
        this.splitter = new StringSplitter((codepoint, style) -> {
            BakedGlyph glyph = fontSet.getGlyph(codepoint);
            return glyph != null ? glyph.info().getAdvance() : 6.0f;
        });
    }

    public static Font get() {
        return DEFAULT;
    }

    public int width(String text) {
        return (int) splitter.stringWidth(text);
    }

    public int width(Component component) {
        return width(component.getString());
    }

    public void drawInBatch(String text, float x, float y, int color, boolean shadow,
                            PoseStack poseStack, MultiBufferSource bufferSource) {
        VertexConsumer buffer = bufferSource.getBuffer(ux.omni.vanillalib.api.render.RenderTypes.text(ux.omni.vanillalib.api.resources.Identifier.of("minecraft", "textures/gui/font/default.png")));

        float[] currentX = { x };
        StringDecomposer.iterateFormatted(text, Style.EMPTY, (pos, style, cp) -> {
            BakedGlyph glyph = fontSet.getGlyph(cp);
            if (glyph != null) {
                if (shadow) {
                    glyph.render(poseStack.last().pose, buffer, (color & 0xFCFCFC) >> 2 | (color & 0xFF000000), currentX[0] + 1, y + 1);
                }
                glyph.render(poseStack.last().pose, buffer, color, currentX[0], y);
                currentX[0] += glyph.info().getAdvance();
            }
            return true;
        });
    }
}
