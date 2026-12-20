package ux.omni.vanillalib.api.gui.components;

import ux.omni.vanillalib.api.chat.Component;
import ux.omni.vanillalib.api.gui.GuiGraphics;

public class Checkbox extends AbstractWidget {
    private boolean selected;
    private final OnValueChange onValueChange;

    private Checkbox(int x, int y, int width, int height, Component message, boolean selected, OnValueChange onValueChange) {
        super(x, y, width, height, message);
        this.selected = selected;
        this.onValueChange = onValueChange;
    }

    public static Builder builder(Component message) {
        return new Builder(message);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (active && visible && isMouseOver(mouseX, mouseY)) {
            this.selected = !this.selected;
            this.onValueChange.onValueChange(this, this.selected);
            return true;
        }
        return false;
    }

    @Override
    public void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
        int boxSize = 20;
        // Draw box
        graphics.fill(x, y, x + boxSize, y + boxSize, 0xFFFFFFFF);
        graphics.fill(x + 1, y + 1, x + boxSize - 1, y + boxSize - 1, 0xFF000000);

        if (selected) {
            // Draw checkmark
            graphics.fill(x + 4, y + 4, x + boxSize - 4, y + boxSize - 4, 0xFFFFFFFF);
        }

        graphics.drawString(message.getString(), (float)x + boxSize + 4, (float)y + (float)(boxSize - 8) / 2, 0xFFFFFF, true);
    }

    public boolean selected() { return selected; }

    public interface OnValueChange {
        void onValueChange(Checkbox checkbox, boolean value);
    }

    public static class Builder {
        private final Component message;
        private int x, y, width = 150, height = 20;
        private boolean selected = false;
        private OnValueChange onValueChange = (cb, v) -> {};

        public Builder(Component message) { this.message = message; }
        public Builder pos(int x, int y) { this.x = x; this.y = y; return this; }
        public Builder selected(boolean selected) { this.selected = selected; return this; }
        public Builder onValueChange(OnValueChange onValueChange) { this.onValueChange = onValueChange; return this; }

        public Checkbox build() {
            return new Checkbox(x, y, width, height, message, selected, onValueChange);
        }
    }
}
