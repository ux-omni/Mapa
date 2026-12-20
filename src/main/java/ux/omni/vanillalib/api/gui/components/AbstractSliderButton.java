package ux.omni.vanillalib.api.gui.components;

import ux.omni.vanillalib.api.chat.Component;
import ux.omni.vanillalib.api.gui.GuiGraphics;

public abstract class AbstractSliderButton extends AbstractWidget {
    protected double value;

    public AbstractSliderButton(int x, int y, int width, int height, Component message, double value) {
        super(x, y, width, height, message);
        this.value = value;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (active && visible && isMouseOver(mouseX, mouseY)) {
            this.setValueFromMouse(mouseX);
            return true;
        }
        return false;
    }

    private void setValueFromMouse(double mouseX) {
        this.value = (mouseX - (this.x + 4)) / (double)(this.width - 8);
        if (this.value < 0) this.value = 0;
        if (this.value > 1) this.value = 1;
        this.applyValue();
        this.updateMessage();
    }

    protected abstract void updateMessage();
    protected abstract void applyValue();

    @Override
    public void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
        // Draw track
        graphics.fill(x, y, x + width, y + height, 0xFF000000);

        // Draw thumb
        int thumbX = x + (int)(value * (width - 8));
        graphics.fill(thumbX, y, thumbX + 8, y + height, 0xFFFFFFFF);

        graphics.drawCenteredString(message.getString(), (float)x + (float)width / 2, (float)y + (float)(height - 8) / 2, 0xFFFFFF);
    }
}
