package ux.omni.vanillalib.api.chat.contents;

import ux.omni.vanillalib.api.chat.ComponentContents;
import ux.omni.vanillalib.api.chat.FormattedText;
import ux.omni.vanillalib.api.chat.Style;

import java.util.Optional;

public record TranslatableContents(String key, String fallback, Object[] args) implements ComponentContents {
    @Override
    public <T> Optional<T> visit(FormattedText.ContentConsumer<T> output) {
        // Simple implementation for now - in reality this would translate the string
        return output.accept(key);
    }

    @Override
    public <T> Optional<T> visit(FormattedText.StyledContentConsumer<T> output, Style currentStyle) {
        // Simple implementation for now
        return output.accept(currentStyle, key);
    }

    @Override
    public String toString() {
        return "translation{key='" + key + "'}";
    }
}
