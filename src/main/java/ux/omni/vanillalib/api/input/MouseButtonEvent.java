package ux.omni.vanillalib.api.input;

public record MouseButtonEvent(double x, double y, int button, int modifiers) implements InputWithModifiers {
    @Override
    public int input() {
        return button;
    }
}
