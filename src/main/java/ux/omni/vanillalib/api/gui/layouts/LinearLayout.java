package ux.omni.vanillalib.api.gui.layouts;

import ux.omni.vanillalib.api.gui.components.Widget;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class LinearLayout implements Layout {
    private final List<LayoutElement> children = new ArrayList<>();
    private int x, y, width, height;
    private final Orientation orientation;
    private int spacing = 0;

    public LinearLayout(Orientation orientation) {
        this.orientation = orientation;
    }

    public static LinearLayout vertical() { return new LinearLayout(Orientation.VERTICAL); }
    public static LinearLayout horizontal() { return new LinearLayout(Orientation.HORIZONTAL); }

    public <T extends LayoutElement> T addChild(T child) {
        children.add(child);
        arrangeElements();
        return child;
    }

    public void setSpacing(int spacing) {
        this.spacing = spacing;
        arrangeElements();
    }

    @Override
    public void arrangeElements() {
        int currentX = this.x;
        int currentY = this.y;
        int totalWidth = 0;
        int totalHeight = 0;

        for (LayoutElement child : children) {
            child.setPosition(currentX, currentY);
            if (orientation == Orientation.VERTICAL) {
                int h = child.getHeight() + spacing;
                currentY += h;
                totalHeight += h;
                totalWidth = Math.max(totalWidth, child.getWidth());
            } else {
                int w = child.getWidth() + spacing;
                currentX += w;
                totalWidth += w;
                totalHeight = Math.max(totalHeight, child.getHeight());
            }
        }
        this.width = totalWidth;
        this.height = totalHeight;
    }

    @Override public void setX(int x) { this.x = x; arrangeElements(); }
    @Override public void setY(int y) { this.y = y; arrangeElements(); }
    @Override public int getX() { return x; }
    @Override public int getY() { return y; }
    @Override public int getWidth() { return width; }
    @Override public int getHeight() { return height; }

    @Override
    public void visitWidgets(Consumer<Widget> widgetVisitor) {
        for (LayoutElement child : children) child.visitWidgets(widgetVisitor);
    }

    public enum Orientation { VERTICAL, HORIZONTAL }
}
