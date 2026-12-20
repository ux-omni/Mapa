package ux.omni.vanillalib.api.util;

import ux.omni.vanillalib.api.chat.FormattedCharSink;
import ux.omni.vanillalib.api.chat.FormattedText;
import ux.omni.vanillalib.api.chat.Style;

import java.util.Optional;

public class StringDecomposer {
    private static final char FORMAT_CHAR = '§';

    public static boolean iterate(String string, Style style, FormattedCharSink output) {
        int length = string.length();
        for (int i = 0; i < length; i++) {
            char ch = string.charAt(i);
            int cp = (int) ch;
            if (Character.isHighSurrogate(ch) && i + 1 < length) {
                char low = string.charAt(i + 1);
                if (Character.isLowSurrogate(low)) {
                    cp = Character.toCodePoint(ch, low);
                    i++;
                }
            }
            if (!output.accept(i, style, cp)) return false;
        }
        return true;
    }

    public static boolean iterateFormatted(String string, Style style, FormattedCharSink output) {
        int length = string.length();
        for (int i = 0; i < length; i++) {
            char ch = string.charAt(i);
            if (ch == FORMAT_CHAR && i + 1 < length) {
                i++;
                continue;
            }
            if (!output.accept(i, style, (int)ch)) return false;
        }
        return true;
    }

    public static boolean iterateFormatted(FormattedText component, Style rootStyle, FormattedCharSink output) {
        Optional<Object> result = component.visit((style, contents) ->
            iterateFormatted(contents, style, output) ? Optional.empty() : Optional.of(new Object()),
            rootStyle
        );
        return result.isEmpty();
    }
}
