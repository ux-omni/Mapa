package ux.omni.vanillalib.api.client;

public class GraphicsAPI {
    private static boolean particlesEnabled = true;
    private static boolean fogEnabled = true;
    private static float brightnessBoost = 0.0f; // 0.0 to 1.0

    public static void setParticlesEnabled(boolean enabled) { particlesEnabled = enabled; }
    public static boolean areParticlesEnabled() { return particlesEnabled; }

    public static void setFogEnabled(boolean enabled) { fogEnabled = enabled; }
    public static boolean isFogEnabled() { return fogEnabled; }

    public static void setBrightnessBoost(float boost) { brightnessBoost = boost; }
    public static float getBrightnessBoost() { return brightnessBoost; }
}
