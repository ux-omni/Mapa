package ux.omni.vanillalib.api.chat.contents;

import ux.omni.vanillalib.api.chat.ComponentContents;
import ux.omni.vanillalib.api.chat.FormattedText;
import ux.omni.vanillalib.api.chat.Style;

import java.util.Optional;

public record PlainTextContents(String text) implements ComponentContents {
    @Override
    public <T> Optional<T> visit(FormattedText.ContentConsumer<T> output) {
        return output.accept(text);
    }

    @Override
    public <T> Optional<T> visit(FormattedText.StyledContentConsumer<T> output, Style currentStyle) {
        return output.accept(currentStyle, text);
    }

    @Override
    public String toString() {
        return "literal{" + text + "}";
    }
}
