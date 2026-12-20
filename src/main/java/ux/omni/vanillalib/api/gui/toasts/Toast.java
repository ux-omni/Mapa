package ux.omni.vanillalib.api.gui.toasts;

import ux.omni.vanillalib.api.gui.GuiGraphics;

/**
 * Modern-style Toast interface.
 */
public interface Toast {
    Visibility render(GuiGraphics graphics, long timeSinceLastRender);

    enum Visibility {
        SHOW, HIDE
    }
}
