package ux.omni.vanillalib.api.chat;

import java.util.Optional;

/**
 * Modern-style ComponentContents for Vanilla Lib.
 * Based on net.minecraft.network.chat.ComponentContents from Minecraft 26_2.
 */
public interface ComponentContents {
    <T> Optional<T> visit(FormattedText.ContentConsumer<T> output);
    <T> Optional<T> visit(FormattedText.StyledContentConsumer<T> output, Style currentStyle);
}
