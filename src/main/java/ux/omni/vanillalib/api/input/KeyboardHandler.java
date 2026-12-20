package ux.omni.vanillalib.api.input;

import net.minecraft.client.Minecraft;
import org.lwjgl.input.Keyboard;

public class KeyboardHandler {
    private final Minecraft mc;

    public KeyboardHandler(Minecraft mc) {
        this.mc = mc;
    }

    public void onKeyEvent(int key, int scancode, int action, int modifiers) {
        KeyEvent event = new KeyEvent(key, scancode, modifiers);

        if (mc.currentScreen instanceof ux.omni.vanillalib.api.gui.screens.VanillaScreen screen) {
            screen.keyPressed(event);
        }
    }

    public void tick() {
        while (Keyboard.next()) {
            int key = Keyboard.getEventKey();
            boolean state = Keyboard.getEventKeyState();
            // In BTA we can trigger onKeyEvent here if needed
        }
    }
}
