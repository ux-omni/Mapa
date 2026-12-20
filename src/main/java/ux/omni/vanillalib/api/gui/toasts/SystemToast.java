package ux.omni.vanillalib.api.gui.toasts;

import ux.omni.vanillalib.api.chat.Component;
import ux.omni.vanillalib.api.gui.GuiGraphics;

public class SystemToast implements Toast {
    private final Component title;
    private final Component message;

    public SystemToast(Component title, Component message) {
        this.title = title;
        this.message = message;
    }

    @Override
    public Visibility render(GuiGraphics graphics, long time) {
        // Draw background box
        graphics.fill(10, 10, 170, 42, 0x80000000);

        // Correct draw calls
        graphics.drawString(title.getString(), 14, 14, 0xFFFF00, true);
        graphics.drawString(message.getString(), 14, 26, 0xFFFFFF, true);

        return time < 5000 ? Visibility.SHOW : Visibility.HIDE;
    }
}
