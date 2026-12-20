package ux.omni.vanillalib.api.gui.font;

import it.unimi.dsi.fastutil.ints.IntSet;
import java.util.function.Function;

public interface GlyphProvider extends AutoCloseable {
    @Override
    default void close() {}

    UnbakedGlyph getGlyph(int codepoint);
    IntSet getSupportedGlyphs();

    interface Conditional {
        GlyphProvider provider();
        Function<Object, Boolean> filter(); // Placeholder for FontOption filter
    }
}
