package ux.omni.vanillalib.api.gui.font;

import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;

public class LegacyBtaGlyphProvider implements GlyphProvider {
    private final int[] charWidths;
    private final int textureWidth;
    private final int textureHeight;

    public LegacyBtaGlyphProvider(int[] charWidths, int texW, int texH) {
        this.charWidths = charWidths;
        this.textureWidth = texW;
        this.textureHeight = texH;
    }

    @Override
    public UnbakedGlyph getGlyph(int codepoint) {
        if (codepoint < 0 || codepoint >= 256) return null; // Legacy ASCII only for now

        int row = codepoint / 16;
        int col = codepoint % 16;
        float u0 = col / 16.0f;
        float v0 = row / 16.0f;
        float u1 = (col + 1) / 16.0f;
        float v1 = (row + 1) / 16.0f;

        float width = charWidths[codepoint];

        return new UnbakedGlyph() {
            @Override
            public GlyphInfo info() {
                return () -> width;
            }

            @Override
            public BakedGlyph bake(Stitcher stitcher) {
                return new BakedSheetGlyph(info(), u0, u1, v0, v1, 0, width, 0, 8);
            }
        };
    }

    @Override
    public IntSet getSupportedGlyphs() {
        IntSet set = new IntOpenHashSet();
        for (int i = 0; i < 256; i++) set.add(i);
        return set;
    }
}
