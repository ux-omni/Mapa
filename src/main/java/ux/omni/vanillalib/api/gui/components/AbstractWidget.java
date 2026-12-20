package ux.omni.vanillalib.api.gui.components;

import ux.omni.vanillalib.api.chat.Component;
import ux.omni.vanillalib.api.gui.GuiGraphics;

/**
 * Modern AbstractWidget base from Minecraft 1.20.5+ / 26_2
 */
public abstract class AbstractWidget implements Renderable {
    protected int x, y, width, height;
    protected Component message;
    protected boolean visible = true;
    protected boolean active = true;
    protected boolean focused = false;
    protected float alpha = 1.0F;

    public AbstractWidget(int x, int y, int width, int height, Component message) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.message = message;
    }

    public abstract void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick);

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        if (this.visible) {
            this.renderWidget(graphics, mouseX, mouseY, partialTick);
        }
    }

    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (this.active && this.visible) {
            if (this.isMouseOver(mouseX, mouseY)) {
                this.onClick(mouseX, mouseY);
                return true;
            }
        }
        return false;
    }

    protected void onClick(double mouseX, double mouseY) {}

    public boolean isMouseOver(double mouseX, double mouseY) {
        return this.visible && mouseX >= (double)this.x && mouseY >= (double)this.y && mouseX < (double)(this.x + this.width) && mouseY < (double)(this.y + this.height);
    }

    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        return false;
    }

    public boolean charTyped(char codePoint, int modifiers) {
        return false;
    }

    public void setFocused(boolean focused) { this.focused = focused; }
    public boolean isFocused() { return focused; }

    public void setX(int x) { this.x = x; }
    public void setY(int y) { this.y = y; }
    public int getX() { return x; }
    public int getY() { return y; }
    public int getWidth() { return width; }
    public int getHeight() { return height; }
}
