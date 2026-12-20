package ux.omni.mapa.client.ui.screens.settings;

import ux.omni.mapa.client.BTAClient;
import ux.omni.mapa.core.storage.TextStorage;


public final class SettingsStorage extends TextStorage {


    @Override
    protected String getName() {
        return "Settings";
    }

    @Override
    protected void onLoad() {
        Settings.mapGrid = getBoolean("mapGrid", true);
        Settings.debugInfo = getBoolean("debugInfo", false);
        Settings.defaultZoom = getFloat("defaultZoom", 0.5f);
        Settings.entityDisplayMode = getEnum("entityDisplayMode", Settings.EntityDisplayMode.class, Settings.EntityDisplayMode.All);
        Settings.mapRenderMode = getEnum("mapRenderMode", Settings.MapRenderMode.class, Settings.MapRenderMode.Auto);
        Settings.showSlimeChunks = getBoolean("showSlimeChunks", false);

        Settings.minimapRotateWithPlayer = getBoolean("minimapRotateWithPlayer", false);
        Settings.minimapZoom = getFloat("minimapZoom", 0.5f);
        Settings.minimapEntityDisplayMode = getEnum("minimapEntityDisplayMode", Settings.EntityDisplayMode.class, Settings.EntityDisplayMode.All);
        Settings.minimapRenderMode = getEnum("minimapRenderMode", Settings.MapRenderMode.class, Settings.MapRenderMode.Auto);
        Settings.minimapEnabled = getBoolean("minimapEnabled", true);
        Settings.minimapPosition = getEnum("minimapPosition", Settings.MinimapPosition.class, Settings.MinimapPosition.TopRight);
        Settings.minimapFrame = getEnum("minimapFrame", Settings.MinimapFrame.class, Settings.MinimapFrame.Vanilla);
        Settings.minimapScale = getFloat("minimapScale", 1f);
        Settings.waypointScale = getFloat("waypointScale", 0.8f);
        Settings.playerScale = getFloat("playerScale", 1.0f);
        Settings.showWaypointLabels = getBoolean("showWaypointLabels", true);
        Settings.showPlayerNames = getBoolean("showPlayerNames", true);
        Settings.deathWaypointEnabled = getBoolean("deathWaypointEnabled", true);

        Settings.minimapShowCoordinates = getBoolean("minimapShowCoordinates", true);
        Settings.minimapShowBiome = getBoolean("minimapShowBiome", true);
        Settings.minimapShowDirection = getBoolean("minimapShowDirection", true);
        Settings.minimapShowWaypoints = getBoolean("minimapShowWaypoints", true);
        Settings.minimapWaypointEdge = getBoolean("minimapWaypointEdge", true);
        Settings.minimapGrid = getBoolean("minimapGrid", false);
        Settings.minimapOpacity = getFloat("minimapOpacity", 1.0f);
        Settings.enlargedMinimapZoom = getFloat("enlargedMinimapZoom", 0.015f);
        Settings.enlargedMinimapScale = getFloat("enlargedMinimapScale", 0.75f);

        String kMap = getString("key_map", "");
        if (!kMap.isEmpty()) BTAClient.KEY_MAP.fromOptionsString(kMap);

        String kWaypoints = getString("key_waypoints", "");
        if (!kWaypoints.isEmpty()) BTAClient.KEY_WAYPOINTS.fromOptionsString(kWaypoints);

        String kAddWp = getString("key_add_waypoint", "");
        if (!kAddWp.isEmpty()) BTAClient.KEY_ADD_WAYPOINT.fromOptionsString(kAddWp);

        String kEnlarge = getString("key_minimap_enlarge", "");
        if (!kEnlarge.isEmpty()) BTAClient.KEY_MINIMAP_ENLARGE.fromOptionsString(kEnlarge);
    }

    @Override
    protected void onSave() {
        put("mapGrid", Settings.mapGrid);
        put("debugInfo", Settings.debugInfo);
        put("defaultZoom", Settings.defaultZoom);
        put("entityDisplayMode", Settings.entityDisplayMode.name());
        put("mapRenderMode", Settings.mapRenderMode.name());
        put("showSlimeChunks", Settings.showSlimeChunks);
        put("showWaypointLabels", Settings.showWaypointLabels);
        put("showPlayerNames", Settings.showPlayerNames);
        put("deathWaypointEnabled", Settings.deathWaypointEnabled);

        put("minimapEnabled", Settings.minimapEnabled);
        put("minimapRotateWithPlayer", Settings.minimapRotateWithPlayer);
        put("minimapZoom", Settings.minimapZoom);
        put("minimapEntityDisplayMode", Settings.minimapEntityDisplayMode.name());
        put("minimapRenderMode", Settings.minimapRenderMode.name());
        put("minimapScale", Settings.minimapScale);
        put("minimapPosition", Settings.minimapPosition.name());
        put("minimapFrame", Settings.minimapFrame.name());
        put("waypointScale", Settings.waypointScale);
        put("playerScale", Settings.playerScale);
        put("minimapShowCoordinates", Settings.minimapShowCoordinates);
        put("minimapShowBiome", Settings.minimapShowBiome);
        put("minimapShowDirection", Settings.minimapShowDirection);
        put("minimapShowWaypoints", Settings.minimapShowWaypoints);
        put("minimapWaypointEdge", Settings.minimapWaypointEdge);
        put("minimapGrid", Settings.minimapGrid);
        put("minimapOpacity", Settings.minimapOpacity);
        put("enlargedMinimapZoom", Settings.enlargedMinimapZoom);
        put("enlargedMinimapScale", Settings.enlargedMinimapScale);

        put("key_map", BTAClient.KEY_MAP.toOptionsString());
        put("key_waypoints", BTAClient.KEY_WAYPOINTS.toOptionsString());
        put("key_add_waypoint", BTAClient.KEY_ADD_WAYPOINT.toOptionsString());
        put("key_minimap_enlarge", BTAClient.KEY_MINIMAP_ENLARGE.toOptionsString());
    }
}
