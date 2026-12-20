package ux.omni.mapa.client.ui.screens.settings;

import net.minecraft.client.option.GameSettings;
import net.minecraft.client.option.OptionBoolean;
import net.minecraft.client.option.OptionEnum;
import net.minecraft.client.option.OptionFloat;
import net.minecraft.core.lang.I18n;
import ux.omni.mapa.core.MPPaths;
import ux.omni.mapa.core.util.LogUtil;

import java.io.File;

public final class Settings {

    private static final SettingsStorage STORAGE = new SettingsStorage();

    public enum EntityDisplayMode {All, Player, Nothing}

    public enum MapRenderMode {Day, Night, Cave, Auto}

    public enum MinimapPosition {TopLeft, TopRight, BottomLeft, BottomRight}

    public enum MinimapFrame {Vanilla, Simple, None}

    // BTA GameSettings Options
    public static final OptionBoolean OPTION_MAP_GRID = GameSettings.register(new OptionBoolean("mapa.map_grid", true));
    public static final OptionBoolean OPTION_SHOW_SLIME_CHUNKS = GameSettings.register(new OptionBoolean("mapa.show_slime_chunks", false));
    public static final OptionBoolean OPTION_DEBUG_INFO = GameSettings.register(new OptionBoolean("mapa.debug_info", false));
    public static final OptionFloat OPTION_DEFAULT_ZOOM = GameSettings.register(
            new OptionFloat("mapa.default_zoom", 0.5f)
                    .withDisplayStringProvider((mc, i18n, opt) -> String.format("%.2fx", opt.value))
    );
    public static final OptionEnum<MapRenderMode> OPTION_MAP_RENDER_MODE = GameSettings.register(
            new OptionEnum<>("mapa.map_render_mode", MapRenderMode.class, MapRenderMode.Auto)
                    .withDisplayStringProvider((mc, i18n, opt) -> i18n.translateKey("mapa.mode." + opt.value.name().toLowerCase()))
    );
    public static final OptionEnum<EntityDisplayMode> OPTION_MAP_ENTITY_DISPLAY = GameSettings.register(
            new OptionEnum<>("mapa.map_entity_display", EntityDisplayMode.class, EntityDisplayMode.All)
                    .withDisplayStringProvider((mc, i18n, opt) -> i18n.translateKey("mapa.entity_mode." + opt.value.name().toLowerCase()))
    );

    public static final OptionBoolean OPTION_MINIMAP_ENABLED = GameSettings.register(new OptionBoolean("mapa.minimap_enabled", true));
    public static final OptionBoolean OPTION_MINIMAP_ROTATE = GameSettings.register(new OptionBoolean("mapa.minimap_rotate", false));
    public static final OptionEnum<MinimapPosition> OPTION_MINIMAP_POSITION = GameSettings.register(
            new OptionEnum<>("mapa.minimap_position", MinimapPosition.class, MinimapPosition.TopRight)
                    .withDisplayStringProvider((mc, i18n, opt) -> {
                        String name = opt.value.name();
                        String key = name.replaceAll("([a-z])([A-Z])", "$1_$2").toLowerCase();
                        return i18n.translateKey("mapa.position." + key);
                    })
    );
    public static final OptionEnum<MinimapFrame> OPTION_MINIMAP_FRAME = GameSettings.register(
            new OptionEnum<>("mapa.minimap_frame", MinimapFrame.class, MinimapFrame.Vanilla)
                    .withDisplayStringProvider((mc, i18n, opt) -> i18n.translateKey("mapa.frame." + opt.value.name().toLowerCase()))
    );
    public static final OptionEnum<MapRenderMode> OPTION_MINIMAP_RENDER_MODE = GameSettings.register(
            new OptionEnum<>("mapa.minimap_render_mode", MapRenderMode.class, MapRenderMode.Auto)
                    .withDisplayStringProvider((mc, i18n, opt) -> i18n.translateKey("mapa.mode." + opt.value.name().toLowerCase()))
    );
    public static final OptionEnum<EntityDisplayMode> OPTION_MINIMAP_ENTITY_DISPLAY = GameSettings.register(
            new OptionEnum<>("mapa.minimap_entity_display", EntityDisplayMode.class, EntityDisplayMode.All)
                    .withDisplayStringProvider((mc, i18n, opt) -> i18n.translateKey("mapa.entity_mode." + opt.value.name().toLowerCase()))
    );
    public static final OptionFloat OPTION_MINIMAP_ZOOM = GameSettings.register(
            new OptionFloat("mapa.minimap_zoom", 0.5f)
                    .withDisplayStringProvider((mc, i18n, opt) -> String.format("%.2fx", opt.value))
    );
    public static final OptionFloat OPTION_MINIMAP_SCALE = GameSettings.register(
            new OptionFloat("mapa.minimap_scale", 1.0f)
                    .withDisplayStringProvider((mc, i18n, opt) -> String.format("%.1fx", opt.value))
    );
    public static final OptionFloat OPTION_WAYPOINT_SCALE = GameSettings.register(
            new OptionFloat("mapa.waypoint_scale", 0.8f)
                    .withDisplayStringProvider((mc, i18n, opt) -> String.format("%.2fx", opt.value))
    );
    public static final OptionFloat OPTION_PLAYER_SCALE = GameSettings.register(
            new OptionFloat("mapa.player_scale", 1.0f)
                    .withDisplayStringProvider((mc, i18n, opt) -> String.format("%.2fx", opt.value))
    );

    public static final OptionBoolean OPTION_SHOW_WAYPOINT_LABELS = GameSettings.register(new OptionBoolean("mapa.show_waypoint_labels", true));
    public static final OptionBoolean OPTION_SHOW_PLAYER_NAMES = GameSettings.register(new OptionBoolean("mapa.show_player_names", true));
    public static final OptionBoolean OPTION_DEATH_WAYPOINT = GameSettings.register(new OptionBoolean("mapa.death_waypoint", true));

    public static final OptionBoolean OPTION_MINIMAP_SHOW_COORDINATES = GameSettings.register(new OptionBoolean("mapa.minimap_show_coords", true));
    public static final OptionBoolean OPTION_MINIMAP_SHOW_BIOME = GameSettings.register(new OptionBoolean("mapa.minimap_show_biome", true));
    public static final OptionBoolean OPTION_MINIMAP_SHOW_DIRECTION = GameSettings.register(new OptionBoolean("mapa.minimap_show_direction", true));
    public static final OptionBoolean OPTION_MINIMAP_SHOW_WAYPOINTS = GameSettings.register(new OptionBoolean("mapa.minimap_show_waypoints", true));
    public static final OptionBoolean OPTION_MINIMAP_WAYPOINT_EDGE = GameSettings.register(new OptionBoolean("mapa.minimap_waypoint_edge", true));
    public static final OptionBoolean OPTION_MINIMAP_GRID = GameSettings.register(new OptionBoolean("mapa.minimap_grid", false));
    public static final OptionFloat OPTION_MINIMAP_OPACITY = GameSettings.register(
            new OptionFloat("mapa.minimap_opacity", 1.0f)
                    .withDisplayStringProvider((mc, i18n, opt) -> String.format("%d%%", (int)(opt.value * 100)))
    );
    public static final OptionFloat OPTION_ENLARGED_MINIMAP_ZOOM = GameSettings.register(
            new OptionFloat("mapa.enlarged_minimap_zoom", 0.015f)
                    .withDisplayStringProvider((mc, i18n, opt) -> String.format("%.3fx", opt.value))
    );
    public static final OptionFloat OPTION_ENLARGED_MINIMAP_SCALE = GameSettings.register(
            new OptionFloat("mapa.enlarged_minimap_scale", 0.75f)
                    .withDisplayStringProvider((mc, i18n, opt) -> String.format("%d%%", (int)(opt.value * 100)))
    );

    public static boolean mapGrid = true;
    public static boolean debugInfo = false;
    public static boolean showSlimeChunks = false;
    public static float defaultZoom = 0.5f;
    public static EntityDisplayMode entityDisplayMode = EntityDisplayMode.All;
    public static MapRenderMode mapRenderMode = MapRenderMode.Auto;
    public static boolean showWaypointLabels = true;
    public static boolean showPlayerNames = true;
    public static boolean deathWaypointEnabled = true;

    public static boolean minimapRotateWithPlayer = false;
    public static boolean minimapEnabled = true;
    public static float minimapZoom = 0.5f;
    public static float minimapScale = 1.0f;
    public static MinimapPosition minimapPosition = MinimapPosition.TopRight;
    public static MinimapFrame minimapFrame = MinimapFrame.Vanilla;
    public static EntityDisplayMode minimapEntityDisplayMode = EntityDisplayMode.All;
    public static MapRenderMode minimapRenderMode = MapRenderMode.Auto;
    public static float waypointScale = 0.8f;
    public static float playerScale = 1.0f;
    public static boolean minimapShowCoordinates = true;
    public static boolean minimapShowBiome = true;
    public static boolean minimapShowDirection = true;
    public static boolean minimapShowWaypoints = true;
    public static boolean minimapWaypointEdge = true;
    public static boolean minimapGrid = false;
    public static float minimapOpacity = 1.0f;
    public static float enlargedMinimapZoom = 0.015f;
    public static float enlargedMinimapScale = 0.75f;

    static {
        OPTION_MAP_GRID.addOnChangeCallback((mc, opt) -> mapGrid = opt.value);
        OPTION_SHOW_SLIME_CHUNKS.addOnChangeCallback((mc, opt) -> showSlimeChunks = opt.value);
        OPTION_DEBUG_INFO.addOnChangeCallback((mc, opt) -> debugInfo = opt.value);
        OPTION_DEFAULT_ZOOM.addOnChangeCallback((mc, opt) -> defaultZoom = opt.value);
        OPTION_MAP_RENDER_MODE.addOnChangeCallback((mc, opt) -> mapRenderMode = opt.value);
        OPTION_MAP_ENTITY_DISPLAY.addOnChangeCallback((mc, opt) -> entityDisplayMode = opt.value);
        OPTION_SHOW_WAYPOINT_LABELS.addOnChangeCallback((mc, opt) -> showWaypointLabels = opt.value);
        OPTION_SHOW_PLAYER_NAMES.addOnChangeCallback((mc, opt) -> showPlayerNames = opt.value);
        OPTION_DEATH_WAYPOINT.addOnChangeCallback((mc, opt) -> deathWaypointEnabled = opt.value);

        OPTION_MINIMAP_ENABLED.addOnChangeCallback((mc, opt) -> minimapEnabled = opt.value);
        OPTION_MINIMAP_ROTATE.addOnChangeCallback((mc, opt) -> minimapRotateWithPlayer = opt.value);
        OPTION_MINIMAP_POSITION.addOnChangeCallback((mc, opt) -> minimapPosition = opt.value);
        OPTION_MINIMAP_FRAME.addOnChangeCallback((mc, opt) -> minimapFrame = opt.value);
        OPTION_MINIMAP_RENDER_MODE.addOnChangeCallback((mc, opt) -> minimapRenderMode = opt.value);
        OPTION_MINIMAP_ENTITY_DISPLAY.addOnChangeCallback((mc, opt) -> minimapEntityDisplayMode = opt.value);
        OPTION_MINIMAP_ZOOM.addOnChangeCallback((mc, opt) -> minimapZoom = opt.value);
        OPTION_MINIMAP_SCALE.addOnChangeCallback((mc, opt) -> minimapScale = opt.value);
        OPTION_WAYPOINT_SCALE.addOnChangeCallback((mc, opt) -> waypointScale = opt.value);
        OPTION_PLAYER_SCALE.addOnChangeCallback((mc, opt) -> playerScale = opt.value);
        OPTION_MINIMAP_SHOW_COORDINATES.addOnChangeCallback((mc, opt) -> minimapShowCoordinates = opt.value);
        OPTION_MINIMAP_SHOW_BIOME.addOnChangeCallback((mc, opt) -> minimapShowBiome = opt.value);
        OPTION_MINIMAP_SHOW_DIRECTION.addOnChangeCallback((mc, opt) -> minimapShowDirection = opt.value);
        OPTION_MINIMAP_SHOW_WAYPOINTS.addOnChangeCallback((mc, opt) -> minimapShowWaypoints = opt.value);
        OPTION_MINIMAP_WAYPOINT_EDGE.addOnChangeCallback((mc, opt) -> minimapWaypointEdge = opt.value);
        OPTION_MINIMAP_GRID.addOnChangeCallback((mc, opt) -> minimapGrid = opt.value);
        OPTION_MINIMAP_OPACITY.addOnChangeCallback((mc, opt) -> minimapOpacity = opt.value);
        OPTION_ENLARGED_MINIMAP_ZOOM.addOnChangeCallback((mc, opt) -> enlargedMinimapZoom = opt.value);
        OPTION_ENLARGED_MINIMAP_SCALE.addOnChangeCallback((mc, opt) -> enlargedMinimapScale = opt.value);
    }

    private Settings() {
    }

    public static void syncToOptions() {
        OPTION_MAP_GRID.value = mapGrid;
        OPTION_SHOW_SLIME_CHUNKS.value = showSlimeChunks;
        OPTION_DEBUG_INFO.value = debugInfo;
        OPTION_DEFAULT_ZOOM.value = defaultZoom;
        OPTION_MAP_RENDER_MODE.value = mapRenderMode;
        OPTION_MAP_ENTITY_DISPLAY.value = entityDisplayMode;
        OPTION_SHOW_WAYPOINT_LABELS.value = showWaypointLabels;
        OPTION_SHOW_PLAYER_NAMES.value = showPlayerNames;
        OPTION_DEATH_WAYPOINT.value = deathWaypointEnabled;

        OPTION_MINIMAP_ENABLED.value = minimapEnabled;
        OPTION_MINIMAP_ROTATE.value = minimapRotateWithPlayer;
        OPTION_MINIMAP_POSITION.value = minimapPosition;
        OPTION_MINIMAP_FRAME.value = minimapFrame;
        OPTION_MINIMAP_RENDER_MODE.value = minimapRenderMode;
        OPTION_MINIMAP_ENTITY_DISPLAY.value = minimapEntityDisplayMode;
        OPTION_MINIMAP_ZOOM.value = minimapZoom;
        OPTION_MINIMAP_SCALE.value = minimapScale;
        OPTION_WAYPOINT_SCALE.value = waypointScale;
        OPTION_PLAYER_SCALE.value = playerScale;
        OPTION_MINIMAP_SHOW_COORDINATES.value = minimapShowCoordinates;
        OPTION_MINIMAP_SHOW_BIOME.value = minimapShowBiome;
        OPTION_MINIMAP_SHOW_DIRECTION.value = minimapShowDirection;
        OPTION_MINIMAP_SHOW_WAYPOINTS.value = minimapShowWaypoints;
        OPTION_MINIMAP_WAYPOINT_EDGE.value = minimapWaypointEdge;
        OPTION_MINIMAP_GRID.value = minimapGrid;
        OPTION_MINIMAP_OPACITY.value = minimapOpacity;
        OPTION_ENLARGED_MINIMAP_ZOOM.value = enlargedMinimapZoom;
        OPTION_ENLARGED_MINIMAP_SCALE.value = enlargedMinimapScale;
    }

    public static void syncFromOptions() {
        mapGrid = OPTION_MAP_GRID.value;
        showSlimeChunks = OPTION_SHOW_SLIME_CHUNKS.value;
        debugInfo = OPTION_DEBUG_INFO.value;
        defaultZoom = OPTION_DEFAULT_ZOOM.value;
        mapRenderMode = OPTION_MAP_RENDER_MODE.value;
        entityDisplayMode = OPTION_MAP_ENTITY_DISPLAY.value;
        showWaypointLabels = OPTION_SHOW_WAYPOINT_LABELS.value;
        showPlayerNames = OPTION_SHOW_PLAYER_NAMES.value;
        deathWaypointEnabled = OPTION_DEATH_WAYPOINT.value;

        minimapEnabled = OPTION_MINIMAP_ENABLED.value;
        minimapRotateWithPlayer = OPTION_MINIMAP_ROTATE.value;
        minimapPosition = OPTION_MINIMAP_POSITION.value;
        minimapFrame = OPTION_MINIMAP_FRAME.value;
        minimapRenderMode = OPTION_MINIMAP_RENDER_MODE.value;
        minimapEntityDisplayMode = OPTION_MINIMAP_ENTITY_DISPLAY.value;
        minimapZoom = OPTION_MINIMAP_ZOOM.value;
        minimapScale = OPTION_MINIMAP_SCALE.value;
        waypointScale = OPTION_WAYPOINT_SCALE.value;
        playerScale = OPTION_PLAYER_SCALE.value;
        minimapShowCoordinates = OPTION_MINIMAP_SHOW_COORDINATES.value;
        minimapShowBiome = OPTION_MINIMAP_SHOW_BIOME.value;
        minimapShowDirection = OPTION_MINIMAP_SHOW_DIRECTION.value;
        minimapShowWaypoints = OPTION_MINIMAP_SHOW_WAYPOINTS.value;
        minimapWaypointEdge = OPTION_MINIMAP_WAYPOINT_EDGE.value;
        minimapGrid = OPTION_MINIMAP_GRID.value;
        minimapOpacity = OPTION_MINIMAP_OPACITY.value;
        enlargedMinimapZoom = OPTION_ENLARGED_MINIMAP_ZOOM.value;
        enlargedMinimapScale = OPTION_ENLARGED_MINIMAP_SCALE.value;
    }

    public static void load() {
        STORAGE.load(new File(MPPaths.getDataPath().toFile(), "settings.txt"));
        syncToOptions();
        LogUtil.debug("Loaded settings");
    }

    public static void save() {
        syncToOptions();
        STORAGE.save(new File(MPPaths.getDataPath().toFile(), "settings.txt"));
        GameSettings.saveOptions();
        LogUtil.debug("Saved settings");
    }
}
