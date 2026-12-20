package ux.omni.mapa.client.ui.screens.settings;

import net.minecraft.core.lang.I18n;

public enum SettingsOption {

    ENTITY_DISPLAY("mapa.ui.entities") {
        @Override
        public void cycle() {
            Settings.EntityDisplayMode m = Settings.entityDisplayMode;
            switch (m) {
                case Player:
                    Settings.entityDisplayMode = Settings.EntityDisplayMode.All;
                    break;
                case All:
                    Settings.entityDisplayMode = Settings.EntityDisplayMode.Nothing;
                    break;
                case Nothing:
                    Settings.entityDisplayMode = Settings.EntityDisplayMode.Player;
                    break;
            }
            Settings.OPTION_MAP_ENTITY_DISPLAY.value = Settings.entityDisplayMode;
            Settings.OPTION_MAP_ENTITY_DISPLAY.onUpdate();
        }

        @Override
        public String getValueLabel() {
            return I18n.getInstance().translateKey("mapa.entity_mode." + Settings.entityDisplayMode.name().toLowerCase());
        }
    },

    MAP_RENDER_MODE("mapa.ui.mode") {
        @Override
        public void cycle() {
            Settings.MapRenderMode m = Settings.mapRenderMode;
            switch (m) {
                case Day:
                    Settings.mapRenderMode = Settings.MapRenderMode.Night;
                    break;
                case Night:
                    Settings.mapRenderMode = Settings.MapRenderMode.Cave;
                    break;
                case Cave:
                    Settings.mapRenderMode = Settings.MapRenderMode.Auto;
                    break;
                case Auto:
                    Settings.mapRenderMode = Settings.MapRenderMode.Day;
                    break;
            }
            Settings.OPTION_MAP_RENDER_MODE.value = Settings.mapRenderMode;
            Settings.OPTION_MAP_RENDER_MODE.onUpdate();
        }

        @Override
        public String getValueLabel() {
            return I18n.getInstance().translateKey("mapa.mode." + Settings.mapRenderMode.name().toLowerCase());
        }
    },

    MAP_GRID("mapa.ui.grid") {
        @Override
        public void cycle() {
            Settings.mapGrid = !Settings.mapGrid;
            Settings.OPTION_MAP_GRID.value = Settings.mapGrid;
            Settings.OPTION_MAP_GRID.onUpdate();
        }

        @Override
        public String getValueLabel() {
            return I18n.getInstance().translateKey(Settings.mapGrid ? "mapa.value.on" : "mapa.value.off");
        }
    },

    SLIME_CHUNKS("mapa.ui.slimes") {
        @Override
        public void cycle() {
            Settings.showSlimeChunks = !Settings.showSlimeChunks;
            Settings.OPTION_SHOW_SLIME_CHUNKS.value = Settings.showSlimeChunks;
            Settings.OPTION_SHOW_SLIME_CHUNKS.onUpdate();
        }

        @Override
        public String getValueLabel() {
            return I18n.getInstance().translateKey(Settings.showSlimeChunks ? "mapa.value.on" : "mapa.value.off");
        }
    },

    DEBUG_INFO("mapa.option.debug_info") {
        @Override
        public void cycle() {
            Settings.debugInfo = !Settings.debugInfo;
            Settings.OPTION_DEBUG_INFO.value = Settings.debugInfo;
            Settings.OPTION_DEBUG_INFO.onUpdate();
        }

        @Override
        public String getValueLabel() {
            return I18n.getInstance().translateKey(Settings.debugInfo ? "mapa.value.on" : "mapa.value.off");
        }
    },
    MINIMAP_ENABLED("mapa.option.minimap_enabled") {
        @Override
        public void cycle() {
            Settings.minimapEnabled = !Settings.minimapEnabled;
            Settings.OPTION_MINIMAP_ENABLED.value = Settings.minimapEnabled;
            Settings.OPTION_MINIMAP_ENABLED.onUpdate();
        }

        @Override
        public String getValueLabel() {
            return I18n.getInstance().translateKey(Settings.minimapEnabled ? "mapa.value.yes" : "mapa.value.no");
        }
    },
    MINIMAP_ROTATE("mapa.option.minimap_rotate") {
        @Override
        public void cycle() {
            Settings.minimapRotateWithPlayer = !Settings.minimapRotateWithPlayer;
            Settings.OPTION_MINIMAP_ROTATE.value = Settings.minimapRotateWithPlayer;
            Settings.OPTION_MINIMAP_ROTATE.onUpdate();
        }

        @Override
        public String getValueLabel() {
            return I18n.getInstance().translateKey(Settings.minimapRotateWithPlayer ? "mapa.value.on" : "mapa.value.off");
        }
    },
    MINIMAP_ENTITY_DISPLAY("mapa.ui.entities") {
        @Override
        public void cycle() {
            Settings.EntityDisplayMode m = Settings.minimapEntityDisplayMode;
            switch (m) {
                case Player:
                    Settings.minimapEntityDisplayMode = Settings.EntityDisplayMode.All;
                    break;
                case All:
                    Settings.minimapEntityDisplayMode = Settings.EntityDisplayMode.Nothing;
                    break;
                case Nothing:
                    Settings.minimapEntityDisplayMode = Settings.EntityDisplayMode.Player;
                    break;
            }
            Settings.OPTION_MINIMAP_ENTITY_DISPLAY.value = Settings.minimapEntityDisplayMode;
            Settings.OPTION_MINIMAP_ENTITY_DISPLAY.onUpdate();
        }

        @Override
        public String getValueLabel() {
            return I18n.getInstance().translateKey("mapa.entity_mode." + Settings.minimapEntityDisplayMode.name().toLowerCase());
        }
    },
    MINIMAP_MAP_RENDER_MODE("mapa.ui.mode") {
        @Override
        public void cycle() {
            Settings.MapRenderMode m = Settings.minimapRenderMode;
            switch (m) {
                case Day:
                    Settings.minimapRenderMode = Settings.MapRenderMode.Night;
                    break;
                case Night:
                    Settings.minimapRenderMode = Settings.MapRenderMode.Cave;
                    break;
                case Cave:
                    Settings.minimapRenderMode = Settings.MapRenderMode.Auto;
                    break;
                case Auto:
                    Settings.minimapRenderMode = Settings.MapRenderMode.Day;
                    break;
            }
            Settings.OPTION_MINIMAP_RENDER_MODE.value = Settings.minimapRenderMode;
            Settings.OPTION_MINIMAP_RENDER_MODE.onUpdate();
        }

        @Override
        public String getValueLabel() {
            return I18n.getInstance().translateKey("mapa.mode." + Settings.minimapRenderMode.name().toLowerCase());
        }
    },
    MINIMAP_POSITION("mapa.option.minimap_position") {
        @Override
        public void cycle() {
            Settings.MinimapPosition m = Settings.minimapPosition;
            switch (m) {
                case TopLeft:
                    Settings.minimapPosition = Settings.MinimapPosition.TopRight;
                    break;
                case TopRight:
                    Settings.minimapPosition = Settings.MinimapPosition.BottomLeft;
                    break;
                case BottomLeft:
                    Settings.minimapPosition = Settings.MinimapPosition.BottomRight;
                    break;
                case BottomRight:
                    Settings.minimapPosition = Settings.MinimapPosition.TopLeft;
                    break;
            }
            Settings.OPTION_MINIMAP_POSITION.value = Settings.minimapPosition;
            Settings.OPTION_MINIMAP_POSITION.onUpdate();
        }

        @Override
        public String getValueLabel() {
            String name = Settings.minimapPosition.name();
            String key = name.replaceAll("([a-z])([A-Z])", "$1_$2").toLowerCase();
            return I18n.getInstance().translateKey("mapa.position." + key);
        }
    },

    MINIMAP_FRAME("mapa.option.minimap_frame") {
        @Override
        public void cycle() {
            Settings.MinimapFrame f = Settings.minimapFrame;
            switch (f) {
                case Vanilla:
                    Settings.minimapFrame = Settings.MinimapFrame.Simple;
                    break;
                case Simple:
                    Settings.minimapFrame = Settings.MinimapFrame.None;
                    break;
                case None:
                    Settings.minimapFrame = Settings.MinimapFrame.Vanilla;
                    break;
            }
            Settings.OPTION_MINIMAP_FRAME.value = Settings.minimapFrame;
            Settings.OPTION_MINIMAP_FRAME.onUpdate();
        }

        @Override
        public String getValueLabel() {
            return I18n.getInstance().translateKey("mapa.frame." + Settings.minimapFrame.name().toLowerCase());
        }
    },

    SHOW_WAYPOINT_LABELS("options.mapa.show_waypoint_labels") {
        @Override
        public void cycle() {
            Settings.showWaypointLabels = !Settings.showWaypointLabels;
            Settings.OPTION_SHOW_WAYPOINT_LABELS.value = Settings.showWaypointLabels;
            Settings.OPTION_SHOW_WAYPOINT_LABELS.onUpdate();
        }

        @Override
        public String getValueLabel() {
            return I18n.getInstance().translateKey(Settings.showWaypointLabels ? "mapa.value.on" : "mapa.value.off");
        }
    },

    SHOW_PLAYER_NAMES("options.mapa.show_player_names") {
        @Override
        public void cycle() {
            Settings.showPlayerNames = !Settings.showPlayerNames;
            Settings.OPTION_SHOW_PLAYER_NAMES.value = Settings.showPlayerNames;
            Settings.OPTION_SHOW_PLAYER_NAMES.onUpdate();
        }

        @Override
        public String getValueLabel() {
            return I18n.getInstance().translateKey(Settings.showPlayerNames ? "mapa.value.on" : "mapa.value.off");
        }
    },

    DEATH_WAYPOINT("options.mapa.death_waypoint") {
        @Override
        public void cycle() {
            Settings.deathWaypointEnabled = !Settings.deathWaypointEnabled;
            Settings.OPTION_DEATH_WAYPOINT.value = Settings.deathWaypointEnabled;
            Settings.OPTION_DEATH_WAYPOINT.onUpdate();
        }

        @Override
        public String getValueLabel() {
            return I18n.getInstance().translateKey(Settings.deathWaypointEnabled ? "mapa.value.on" : "mapa.value.off");
        }
    },

    MINIMAP_SHOW_COORDINATES("options.mapa.minimap_show_coords") {
        @Override
        public void cycle() {
            Settings.minimapShowCoordinates = !Settings.minimapShowCoordinates;
            Settings.OPTION_MINIMAP_SHOW_COORDINATES.value = Settings.minimapShowCoordinates;
            Settings.OPTION_MINIMAP_SHOW_COORDINATES.onUpdate();
        }

        @Override
        public String getValueLabel() {
            return I18n.getInstance().translateKey(Settings.minimapShowCoordinates ? "mapa.value.on" : "mapa.value.off");
        }
    },

    MINIMAP_SHOW_BIOME("options.mapa.minimap_show_biome") {
        @Override
        public void cycle() {
            Settings.minimapShowBiome = !Settings.minimapShowBiome;
            Settings.OPTION_MINIMAP_SHOW_BIOME.value = Settings.minimapShowBiome;
            Settings.OPTION_MINIMAP_SHOW_BIOME.onUpdate();
        }

        @Override
        public String getValueLabel() {
            return I18n.getInstance().translateKey(Settings.minimapShowBiome ? "mapa.value.on" : "mapa.value.off");
        }
    },

    MINIMAP_SHOW_DIRECTION("options.mapa.minimap_show_direction") {
        @Override
        public void cycle() {
            Settings.minimapShowDirection = !Settings.minimapShowDirection;
            Settings.OPTION_MINIMAP_SHOW_DIRECTION.value = Settings.minimapShowDirection;
            Settings.OPTION_MINIMAP_SHOW_DIRECTION.onUpdate();
        }

        @Override
        public String getValueLabel() {
            return I18n.getInstance().translateKey(Settings.minimapShowDirection ? "mapa.value.on" : "mapa.value.off");
        }
    },

    MINIMAP_SHOW_WAYPOINTS("options.mapa.minimap_show_waypoints") {
        @Override
        public void cycle() {
            Settings.minimapShowWaypoints = !Settings.minimapShowWaypoints;
            Settings.OPTION_MINIMAP_SHOW_WAYPOINTS.value = Settings.minimapShowWaypoints;
            Settings.OPTION_MINIMAP_SHOW_WAYPOINTS.onUpdate();
        }

        @Override
        public String getValueLabel() {
            return I18n.getInstance().translateKey(Settings.minimapShowWaypoints ? "mapa.value.on" : "mapa.value.off");
        }
    },

    MINIMAP_WAYPOINT_EDGE("options.mapa.minimap_waypoint_edge") {
        @Override
        public void cycle() {
            Settings.minimapWaypointEdge = !Settings.minimapWaypointEdge;
            Settings.OPTION_MINIMAP_WAYPOINT_EDGE.value = Settings.minimapWaypointEdge;
            Settings.OPTION_MINIMAP_WAYPOINT_EDGE.onUpdate();
        }

        @Override
        public String getValueLabel() {
            return I18n.getInstance().translateKey(Settings.minimapWaypointEdge ? "mapa.value.on" : "mapa.value.off");
        }
    },

    MINIMAP_GRID("options.mapa.minimap_grid") {
        @Override
        public void cycle() {
            Settings.minimapGrid = !Settings.minimapGrid;
            Settings.OPTION_MINIMAP_GRID.value = Settings.minimapGrid;
            Settings.OPTION_MINIMAP_GRID.onUpdate();
        }

        @Override
        public String getValueLabel() {
            return I18n.getInstance().translateKey(Settings.minimapGrid ? "mapa.value.on" : "mapa.value.off");
        }
    };

    private final String key;

    SettingsOption(String key) {
        this.key = key;
    }

    public String getTitle() {
        return I18n.getInstance().translateKey(key);
    }

    public abstract void cycle();

    public abstract String getValueLabel();
}
