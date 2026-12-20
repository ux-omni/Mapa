package ux.omni.vanillalib.api.gizmos;

import net.minecraft.core.util.phys.AABB;

public class Gizmos {
    private static final DrawableGizmoPrimitives COLLECTOR = new DrawableGizmoPrimitives();

    public static void line(double x1, double y1, double z1, double x2, double y2, double z2, int color) {
        COLLECTOR.addLine(x1, y1, z1, x2, y2, z2, color, 1.0f);
    }

    public static void box(AABB box, int color) {
        COLLECTOR.addBox(box, color);
    }

    public static void text(double x, double y, double z, String text, int color) {
        COLLECTOR.addText(x, y, z, text, color, 1.0f);
    }

    public static DrawableGizmoPrimitives getCollector() {
        return COLLECTOR;
    }
}
