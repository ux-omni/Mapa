package ux.omni.vanillalib.api.gui.components;

import ux.omni.vanillalib.api.gui.GuiGraphics;
import ux.omni.vanillalib.api.gui.layouts.LayoutElement;
import ux.omni.vanillalib.api.input.KeyEvent;
import ux.omni.vanillalib.api.input.MouseButtonEvent;

import java.util.function.Consumer;

public interface Widget extends LayoutElement {
    void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks);

    default boolean mouseClicked(MouseButtonEvent event) { return false; }
    default boolean keyPressed(KeyEvent event) { return false; }

    @Override
    default void visitWidgets(Consumer<Widget> widgetVisitor) {
        widgetVisitor.accept(this);
    }
}
