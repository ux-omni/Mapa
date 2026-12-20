package ux.omni.mapa.client.ui.screens.waypoint;

import net.minecraft.core.lang.I18n;
import ux.omni.mapa.client.MPClient;
import ux.omni.mapa.client.platform.ClientWorldAccess;
import ux.omni.mapa.client.platform.NAPainter;
import ux.omni.mapa.client.ui.elements.*;
import ux.omni.mapa.client.ui.layout.UIHorizontalLayout;
import ux.omni.mapa.client.ui.layout.UILayout;
import ux.omni.mapa.client.ui.layout.UIVerticalLayout;
import ux.omni.mapa.client.ui.themes.UITheme;
import ux.omni.mapa.core.data.MPEntity;
import org.lwjgl.input.Keyboard;

import static ux.omni.mapa.client.texture.TextureProvider.*;

public class WaypointCreateScreen extends UIScreen {

    private final boolean editMode;
    private final Waypoint editing;

    private UIElementTextField nameField;
    private UIElementTextField xField;
    private UIElementTextField yField;
    private UIElementTextField zField;

    private UIElementSlider rSlider;
    private UIElementSlider gSlider;
    private UIElementSlider bSlider;

    private UIElementButton actionButton;
    private UIElementIconButton prevIconBtn;
    private UIElementIconButton nextIconBtn;

    private int previewColor = 0xFFFFFF;
    private int iconIndex = 1;

    private static final java.util.Random RANDOM = new java.util.Random();
    private static final int[] VIBRANT_COLORS = {
        0xE6194B, 0x3CB44B, 0xFFE119, 0x4363D8, 0xF58231, 0x911EB4, 0x42D4F4, 0xF032E6,
        0xBFEF45, 0xFABED4, 0x469990, 0xDCBEFF, 0x9A6324, 0xFFD8B1, 0x008080, 0xE6BEFF
    };

    public static int getRandomDistinctColor() {
        return VIBRANT_COLORS[RANDOM.nextInt(VIBRANT_COLORS.length)];
    }

    private static final int[] ICONS_PER_ROW = {11, 15, 11, 15, 12, 4, 11, 9};
    private static final int TOTAL_ICONS = 11 + 15 + 11 + 15 + 12 + 4 + 11 + 9;

    int x = 0;
    int z = 0;
    int y = 0;

    public WaypointCreateScreen(UIScreen parent) {
        super(parent);
        this.editMode = false;
        this.editing = null;
        MPEntity player = ClientWorldAccess.get().getPlayer();
        if (player != null) {
            this.x = (int) player.x;
            this.y = (int) player.y;
            this.z = (int) player.z;
        } else {
            this.x = 0;
            this.y = 64;
            this.z = 0;
        }
        this.previewColor = getRandomDistinctColor();
        this.iconIndex = 1;
    }

    public WaypointCreateScreen(UIScreen parent, int x, int z) {
        super(parent);
        this.editMode = false;
        this.editing = null;
        this.x = x;
        this.y = 64;
        this.z = z;
        this.previewColor = getRandomDistinctColor();
        this.iconIndex = 1;
    }

    public WaypointCreateScreen(UIScreen parent, Waypoint waypoint) {
        super(parent);
        this.editMode = true;
        this.editing = waypoint;
        this.previewColor = waypoint.color;
        this.iconIndex = waypoint.iconIndex;
    }

    @Override
    public void init(int width, int height) {
        super.init(width, height);

        I18n i18n = I18n.getInstance();
        int panelW = 260;
        int panelH = 220;
        int px = (width - panelW) / 2;
        int py = (height - panelH) / 2;

        nameField = new UIElementTextField(px + 20, py + 40, 220, 20, editMode ? editing.name : "");
        nameField.setMaxLength(24);
        nameField.setFocused(true);
        addTextField(nameField);

        int labelY = py + 68;
        int fieldY = labelY + 22;

        UILayout coordsLayout = new UIHorizontalLayout(px + 20, fieldY, 20, false);

        xField = new UIElementTextField(coordsLayout, 60, 20, editMode ? Integer.toString(editing.x) : Integer.toString(x));
        yField = new UIElementTextField(coordsLayout, 60, 20, editMode ? Integer.toString(editing.y) : Integer.toString(y));
        zField = new UIElementTextField(coordsLayout, 60, 20, editMode ? Integer.toString(editing.z) : Integer.toString(z));

        xField.setMaxLength(8);
        yField.setMaxLength(8);
        zField.setMaxLength(8);

        addTextField(xField);
        addTextField(yField);
        addTextField(zField);

        UILayout vertical = new UIVerticalLayout(px + 130, py + 110, 4);

        int red = (previewColor >> 16) & 0xFF;
        int green = (previewColor >> 8) & 0xFF;
        int blue = previewColor & 0xFF;

        rSlider = new UIElementSlider(4001, vertical, 220, 20, red, "R");
        rSlider.setRange(0, 255);
        rSlider.setStep(1);
        addSlider(rSlider);

        gSlider = new UIElementSlider(4002, vertical, 220, 20, green, "G");
        gSlider.setRange(0, 255);
        gSlider.setStep(1);
        addSlider(gSlider);

        bSlider = new UIElementSlider(4003, vertical, 220, 20, blue, "B");
        bSlider.setRange(0, 255);
        bSlider.setStep(1);
        addSlider(bSlider);


        UIElementIconButton back = new UIElementIconButton(3000, px + 20, py + panelH - 30, 20, 20, ICON_BACK);
        back.setTooltip(i18n.translateKey("mapa.ui.back"));
        back.setHandler(btn -> MPClient.get().getPlatform().screen.openNacScreen(parent));
        addButton(back);


        prevIconBtn = new UIElementIconButton(3003, width / 2 - 45, py + panelH - 30, 20, 20, ICON_BACK);
        prevIconBtn.setHandler(btn -> {
            iconIndex = (iconIndex - 1 + TOTAL_ICONS) % TOTAL_ICONS;
        });
        addButton(prevIconBtn);


        nextIconBtn = new UIElementIconButton(3004, width / 2 + 25, py + panelH - 30, 20, 20, ICON_FORWARD);
        nextIconBtn.setHandler(btn -> {
            iconIndex = (iconIndex + 1) % TOTAL_ICONS;
        });
        addButton(nextIconBtn);

        UIElementIconButton confirm = new UIElementIconButton(3001, px + panelW - 40, py + panelH - 30, 20, 20, ICON_CHECK);
        confirm.setTooltip(i18n.translateKey(editMode ? "mapa.ui.save" : "mapa.ui.create"));
        confirm.active = false;
        confirm.setHandler(btn -> handleAction());
        addButton(confirm);

        this.actionButton = confirm;
    }

    @Override
    public void tick() {
        super.tick();
        updateActionButtonState();

        int r = (int) rSlider.getValue();
        int g = (int) gSlider.getValue();
        int b = (int) bSlider.getValue();
        previewColor = (r << 16) | (g << 8) | b;
    }

    private void updateActionButtonState() {
        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            actionButton.active = false;
            return;
        }
        actionButton.active = true;
    }

    @Override
    public void render(int mouseX, int mouseY, float delta, UIScaleInfo scaleInfo) {
        NAPainter p = MPClient.get().getPlatform().painter;

        p.drawRect(0, 0, width, height, UITheme.PANEL_BG);

        int panelW = 260;
        int panelH = 220;
        int px = (width - panelW) / 2;
        int py = (height - panelH) / 2;

        I18n i18n = I18n.getInstance();
        p.drawCenteredString(i18n.translateKey(editMode ? "mapa.ui.waypoint.edit" : "mapa.ui.waypoint.create"), width / 2, py + 10, UITheme.TITLE_TEXT);
        p.drawString(i18n.translateKey("mapa.ui.name"), px + 20, py + 28, UITheme.LABEL_TEXT, false);
        p.drawString("X", px + 20, py + 68, UITheme.LABEL_TEXT, false);
        p.drawString("Y", px + 100, py + 68, UITheme.LABEL_TEXT, false);
        p.drawString("Z", px + 180, py + 68, UITheme.LABEL_TEXT, false);

        int argb = 0xFF000000 | previewColor;


        int[] pos = getIconPosition(iconIndex);
        p.drawMapIcon(pos[0], pos[1], width / 2f - 10, py + panelH - 30, 20, argb);

        super.render(mouseX, mouseY, delta, scaleInfo);
    }

    private int[] getIconPosition(int linearIndex) {
        int current = linearIndex;
        for (int r = 0; r < ICONS_PER_ROW.length; r++) {
            if (current < ICONS_PER_ROW[r]) {
                return new int[]{current, r};
            }
            current -= ICONS_PER_ROW[r];
        }
        return new int[]{0, 0};
    }

    @Override
    public void keyPressed(char character, int keyCode) {
        super.keyPressed(character, keyCode);
        if (keyCode == Keyboard.KEY_TAB) {
            handleTab();
            return;
        }
        if (character == '\r' && actionButton.active) {
            handleAction();
        }
    }

    @Override
    public void handleTab() {
        if (nameField.focused) { nameField.setFocused(false); xField.setFocused(true); }
        else if (xField.focused) { xField.setFocused(false); yField.setFocused(true); }
        else if (yField.focused) { yField.setFocused(false); zField.setFocused(true); }
        else if (zField.focused) { zField.setFocused(false); nameField.setFocused(true); }
    }

    private void handleAction() {
        String name = nameField.getText().trim();
        if (name.isEmpty()) return;

        int x, y, z;
        try {
            x = Integer.parseInt(xField.getText().trim());
            y = Integer.parseInt(yField.getText().trim());
            z = Integer.parseInt(zField.getText().trim());
        } catch (NumberFormatException e) {
            return;
        }

        Waypoint wp = new Waypoint(name, x, y, z);
        wp.color = previewColor;
        wp.iconIndex = iconIndex;

        if (editMode) Waypoints.update(editing, wp);
        else Waypoints.add(wp);

        MPClient.get().getPlatform().screen.openNacScreen(parent);
    }

    @Override
    public void onSliderChanged(UIElementSlider slider) {
        if (slider.id == 4001 || slider.id == 4002 || slider.id == 4003) {
            int r = (int) rSlider.getValue();
            int g = (int) gSlider.getValue();
            int b = (int) bSlider.getValue();
            previewColor = (r << 16) | (g << 8) | b;
        }
    }
}
