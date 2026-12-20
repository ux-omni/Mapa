package ux.omni.vanillalib.api.chat;

/**
 * Modern-style character sink for string iteration.
 * Based on net.minecraft.util.FormattedCharSink from Minecraft 26_2.
 */
@FunctionalInterface
public interface FormattedCharSink {
    /**
     * Called for each code point during iteration.
     * @param index The position in the string.
     * @param style The current style of the character.
     * @param codePoint The Unicode code point.
     * @return true to continue iteration, false to stop.
     */
    boolean accept(int index, Style style, int codePoint);
}
