package ux.omni.vanillalib.api.input;

public enum InputType {
    NONE,
    MOUSE,
    KEYBOARD_ARROW,
    KEYBOARD_TAB;

    public boolean isMouse() { return this == MOUSE; }
    public boolean isKeyboard() { return this == KEYBOARD_ARROW || this == KEYBOARD_TAB; }
}
