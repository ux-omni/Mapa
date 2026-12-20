package ux.omni.vanillalib.api.gui.layouts;

import java.util.function.Consumer;
import ux.omni.vanillalib.api.gui.components.Widget;

public interface LayoutElement {
    void setX(int x);
    void setY(int y);
    int getX();
    int getY();
    int getWidth();
    int getHeight();

    default void setPosition(int x, int y) {
        setX(x);
        setY(y);
    }

    // Modern visit pattern
    void visitWidgets(Consumer<Widget> widgetVisitor);
}
