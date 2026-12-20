package ux.omni.vanillalib.api.gizmos;

import net.minecraft.core.util.phys.AABB;

/**
 * Modern-style primitives collector.
 */
public interface GizmoPrimitives {
    void addPoint(double x, double y, double z, int color, float size);
    void addLine(double x1, double y1, double z1, double x2, double y2, double z2, int color, float width);
    void addBox(AABB box, int color);
    void addText(double x, double y, double z, String text, int color, float scale);
}
