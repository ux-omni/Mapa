package ux.omni.vanillalib.api.input;

public interface InputWithModifiers {
    int input();
    int modifiers();

    // Modifier constants (as in GLFW/Minecraft)
    int SHIFT = 1;
    int CONTROL = 2;
    int ALT = 4;
    int SUPER = 8;
    int CAPS_LOCK = 16;
    int NUM_LOCK = 32;

    default boolean isShiftDown() { return (modifiers() & SHIFT) != 0; }
    default boolean isControlDown() { return (modifiers() & CONTROL) != 0; }
    default boolean isAltDown() { return (modifiers() & ALT) != 0; }
}
