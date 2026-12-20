package ux.omni.vanillalib.api.gui.font;

public interface UnbakedGlyph {
    GlyphInfo info();
    BakedGlyph bake(Stitcher stitcher);

    interface Stitcher {
        BakedGlyph stitch(GlyphInfo info, Object bitmap); // Object as placeholder for GlyphBitmap
        BakedGlyph getMissing();
    }
}
