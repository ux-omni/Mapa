package ux.omni.vanillalib.api.gui.components;

import ux.omni.vanillalib.api.chat.Component;
import ux.omni.vanillalib.api.gui.GuiGraphics;

public class Button extends AbstractWidget {
    protected final OnPress onPress;

    protected Button(int x, int y, int width, int height, Component message, OnPress onPress) {
        super(x, y, width, height, message);
        this.onPress = onPress;
    }

    public static Builder builder(Component message, OnPress onPress) {
        return new Builder(message, onPress);
    }

    @Override
    public void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
        // Отрисовка фона кнопки
        graphics.fill(x, y, x + width, y + height, active ? 0xFF707070 : 0xFF303030);

        // Отрисовка текста по центру
        graphics.drawCenteredSystemString(message.getString(), (float)x + (float)width / 2, (float)y + (float)(height - 8) / 2, active ? 0xFFFFFF : 0xA0A0A0);
    }

    public interface OnPress {
        void onPress(Button button);
    }

    public static class Builder {
        private final Component message;
        private final OnPress onPress;
        private int x, y, width = 150, height = 20;

        public Builder(Component message, OnPress onPress) {
            this.message = message;
            this.onPress = onPress;
        }

        public Builder pos(int x, int y) { this.x = x; this.y = y; return this; }
        public Builder size(int width, int height) { this.width = width; this.height = height; return this; }

        public Button build() {
            return new Button(x, y, width, height, message, onPress);
        }
    }
}
