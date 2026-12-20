package ux.omni.vanillalib.api.util;

/**
 * High-performance color mixing from Sodium.
 */
public class ColorMixer {
    public static int mul(int color1, int color2) {
        int a1 = (color1 >> 24) & 0xFF;
        int r1 = (color1 >> 16) & 0xFF;
        int g1 = (color1 >> 8) & 0xFF;
        int b1 = color1 & 0xFF;

        int a2 = (color2 >> 24) & 0xFF;
        int r2 = (color2 >> 16) & 0xFF;
        int g2 = (color2 >> 8) & 0xFF;
        int b2 = color2 & 0xFF;

        return ((a1 * a2 / 255) << 24) |
               ((r1 * r2 / 255) << 16) |
               ((g1 * g2 / 255) << 8) |
               (b1 * b2 / 255);
    }
}
