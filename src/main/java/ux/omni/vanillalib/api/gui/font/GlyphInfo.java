package ux.omni.vanillalib.api.gui.font;

public interface GlyphInfo {
    float getAdvance();

    default float getAdvance(boolean bold) {
        return this.getAdvance() + (bold ? this.getBoldOffset() : 0.0F);
    }

    default float getBoldOffset() {
        return 1.0F;
    }

    default float getShadowOffset() {
        return 1.0F;
    }

    static GlyphInfo simple(final float advance) {
        return () -> advance;
    }
}
