package ux.omni.vanillalib.api.chat;

import java.util.Objects;

/**
 * Modern-style TextColor for Vanilla Lib.
 */
public final class TextColor {
    private final int value;

    private TextColor(int value) {
        this.value = value & 0xFFFFFF;
    }

    public static TextColor fromRgb(int rgb) {
        return new TextColor(rgb);
    }

    public int getValue() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof TextColor that)) return false;
        return value == that.value;
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public String toString() {
        return String.format("#%06X", value);
    }
}
