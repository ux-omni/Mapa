package ux.omni.vanillalib.api.gizmos;

import org.joml.Vector3d;
import java.util.ArrayList;
import java.util.List;

/**
 * Port of Minecraft 26_2 DrawableGizmoPrimitives for BTA.
 */
public class DrawableGizmoPrimitives implements GizmoPrimitives {
    private final Group opaque = new Group(true);
    private final Group translucent = new Group(false);
    private boolean isEmpty = true;

    private Group getGroup(int color) {
        int alpha = (color >> 24) & 0xFF;
        return alpha < 255 ? this.translucent : this.opaque;
    }

    @Override
    public void addPoint(double x, double y, double z, int color, float size) {
        this.getGroup(color).points.add(new Point(x, y, z, color, size));
        this.isEmpty = false;
    }

    @Override
    public void addLine(double x1, double y1, double z1, double x2, double y2, double z2, int color, float width) {
        this.getGroup(color).lines.add(new Line(x1, y1, z1, x2, y2, z2, color, width));
        this.isEmpty = false;
    }

    @Override
    public void addBox(net.minecraft.core.util.phys.AABB box, int color) {
        this.getGroup(color).boxes.add(new Box(box, color));
        this.isEmpty = false;
    }

    @Override
    public void addText(double x, double y, double z, String text, int color, float scale) {
        this.getGroup(color).texts.add(new Text(x, y, z, text, color, scale));
        this.isEmpty = false;
    }

    public Group getOpaque() { return opaque; }
    public Group getTranslucent() { return translucent; }
    public boolean isEmpty() { return isEmpty; }

    public void clear() {
        opaque.clear();
        translucent.clear();
        isEmpty = true;
    }

    public static class Group {
        public final boolean opaque;
        public final List<Line> lines = new ArrayList<>();
        public final List<Box> boxes = new ArrayList<>();
        public final List<Text> texts = new ArrayList<>();
        public final List<Point> points = new ArrayList<>();

        public Group(boolean opaque) { this.opaque = opaque; }
        public void clear() {
            lines.clear();
            boxes.clear();
            texts.clear();
            points.clear();
        }
    }

    public static record Line(double x1, double y1, double z1, double x2, double y2, double z2, int color, float width) {}
    public static record Box(net.minecraft.core.util.phys.AABB box, int color) {}
    public static record Text(double x, double y, double z, String text, int color, float scale) {}
    public static record Point(double x, double y, double z, int color, float size) {}
}
