package ux.omni.vanillalib.api.chat;

import ux.omni.vanillalib.api.chat.contents.PlainTextContents;
import ux.omni.vanillalib.api.chat.contents.TranslatableContents;

import java.util.List;
import java.util.Optional;

/**
 * Modern-style Component for Vanilla Lib.
 * Based on net.minecraft.network.chat.Component from Minecraft 26_2.
 */
public interface Component extends FormattedText {
    Style getStyle();
    ComponentContents getContents();
    List<Component> getSiblings();

    @Override
    default <T> Optional<T> visit(ContentConsumer<T> output) {
        Optional<T> result = getContents().visit(output);
        if (result.isPresent()) return result;
        for (Component sibling : getSiblings()) {
            result = sibling.visit(output);
            if (result.isPresent()) return result;
        }
        return Optional.empty();
    }

    @Override
    default <T> Optional<T> visit(StyledContentConsumer<T> output, Style parentStyle) {
        Style style = getStyle().applyTo(parentStyle);
        Optional<T> result = getContents().visit(output, style);
        if (result.isPresent()) return result;
        for (Component sibling : getSiblings()) {
            result = sibling.visit(output, style);
            if (result.isPresent()) return result;
        }
        return Optional.empty();
    }

    @Override
    default String getString() {
        return FormattedText.super.getString();
    }

    static MutableComponent literal(String text) {
        return new MutableComponent(new PlainTextContents(text));
    }

    static MutableComponent translatable(String key) {
        return new MutableComponent(new TranslatableContents(key, null, new Object[0]));
    }

    static MutableComponent empty() {
        return literal("");
    }
}
