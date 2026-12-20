package ux.omni.mapa.client.ui.screens.waypoint;

import net.minecraft.core.lang.I18n;
import ux.omni.mapa.client.MPClient;
import ux.omni.mapa.client.platform.NAPainter;
import ux.omni.mapa.client.ui.elements.UIElementIconButton;
import ux.omni.mapa.client.ui.elements.UIScaleInfo;
import ux.omni.mapa.client.ui.elements.UIScreen;
import ux.omni.mapa.client.ui.themes.UITheme;

import static ux.omni.mapa.client.texture.TextureProvider.ICON_BACK;
import static ux.omni.mapa.client.texture.TextureProvider.ICON_PLUS;

public class WaypointListScreen extends UIScreen {

    private WaypointListElement list;
    private UIElementIconButton createButton;
    private UIElementIconButton backButton;

    private int headerY;

    public WaypointListScreen(UIScreen parent) {
        super(parent);
        Waypoints.load();
    }

    @Override
    public void init(int width, int height) {
        super.init(width, height);

        int maxListWidth = 300;
        int listWidth = Math.min(width - 40, maxListWidth);
        int listX = (width - listWidth) / 2;

        int headerHeight = 20;
        int headerGap = 10;
        int listHeight = height - 140;

        int totalHeight = headerHeight + headerGap + listHeight;
        int contentTop = (height - totalHeight) / 2;

        headerY = contentTop;
        int listY = headerY + headerHeight + headerGap;

        backButton = new UIElementIconButton(1000, listX, headerY, 20, 20, ICON_BACK);
        backButton.setHandler(btn -> MPClient.get().getPlatform().screen.openNacScreen(parent));
        addButton(backButton);

        createButton = new UIElementIconButton(1001, listX + listWidth - 20, headerY, 20, 20, ICON_PLUS);
        createButton.setHandler(btn -> MPClient.get().getPlatform().screen.openNacScreen(new WaypointCreateScreen(this)));
        addButton(createButton);


        list = new WaypointListElement(listX, listY, listWidth, listHeight, 30);
        list.setHandler(new WaypointListElement.ClickHandler() {
            @Override
            public void onEdit(Waypoint wp) {
                MPClient.get().getPlatform().screen.openNacScreen(new WaypointCreateScreen(WaypointListScreen.this, wp));
            }

            @Override
            public void onDelete(Waypoint wp) {
                Waypoints.remove(wp);
            }
        });
    }

    @Override
    public void onClose() {
        Waypoints.save();
    }

    @Override
    public void render(int mouseX, int mouseY, float delta, UIScaleInfo scaleInfo) {
        NAPainter p = MPClient.get().getPlatform().painter;

        p.drawRect(0, 0, width, height, UITheme.PANEL_BG);


        p.drawCenteredString(I18n.getInstance().translateKey("mapa.ui.waypoints"), width / 2, headerY + 4, UITheme.TITLE_TEXT);

        list.render(mouseX, mouseY, scaleInfo);

        super.render(mouseX, mouseY, delta, scaleInfo);
    }

    @Override
    public void mouseScroll(int amount) {
        list.mouseScroll(amount);
    }

    @Override
    public void mouseDown(int mouseX, int mouseY, int button) {
        if (button != 0) return;
        list.mouseDown(mouseX, mouseY);
    }

    @Override
    public void mouseDrag(int mouseX, int mouseY, int button) {
        super.mouseDrag(mouseX, mouseY, button);
        if (button == 0) list.mouseMove(mouseX, mouseY);
    }

    @Override
    public void mouseUp(int mouseX, int mouseY, int button) {
        super.mouseUp(mouseX, mouseY, button);
        if (button == 0) list.mouseUp(mouseX, mouseY);
    }
}
