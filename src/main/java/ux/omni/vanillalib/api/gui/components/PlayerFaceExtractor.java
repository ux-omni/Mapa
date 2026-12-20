package ux.omni.vanillalib.api.gui.components;

import ux.omni.vanillalib.api.gui.GuiGraphics;
import ux.omni.vanillalib.api.resources.Identifier;

public class PlayerFaceExtractor {
    public static void drawFace(GuiGraphics graphics, Identifier texture, int x, int y, int size, boolean hat) {
        // Draw head
        graphics.blit(texture, x, y, 8, 8, size, size, 8, 8, 64, 64);
        if (hat) {
            // Draw hat layer
            graphics.blit(texture, x, y, 40, 8, size, size, 8, 8, 64, 64);
        }
    }
}
