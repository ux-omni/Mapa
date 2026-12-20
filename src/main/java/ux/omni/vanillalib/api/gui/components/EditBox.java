package ux.omni.vanillalib.api.gui.components;

import net.minecraft.client.Minecraft;
import net.minecraft.client.render.font.FontRenderer;
import net.minecraft.core.util.helper.MathHelper;
import ux.omni.vanillalib.api.chat.Component;
import ux.omni.vanillalib.api.gui.GuiGraphics;
import ux.omni.vanillalib.api.input.KeyEvent;

import java.util.function.Consumer;

public class EditBox extends AbstractWidget {
    private final FontRenderer font;
    private String value = "";
    private int maxLength = 32;
    private boolean bordered = true;
    private boolean isEditable = true;
    private int displayPos;
    private int cursorPos;
    private int highlightPos;
    private int textColor = 0xFFE0E0E0;
    private int textColorUneditable = 0xFF707070;
    private Consumer<String> responder;

    public EditBox(int x, int y, int width, int height, Component narration) {
        super(x, y, width, height, narration);
        this.font = Minecraft.getMinecraft().font;
    }

    public void setResponder(Consumer<String> responder) {
        this.responder = responder;
    }

    public void setValue(String value) {
        if (value.length() > this.maxLength) {
            this.value = value.substring(0, this.maxLength);
        } else {
            this.value = value;
        }

        this.setCursorPosition(this.value.length());
        this.setHighlightPos(this.cursorPos);
        this.onValueChange(this.value);
    }

    public String getValue() {
        return this.value;
    }

    public void insertText(String input) {
        int start = Math.min(this.cursorPos, this.highlightPos);
        int end = Math.max(this.cursorPos, this.highlightPos);
        int maxInsert = this.maxLength - this.value.length() + (end - start);

        if (maxInsert > 0) {
            String filtered = input.replaceAll("\r", "");
            if (filtered.length() > maxInsert) {
                filtered = filtered.substring(0, maxInsert);
            }

            this.value = new StringBuilder(this.value).replace(start, end, filtered).toString();
            this.setCursorPosition(start + filtered.length());
            this.setHighlightPos(this.cursorPos);
            this.onValueChange(this.value);
        }
    }

    private void onValueChange(String value) {
        if (this.responder != null) {
            this.responder.accept(value);
        }
    }

    public void deleteChars(int dir) {
        if (!this.value.isEmpty()) {
            if (this.highlightPos != this.cursorPos) {
                this.insertText("");
            } else {
                int target = MathHelper.clamp(this.cursorPos + dir, 0, this.value.length());
                int start = Math.min(target, this.cursorPos);
                int end = Math.max(target, this.cursorPos);
                if (start != end) {
                    this.value = new StringBuilder(this.value).delete(start, end).toString();
                    this.setCursorPosition(start);
                    this.setHighlightPos(this.cursorPos);
                    this.onValueChange(this.value);
                }
            }
        }
    }

    public void setCursorPosition(int pos) {
        this.cursorPos = MathHelper.clamp(pos, 0, this.value.length());
        this.scrollTo(this.cursorPos);
    }

    public void setHighlightPos(int pos) {
        this.highlightPos = MathHelper.clamp(pos, 0, this.value.length());
        this.scrollTo(this.highlightPos);
    }

    private void scrollTo(int pos) {
        if (this.font != null) {
            int innerWidth = this.bordered ? this.width - 8 : this.width;

            // Logic to adjust displayPos so cursorPos is always visible
            while (font.stringWidthDouble(value.substring(displayPos, Math.min(pos, value.length()))) > innerWidth) {
                displayPos++;
            }
            while (pos < displayPos) {
                displayPos--;
            }
            displayPos = MathHelper.clamp(displayPos, 0, value.length());
        }
    }

    @Override
    public void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        if (this.bordered) {
            graphics.fill(x - 1, y - 1, x + width + 1, y + height + 1, focused ? 0xFFFFFFFF : 0xFFA0A0A0);
            graphics.fill(x, y, x + width, y + height, 0xFF000000);
        }

        int color = isEditable ? textColor : textColorUneditable;
        String displayed = value.substring(displayPos);

        // Render text
        font.render(displayed, x + (bordered ? 4 : 0), y + (height - 8) / 2).call();

        if (focused) {
            boolean showCursor = (System.currentTimeMillis() / 500) % 2 == 0;
            if (showCursor) {
                int cursorX = x + (bordered ? 4 : 0) + (int)font.stringWidthDouble(value.substring(displayPos, cursorPos));
                graphics.fill(cursorX, y + 2, cursorX + 1, y + height - 2, 0xFFFFFFFF);
            }

            if (highlightPos != cursorPos) {
                int hStart = Math.min(cursorPos, highlightPos);
                int hEnd = Math.max(cursorPos, highlightPos);
                int xStart = x + (bordered ? 4 : 0) + (int)font.stringWidthDouble(value.substring(displayPos, hStart));
                int xEnd = x + (bordered ? 4 : 0) + (int)font.stringWidthDouble(value.substring(displayPos, hEnd));
                graphics.fill(xStart, y + 2, xEnd, y + height - 2, 0x700000FF);
            }
        }
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        KeyEvent event = new KeyEvent(keyCode, scanCode, modifiers);
        if (!this.active || !this.focused) return false;

        switch (keyCode) {
            case 259: // Backspace (LWJGL KEY_BACK)
                if (isEditable) deleteChars(-1);
                return true;
            case 261: // Delete (LWJGL KEY_DELETE)
                if (isEditable) deleteChars(1);
                return true;
            case 203: // Left
                setCursorPosition(cursorPos - 1);
                if (!event.isShiftDown()) setHighlightPos(cursorPos);
                return true;
            case 205: // Right
                setCursorPosition(cursorPos + 1);
                if (!event.isShiftDown()) setHighlightPos(cursorPos);
                return true;
            default:
                return false;
        }
    }

    @Override
    public boolean charTyped(char codePoint, int modifiers) {
        if (!this.active || !this.focused || !this.isEditable) return false;
        if (codePoint >= ' ') {
            insertText(String.valueOf(codePoint));
            return true;
        }
        return false;
    }

    public void setMaxLength(int length) {
        this.maxLength = length;
    }

    public void setBordered(boolean bordered) {
        this.bordered = bordered;
    }
}
