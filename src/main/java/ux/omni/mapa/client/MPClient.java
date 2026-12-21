package ux.omni.mapa.client;

import ux.omni.mapa.client.cache.NARegionPixelCache;
import ux.omni.mapa.client.io.MapSaver;
import ux.omni.mapa.client.platform.ClientPlatform;
import ux.omni.mapa.client.platform.ClientWorldAccess;
import ux.omni.mapa.client.ui.elements.UIScaleInfo;
import ux.omni.mapa.client.ui.hud.MinimapRenderer;
import ux.omni.mapa.client.ui.screens.settings.Settings;
import ux.omni.mapa.client.ui.screens.waypoint.Waypoint;
import ux.omni.mapa.client.ui.screens.waypoint.Waypoints;
import ux.omni.mapa.core.MPClientSession;
import ux.omni.mapa.core.MPPaths;
import ux.omni.mapa.core.data.MPEntity;
import ux.omni.mapa.core.data.MPWorldInfo;
import ux.omni.mapa.core.util.LogUtil;

import java.util.ArrayList;
import java.util.List;

public class MPClient implements MPClientSession {

    private static MPClient instance;

    private final MapUpdater mapUpdater = MapUpdater.get();
    private final MapSaver mapSaver = MapSaver.get();

    public static MPClient get() {
        return instance;
    }

    private boolean inWorld;
    private String offlineSaveName;
    private String serverName;
    private String pendingServerName;
    private int dim;
    private final ClientPlatform platform;

    public MPClient(ClientPlatform platform) {
        if (instance != null) {
            LogUtil.error("tried to create NAClient when one already exists");
            throw new RuntimeException();
        }

        MPClient.instance = this;
        this.platform = platform;

        Settings.load();

        LogUtil.setLoggingLevel(LogUtil.LogLevel.INFO);
    }

    public ClientPlatform getPlatform() {
        return platform;
    }

    @Override
    public void tick() {
        MPWorldInfo worldInfo = ClientWorldAccess.get().getWorldInfo();
        boolean worldExists = worldInfo != null;

        if (!worldExists) {
            if (inWorld) {
                onWorldLeft();
                clearServerIdentity();
            }
            return;
        }

        int currentDim = worldInfo.getDimensionId();
        boolean isMultiplayer = worldInfo.isMultiplayer();
        if (isMultiplayer) {
            restoreServerIdentity();
        }
        String currentSaveName = isMultiplayer ? serverName : ClientWorldAccess.get().getOfflineSaveName();

        if (inWorld) {
            boolean worldChanged = false;
            if (isMultiplayer) {
                if (serverName != null && currentSaveName != null && !serverName.equals(currentSaveName)) {
                    worldChanged = true;
                }
            } else {
                if (offlineSaveName != null && currentSaveName != null && !offlineSaveName.equals(currentSaveName)) {
                    worldChanged = true;
                }
            }

            if (worldChanged) {
                onWorldLeft();
            } else if (dim != currentDim) {
                onDimensionChange(currentDim);
                return;
            }
        }

        if (!inWorld) {
            if (isMultiplayer) {
                if (serverName != null) {
                    onWorldJoined(serverName, currentDim, true);
                }
            } else {
                if (currentSaveName != null) {
                    onWorldJoined(currentSaveName, currentDim, false);
                }
            }
            return;
        }

        onWorldTick();
    }

    @Override
    public void setServerName(String serverName) {
        this.serverName = serverName;
        if (serverName != null && !serverName.isEmpty()) {
            this.pendingServerName = serverName;
        }
    }

    public String getPendingServerName() {
        return pendingServerName;
    }

    public boolean isInWorld() {
        return inWorld;
    }

    public void restoreServerIdentity() {
        if ((serverName == null || serverName.isEmpty()) && pendingServerName != null && !pendingServerName.isEmpty()) {
            serverName = pendingServerName;
        }
    }

    public void clearServerIdentity() {
        serverName = null;
        pendingServerName = null;
    }

    public void onWorldJoined(String worldSaveName, int dim, boolean isMultiplayerWorld) {
        LogUtil.info("[Client] Joined world (world={} dim={})", worldSaveName, dim);

        this.dim = dim;
        this.inWorld = true;
        if (!isMultiplayerWorld) {
            this.offlineSaveName = worldSaveName;
            this.pendingServerName = null;
        } else {
            this.serverName = worldSaveName;
            this.pendingServerName = worldSaveName;
        }

        MPPaths.setWorldPaths(worldSaveName, isMultiplayerWorld);

        Waypoints.load();
        mapSaver.start();
    }

    public void onWorldLeft() {
        LogUtil.info("[Client] Left world (world={})", offlineSaveName != null ? offlineSaveName : serverName);

        Waypoints.save();
        Waypoints.clear();
        mapSaver.stop();
        BackgroundMapGenerator.get().stop();
        NARegionPixelCache.get().clear();

        inWorld = false;
        offlineSaveName = null;
        serverName = null;
    }

    public void onDimensionChange(int newDim) {
        LogUtil.info("[Client] Changed dimension (dim={})", newDim);

        Waypoints.save();
        Waypoints.clear();
        NARegionPixelCache.get().clear();

        dim = newDim;
        Waypoints.load();
    }

    private void onWorldTick() {
        mapUpdater.tick();
        mapSaver.saveNextBatch();

        if (Settings.minimapEnabled)
            minimapRenderer.tick();




        List<Waypoint> all = Waypoints.getAll();
        MPEntity player = ClientWorldAccess.get().getPlayer();
        if (player == null) return;

        double threshold = 4;
        double thresholdSq = threshold * threshold;

        List<Waypoint> toRemove = new ArrayList<>();

        for (Waypoint w : all) {
            if (!w.temp) continue;

            double dx = w.x - player.x;
            double dz = w.z - player.z;
            double distSq = dx * dx + dz * dz;

            if (distSq <= thresholdSq) {
                toRemove.add(w);
            }
        }

        for (Waypoint w : toRemove) {
            Waypoints.remove(w);
        }
    }

    private final MinimapRenderer minimapRenderer = new MinimapRenderer();

    public MinimapRenderer getMinimapRenderer() {
        return minimapRenderer;
    }

    public void renderGui(UIScaleInfo scaleInfo) {
        if (!inWorld) return;
        if (Settings.minimapEnabled)
            minimapRenderer.render(scaleInfo);
    }
}
