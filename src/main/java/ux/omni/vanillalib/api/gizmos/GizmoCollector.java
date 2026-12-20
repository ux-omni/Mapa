package ux.omni.vanillalib.api.gizmos;

import net.minecraft.core.util.phys.AABB;
import java.util.ArrayList;
import java.util.List;

public class GizmoCollector implements GizmoPrimitives {
    public final List<Line> lines = new ArrayList<>();
    public final List<Box> boxes = new ArrayList<>();
    public final List<Text> texts = new ArrayList<>();
    public final List<Point> points = new ArrayList<>();

    @Override
    public void addPoint(double x, double y, double z, int color, float size) {
        points.add(new Point(x, y, z, color, size));
    }

    @Override
    public void addLine(double x1, double y1, double z1, double x2, double y2, double z2, int color, float width) {
        lines.add(new Line(x1, y1, z1, x2, y2, z2, color, width));
    }

    @Override
    public void addBox(AABB box, int color) {
        boxes.add(new Box(box, color));
    }

    @Override
    public void addText(double x, double y, double z, String text, int color, float scale) {
        texts.add(new Text(x, y, z, text, color, scale));
    }

    public void clear() {
        lines.clear();
        boxes.clear();
        texts.clear();
        points.clear();
    }

    public record Line(double x1, double y1, double z1, double x2, double y2, double z2, int color, float width) {}
    public record Box(AABB box, int color) {}
    public record Text(double x, double y, double z, String text, int color, float scale) {}
    public record Point(double x, double y, double z, int color, float size) {}
}
