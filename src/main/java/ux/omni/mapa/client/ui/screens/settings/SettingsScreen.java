package ux.omni.mapa.client.ui.screens.settings;

import net.minecraft.core.lang.I18n;
import ux.omni.mapa.client.MPClient;
import ux.omni.mapa.client.platform.NAPainter;
import ux.omni.mapa.client.ui.elements.*;
import ux.omni.mapa.client.ui.layout.UILayout;
import ux.omni.mapa.client.ui.layout.UIVerticalLayout;
import ux.omni.mapa.client.ui.screens.generate.GenerateScreen;
import ux.omni.mapa.client.ui.screens.map.MapConfig;
import ux.omni.mapa.client.ui.themes.UITheme;

import static ux.omni.mapa.client.texture.TextureProvider.ICON_BACK;

public class SettingsScreen extends UIScreen {

    private int headerY;

    private enum Tab {
        GENERAL,
        ATLAS,
        MINIMAP
    }

    private Tab activeTab = Tab.GENERAL;

    public SettingsScreen(UIScreen parent) {
        super(parent);
    }

    private UIElementButton generalTab;
    private UIElementButton worldMapTab;
    private UIElementButton minimapTab;


    @Override
    public void init(int width, int height) {
        super.init(width, height);

        int headerHeight = 20;
        int headerGap = 10;
        int listHeight = height - 140;

        int totalHeight = headerHeight + headerGap + listHeight;
        int contentTop = (height - totalHeight) / 2;

        headerY = contentTop;

        UIElementIconButton closeButton =
                new UIElementIconButton(101, width / 2 - 100, headerY, 20, 20, ICON_BACK);
        closeButton.setHandler(btn -> {
            MPClient.get().getPlatform().screen.openNacScreen(parent);
        });
        addButton(closeButton);

        int tabY = headerY + headerHeight + 5;

        int tabButtonWidth = 80;
        int tabButtonHeight = 20;
        int tabSpacing = 10;

        int tabWidth = (tabButtonWidth * 3) + (tabSpacing * 2);

        int tabX = (width - tabWidth) / 2;

        I18n i18n = I18n.getInstance();

        generalTab = new UIElementButton(201, tabX, tabY, tabButtonWidth, tabButtonHeight, i18n.translateKey("mapa.ui.settings.tab.general"));
        generalTab.setHandler(btn -> switchTab(Tab.GENERAL));
        addButton(generalTab);

        worldMapTab = new UIElementButton(202, tabX + tabButtonWidth + tabSpacing, tabY, tabButtonWidth, tabButtonHeight, i18n.translateKey("mapa.ui.settings.tab.map"));
        worldMapTab.setHandler(btn -> switchTab(Tab.ATLAS));
        addButton(worldMapTab);

        minimapTab = new UIElementButton(203, tabX + (tabButtonWidth + tabSpacing) * 2, tabY, tabButtonWidth, tabButtonHeight, i18n.translateKey("mapa.ui.settings.tab.minimap"));
        minimapTab.setHandler(btn -> switchTab(Tab.MINIMAP));
        addButton(minimapTab);

        updateTabActiveStates();


        rebuildContent();
    }

    @Override
    public void onClose() {
        Settings.save();
    }

    private void switchTab(Tab tab) {
        this.activeTab = tab;
        updateTabActiveStates();
        rebuildContent();
    }

    private void updateTabActiveStates() {
        generalTab.active = !(activeTab == Tab.GENERAL);
        worldMapTab.active = !(activeTab == Tab.ATLAS);
        minimapTab.active = !(activeTab == Tab.MINIMAP);
    }

    private void rebuildContent() {
        buttons.removeIf(b -> b.id >= 300);
        sliders.removeIf(s -> s.id >= 300);

        int listTop = headerY + 50;
        UILayout layout = new UIVerticalLayout(width / 2, listTop, 5);

        switch (activeTab) {
            case GENERAL:
                buildGeneralSettings(layout);
                break;

            case ATLAS:
                buildAtlasSettings(layout);
                break;

            case MINIMAP:
                buildMinimapSettings(layout);
                break;
        }
    }

    private void buildGeneralSettings(UILayout layout) {
        I18n i18n = I18n.getInstance();
        UIElementOptionButton debugButton =
                new UIElementOptionButton(SettingsOption.DEBUG_INFO, layout, 150, 20);
        debugButton.setHandler(btn -> debugButton.cycle());
        debugButton.id = 300;
        addButton(debugButton);

        UIElementOptionButton deathWpButton =
                new UIElementOptionButton(SettingsOption.DEATH_WAYPOINT, layout, 150, 20);
        deathWpButton.setHandler(btn -> deathWpButton.cycle());
        deathWpButton.id = 301;
        addButton(deathWpButton);

        UIElementOptionButton playerNamesButton =
                new UIElementOptionButton(SettingsOption.SHOW_PLAYER_NAMES, layout, 150, 20);
        playerNamesButton.setHandler(btn -> playerNamesButton.cycle());
        playerNamesButton.id = 3017;
        addButton(playerNamesButton);

        UIElementButton existingButton =
                new UIElementButton(302, layout, 150, 20, i18n.translateKey("mapa.ui.generation"), true);
        existingButton.setHandler(btn ->
                MPClient.get().getPlatform().screen.openNacScreen(new GenerateScreen(this)));
        addButton(existingButton);
    }

    private void buildAtlasSettings(UILayout layout) {
        I18n i18n = I18n.getInstance();
        UIElementSlider zoomSlider =
                new UIElementSlider(303, layout, 150, 20, Settings.defaultZoom, i18n.translateKey("mapa.ui.settings.zoom.default"));
        zoomSlider.setRange(MapConfig.MIN_ZOOM, MapConfig.MAX_ZOOM);
        zoomSlider.setStep(0.005f);
        addSlider(zoomSlider);

        UIElementSlider waypointScale =
                new UIElementSlider(3011, layout, 150, 20, Settings.waypointScale, i18n.translateKey("mapa.ui.settings.scale.waypoint"));
        waypointScale.setRange(0.2f, 2.0f);
        waypointScale.setStep(0.05f);
        addSlider(waypointScale);

        UIElementSlider playerScale =
                new UIElementSlider(3012, layout, 150, 20, Settings.playerScale, i18n.translateKey("mapa.ui.settings.scale.player"));
        playerScale.setRange(0.2f, 2.0f);
        playerScale.setStep(0.05f);
        addSlider(playerScale);

        UIElementOptionButton wpLabelsButton =
                new UIElementOptionButton(SettingsOption.SHOW_WAYPOINT_LABELS, layout, 150, 20);
        wpLabelsButton.setHandler(btn -> wpLabelsButton.cycle());
        wpLabelsButton.id = 3018;
        addButton(wpLabelsButton);
    }

    private void buildMinimapSettings(UILayout ignored) {
        I18n i18n = I18n.getInstance();
        UILayout left = new UIVerticalLayout(width / 2 - 80, headerY + 50, 5);
        UIElementOptionButton enableButton =
                new UIElementOptionButton(SettingsOption.MINIMAP_ENABLED, left, 150, 20);
        enableButton.setHandler(btn -> enableButton.cycle());
        enableButton.id = 307;
        addButton(enableButton);

        UIElementOptionButton rotateButton =
                new UIElementOptionButton(SettingsOption.MINIMAP_ROTATE, left, 150, 20);
        rotateButton.setHandler(btn -> rotateButton.cycle());
        rotateButton.id = 304;
        addButton(rotateButton);

        UIElementOptionButton frameButton =
                new UIElementOptionButton(SettingsOption.MINIMAP_FRAME, left, 150, 20);
        frameButton.setHandler(btn -> frameButton.cycle());
        frameButton.id = 3013;
        addButton(frameButton);

        UIElementOptionButton coordsButton =
                new UIElementOptionButton(SettingsOption.MINIMAP_SHOW_COORDINATES, left, 150, 20);
        coordsButton.setHandler(btn -> coordsButton.cycle());
        coordsButton.id = 3019;
        addButton(coordsButton);

        UIElementOptionButton biomeButton =
                new UIElementOptionButton(SettingsOption.MINIMAP_SHOW_BIOME, left, 150, 20);
        biomeButton.setHandler(btn -> biomeButton.cycle());
        biomeButton.id = 3020;
        addButton(biomeButton);

        UILayout right = new UIVerticalLayout(width / 2 + 80, headerY + 50, 5);

        UIElementOptionButton mapPosition =
                new UIElementOptionButton(SettingsOption.MINIMAP_POSITION, right, 150, 20);
        mapPosition.setHandler(btn -> mapPosition.cycle());
        mapPosition.id = 3010;
        addButton(mapPosition);

        UIElementOptionButton renderButton =
                new UIElementOptionButton(SettingsOption.MINIMAP_MAP_RENDER_MODE, right, 150, 20);
        renderButton.setHandler(btn -> renderButton.cycle());
        renderButton.id = 306;
        addButton(renderButton);

        UIElementSlider minimapZoom =
                new UIElementSlider(3008, right, 150, 20, Settings.minimapZoom, i18n.translateKey("mapa.ui.settings.zoom.minimap"));
        minimapZoom.setRange(0.005f, 1.5f);
        minimapZoom.setStep(0.01f);
        addSlider(minimapZoom);

        UIElementSlider minimapScale =
                new UIElementSlider(3009, right, 150, 20, Settings.minimapScale, i18n.translateKey("mapa.ui.settings.scale.minimap"));
        minimapScale.setRange(0.5f, 4.0f);
        minimapScale.setStep(0.1f);
        addSlider(minimapScale);

        UIElementSlider minimapOpacity =
                new UIElementSlider(3014, right, 150, 20, Settings.minimapOpacity, i18n.translateKey("options.mapa.minimap_opacity"));
        minimapOpacity.setRange(0.2f, 1.0f);
        minimapOpacity.setStep(0.05f);
        addSlider(minimapOpacity);
    }

    @Override
    public void onSliderChanged(UIElementSlider slider) {
        switch (slider.id) {
            case 303:
                Settings.defaultZoom = slider.getValue();
                Settings.OPTION_DEFAULT_ZOOM.value = Settings.defaultZoom;
                Settings.OPTION_DEFAULT_ZOOM.onUpdate();
                break;
            case 3008:
                Settings.minimapZoom = slider.getValue();
                Settings.OPTION_MINIMAP_ZOOM.value = Settings.minimapZoom;
                Settings.OPTION_MINIMAP_ZOOM.onUpdate();
                break;
            case 3009:
                Settings.minimapScale = slider.getValue();
                Settings.OPTION_MINIMAP_SCALE.value = Settings.minimapScale;
                Settings.OPTION_MINIMAP_SCALE.onUpdate();
                break;
            case 3011:
                Settings.waypointScale = slider.getValue();
                Settings.OPTION_WAYPOINT_SCALE.value = Settings.waypointScale;
                Settings.OPTION_WAYPOINT_SCALE.onUpdate();
                break;
            case 3012:
                Settings.playerScale = slider.getValue();
                Settings.OPTION_PLAYER_SCALE.value = Settings.playerScale;
                Settings.OPTION_PLAYER_SCALE.onUpdate();
                break;
            case 3014:
                Settings.minimapOpacity = slider.getValue();
                Settings.OPTION_MINIMAP_OPACITY.value = Settings.minimapOpacity;
                Settings.OPTION_MINIMAP_OPACITY.onUpdate();
                break;
        }
    }

    @Override
    public void render(int mouseX, int mouseY, float delta, UIScaleInfo scaleInfo) {
        NAPainter p = MPClient.get().getPlatform().painter;

        p.drawRect(0, 0, width, height, UITheme.PANEL_BG);
        p.drawCenteredString(I18n.getInstance().translateKey("mapa.ui.settings.title"), width / 2, headerY + 4, UITheme.TITLE_TEXT);

        super.render(mouseX, mouseY, delta, scaleInfo);
    }
}
