package ux.omni.vanillalib.api.util;

/**
 * Modern ARGB color utility.
 */
public class ARGB {
    public static int color(int a, int r, int g, int b) {
        return a << 24 | r << 16 | g << 8 | b;
    }

    public static int alpha(int color) { return color >> 24 & 255; }
    public static int red(int color) { return color >> 16 & 255; }
    public static int green(int color) { return color >> 8 & 255; }
    public static int blue(int color) { return color & 255; }

    public static int multiply(int color1, int color2) {
        if (color1 == -1) return color2;
        if (color2 == -1) return color1;
        int a = alpha(color1) * alpha(color2) / 255;
        int r = red(color1) * red(color2) / 255;
        int g = green(color1) * green(color2) / 255;
        int b = blue(color1) * blue(color2) / 255;
        return color(a, r, g, b);
    }

    public static int white(float alpha) {
        return color((int)(alpha * 255.0F), 255, 255, 255);
    }
}
