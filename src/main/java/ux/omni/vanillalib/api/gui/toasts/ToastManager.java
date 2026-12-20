package ux.omni.vanillalib.api.gui.toasts;

import ux.omni.vanillalib.api.gui.GuiGraphics;
import java.util.ArrayList;
import java.util.List;

public class ToastManager {
    private final List<ToastInstance> activeToasts = new ArrayList<>();

    public void add(Toast toast) {
        activeToasts.add(new ToastInstance(toast));
    }

    public void render(GuiGraphics graphics) {
        long now = System.currentTimeMillis();
        activeToasts.removeIf(instance -> {
            Toast.Visibility visibility = instance.toast.render(graphics, now - instance.startTime);
            return visibility == Toast.Visibility.HIDE;
        });
    }

    private static class ToastInstance {
        final Toast toast;
        final long startTime;

        ToastInstance(Toast toast) {
            this.toast = toast;
            this.startTime = System.currentTimeMillis();
        }
    }
}
