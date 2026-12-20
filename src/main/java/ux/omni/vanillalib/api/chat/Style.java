package ux.omni.vanillalib.api.chat;

import java.util.Objects;

/**
 * Modern-style Style for Vanilla Lib.
 */
public final class Style {
    public static final Style EMPTY = new Style(null, null, null);

    private final TextColor color;
    private final Boolean bold;
    private final Boolean italic;

    private Style(TextColor color, Boolean bold, Boolean italic) {
        this.color = color;
        this.bold = bold;
        this.italic = italic;
    }

    public TextColor getColor() {
        return color;
    }

    public boolean isBold() {
        return bold == Boolean.TRUE;
    }

    public boolean isItalic() {
        return italic == Boolean.TRUE;
    }

    public Style withColor(TextColor color) {
        return new Style(color, this.bold, this.italic);
    }

    public Style withBold(Boolean bold) {
        return new Style(this.color, bold, this.italic);
    }

    public Style withItalic(Boolean italic) {
        return new Style(this.color, this.bold, italic);
    }

    /**
     * Applies this style over another style.
     * Any non-null properties in this style will override the corresponding properties in the other style.
     */
    public Style applyTo(Style other) {
        if (this == EMPTY) {
            return other;
        }
        if (other == EMPTY) {
            return this;
        }
        return new Style(
            this.color != null ? this.color : other.color,
            this.bold != null ? this.bold : other.bold,
            this.italic != null ? this.italic : other.italic
        );
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Style style)) return false;
        return Objects.equals(color, style.color) && Objects.equals(bold, style.bold) && Objects.equals(italic, style.italic);
    }

    @Override
    public int hashCode() {
        return Objects.hash(color, bold, italic);
    }
}
