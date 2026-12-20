package ux.omni.vanillalib.api.gui.font;

import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.util.ArrayList;
import java.util.List;

public class FontSet implements AutoCloseable {
    private final List<GlyphProvider> providers = new ArrayList<>();
    private final Int2ObjectMap<BakedGlyph> glyphCache = new Int2ObjectOpenHashMap<>();

    private final UnbakedGlyph.Stitcher stitcher = new UnbakedGlyph.Stitcher() {
        @Override
        public BakedGlyph stitch(GlyphInfo info, Object bitmap) {
            // В полноценной реализации здесь была бы упаковка в атлас.
            // Для BTA провайдер сам создает запеченный глиф.
            return null;
        }

        @Override
        public BakedGlyph getMissing() {
            return null;
        }
    };

    public void addProvider(GlyphProvider provider) {
        providers.add(provider);
    }

    public BakedGlyph getGlyph(int codepoint) {
        return glyphCache.computeIfAbsent(codepoint, cp -> {
            for (GlyphProvider provider : providers) {
                UnbakedGlyph unbaked = provider.getGlyph(cp);
                if (unbaked != null) {
                    return unbaked.bake(stitcher);
                }
            }
            return null;
        });
    }

    @Override
    public void close() {
        providers.forEach(p -> {
            try { p.close(); } catch (Exception ignored) {}
        });
    }
}
