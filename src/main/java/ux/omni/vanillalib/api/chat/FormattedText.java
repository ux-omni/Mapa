package ux.omni.vanillalib.api.chat;

import java.util.Optional;

/**
 * Modern-style FormattedText for Vanilla Lib.
 * Based on net.minecraft.network.chat.FormattedText from Minecraft 26_2.
 */
public interface FormattedText {
    Optional<Object> STOP_ITERATION = Optional.of(new Object()); // Using Object as a placeholder for Unit

    <T> Optional<T> visit(ContentConsumer<T> output);
    <T> Optional<T> visit(StyledContentConsumer<T> output, Style parentStyle);

    default String getString() {
        StringBuilder builder = new StringBuilder();
        this.visit(contents -> {
            builder.append(contents);
            return Optional.empty();
        });
        return builder.toString();
    }

    @FunctionalInterface
    interface ContentConsumer<T> {
        Optional<T> accept(String contents);
    }

    @FunctionalInterface
    interface StyledContentConsumer<T> {
        Optional<T> accept(Style style, String contents);
    }
}
