package ux.omni.vanillalib.api.gui.layouts;

import ux.omni.vanillalib.api.gui.components.Widget;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class GridLayout implements Layout {
    private final List<ChildContainer> children = new ArrayList<>();
    private int x, y, width, height;
    private int rowSpacing = 0;
    private int columnSpacing = 0;

    public void setSpacing(int spacing) {
        this.rowSpacing = spacing;
        this.columnSpacing = spacing;
        arrangeElements();
    }

    public <T extends LayoutElement> T addChild(T child, int row, int column) {
        children.add(new ChildContainer(child, row, column));
        arrangeElements();
        return child;
    }

    @Override
    public void arrangeElements() {
        int maxRow = 0;
        int maxColumn = 0;

        for (ChildContainer child : children) {
            maxRow = Math.max(child.row, maxRow);
            maxColumn = Math.max(child.column, maxColumn);
        }

        int[] rowHeights = new int[maxRow + 1];
        int[] columnWidths = new int[maxColumn + 1];

        for (ChildContainer child : children) {
            rowHeights[child.row] = Math.max(rowHeights[child.row], child.element.getHeight());
            columnWidths[child.column] = Math.max(columnWidths[child.column], child.element.getWidth());
        }

        int[] rowY = new int[maxRow + 1];
        int[] columnX = new int[maxColumn + 1];

        int curY = y;
        for (int i = 0; i <= maxRow; i++) {
            rowY[i] = curY;
            curY += rowHeights[i] + rowSpacing;
        }

        int curX = x;
        for (int i = 0; i <= maxColumn; i++) {
            columnX[i] = curX;
            curX += columnWidths[i] + columnSpacing;
        }

        for (ChildContainer child : children) {
            child.element.setPosition(columnX[child.column], rowY[child.row]);
        }

        this.width = curX - x - columnSpacing;
        this.height = curY - y - rowSpacing;
    }

    @Override public void setX(int x) { this.x = x; arrangeElements(); }
    @Override public void setY(int y) { this.y = y; arrangeElements(); }
    @Override public int getX() { return x; }
    @Override public int getY() { return y; }
    @Override public int getWidth() { return width; }
    @Override public int getHeight() { return height; }

    @Override
    public void visitWidgets(Consumer<Widget> widgetVisitor) {
        for (ChildContainer child : children) child.element.visitWidgets(widgetVisitor);
    }

    private record ChildContainer(LayoutElement element, int row, int column) {}
}
