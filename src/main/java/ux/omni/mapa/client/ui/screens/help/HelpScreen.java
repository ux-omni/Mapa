package ux.omni.mapa.client.ui.screens.help;

import net.minecraft.core.lang.I18n;
import ux.omni.mapa.client.MPClient;
import ux.omni.mapa.client.platform.NAPainter;
import ux.omni.mapa.client.ui.elements.UIElementIconButton;
import ux.omni.mapa.client.ui.elements.UIScaleInfo;
import ux.omni.mapa.client.ui.elements.UIScreen;
import ux.omni.mapa.client.ui.themes.UITheme;

import static ux.omni.mapa.client.texture.TextureProvider.ICON_BACK;

public class HelpScreen extends UIScreen {

    private final NAPainter painter = MPClient.get().getPlatform().painter;

    private int headerY;

    String[][] entries = {
		{"[Mouse Drag]", "mapa.help.drag_mouse_pan"},
		{"[Shift + Mouse Drag]", "mapa.help.drag_mouse_rotate"},
		{"[Left Click]", "mapa.help.left_click"},
		{"[Right Click]", "mapa.help.right_click"},
		{"[Mouse Wheel]", "mapa.help.mouse_wheel"},
		{"[Space]", "mapa.help.space"},
		{"[P]", "mapa.help.p_key"}
    };

    public HelpScreen(UIScreen parent) {
        super(parent);
    }

    @Override
    public void init(int width, int height) {
        super.init(width, height);

        int headerHeight = 20;
        int headerGap = 10;
        int contentHeight = entries.length * 18 + 40;

        int totalHeight = headerHeight + headerGap + contentHeight;
        int contentTop = (height - totalHeight) / 2;

        headerY = contentTop;

        UIElementIconButton closeButton = new UIElementIconButton(200, width / 2 - 100, headerY, 20, 20, ICON_BACK);
        closeButton.setHandler(btn -> MPClient.get().getPlatform().screen.openNacScreen(parent));
        addButton(closeButton);
    }

    @Override
    public void render(int mouseX, int mouseY, float delta, UIScaleInfo scaleInfo) {
        painter.drawRect(0, 0, width, height, UITheme.PANEL_BG);

        I18n i18n = I18n.getInstance();
        int centerX = width / 2;
        int y = headerY + 4;

        painter.drawCenteredString(i18n.translateKey("mapa.help.title"), centerX, y, UITheme.TITLE_TEXT);
        y += 30;

        int maxKeyWidth = 0;
        for (String[] e : entries) {
            int w = painter.getStringWidth(e[0]);
            if (w > maxKeyWidth) maxKeyWidth = w;
        }

        int gap = 12;

        for (String[] e : entries) {
            String key = e[0];
            String desc = i18n.translateKey(e[1]);

            int keyWidth = painter.getStringWidth(key);

            int keyRight = centerX - (gap / 2);
            int keyX = keyRight - keyWidth;

            int descX = centerX + (gap / 2);

            painter.drawString(key, keyX, y, 0xCCCCCC);
            painter.drawString(desc, descX, y, 0xCCCCCC);

            y += 18;
        }

        super.render(mouseX, mouseY, delta, scaleInfo);
    }
}
