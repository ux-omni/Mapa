package ux.omni.vanillalib.api.util;

/**
 * Lightweight 2D integer dimension structure from Sodium.
 */
public record Dim2i(int x, int y, int width, int height) {
    public int getCenterX() { return x + width / 2; }
    public int getCenterY() { return y + height / 2; }
    public boolean contains(double mx, double my) {
        return mx >= x && mx < x + width && my >= y && my < y + height;
    }
}
