package ux.omni.vanillalib.api.gui.font;

import ux.omni.vanillalib.api.resources.Identifier;
import java.util.HashMap;
import java.util.Map;

/**
 * Simplified modern FontManager for BTA.
 */
public class FontManager implements AutoCloseable {
    private final Map<Identifier, FontSet> fontSets = new HashMap<>();
    private final FontSet missingFontSet = new FontSet();

    public FontManager() {
    }

    public FontSet getFontSet(Identifier id) {
        return fontSets.getOrDefault(id, missingFontSet);
    }

    public void registerFont(Identifier id, FontSet fontSet) {
        fontSets.put(id, fontSet);
    }

    @Override
    public void close() {
        fontSets.values().forEach(FontSet::close);
        missingFontSet.close();
    }
}
