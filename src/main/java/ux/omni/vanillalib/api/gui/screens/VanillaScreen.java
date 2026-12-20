package ux.omni.vanillalib.api.gui.screens;

import net.minecraft.client.gui.Screen;
import org.lwjgl.input.Keyboard;
import ux.omni.vanillalib.api.gui.Font;
import ux.omni.vanillalib.api.gui.GuiGraphics;
import ux.omni.vanillalib.api.gui.components.Widget;
import ux.omni.vanillalib.api.render.PoseStack;
import ux.omni.vanillalib.api.render.MultiBufferSource;
import ux.omni.vanillalib.api.input.KeyEvent;
import ux.omni.vanillalib.api.input.MouseButtonEvent;

import java.util.ArrayList;
import java.util.List;

public abstract class VanillaScreen extends Screen {
    protected final List<Widget> renderables = new ArrayList<>();
    protected Font font;

    protected VanillaScreen() {
        super(null);
        this.font = Font.get();
    }

    protected <T extends Widget> T addRenderableWidget(T widget) {
        renderables.add(widget);
        return widget;
    }

    // BTA Method Override
    @Override
    public void mouseClicked(int mouseX, int mouseY, int mouseButton) {
        int modifiers = getModifiers();
        MouseButtonEvent event = new MouseButtonEvent(mouseX, mouseY, mouseButton, modifiers);

        for (Widget widget : renderables) {
            if (widget.mouseClicked(event)) return;
        }
    }

    // BTA Method Override
    @Override
    public void keyPressed(char c, int key, int mouseX, int mouseY) {
        int modifiers = getModifiers();
        KeyEvent event = new KeyEvent(key, 0, modifiers);
        this.keyPressed(event);
    }

    // Modern Method for internal use and overrides
    public boolean keyPressed(KeyEvent event) {
        for (Widget widget : renderables) {
            if (widget.keyPressed(event)) return true;
        }
        return false;
    }

    private int getModifiers() {
        int mod = 0;
        if (Keyboard.isKeyDown(Keyboard.KEY_LSHIFT) || Keyboard.isKeyDown(Keyboard.KEY_RSHIFT)) mod |= 1;
        if (Keyboard.isKeyDown(Keyboard.KEY_LCONTROL) || Keyboard.isKeyDown(Keyboard.KEY_RCONTROL)) mod |= 2;
        if (Keyboard.isKeyDown(Keyboard.KEY_LMENU) || Keyboard.isKeyDown(Keyboard.KEY_RMENU)) mod |= 4;
        return mod;
    }

    @Override
    public final void render(int mouseX, int mouseY, float partialTicks) {
        PoseStack poseStack = new PoseStack();
        MultiBufferSource bufferSource = new MultiBufferSource();
        GuiGraphics graphics = new GuiGraphics(poseStack, bufferSource, this.font);

        this.renderBackground();
        this.render(graphics, mouseX, mouseY, partialTicks);

        for (Widget widget : renderables) {
            widget.render(graphics, mouseX, mouseY, partialTicks);
        }
        bufferSource.endBatch();
    }

    public abstract void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks);
}
