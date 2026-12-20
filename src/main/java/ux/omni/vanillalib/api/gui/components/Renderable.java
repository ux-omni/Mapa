package ux.omni.vanillalib.api.gui.components;

import ux.omni.vanillalib.api.gui.GuiGraphics;

public interface Renderable {
    void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick);
}
