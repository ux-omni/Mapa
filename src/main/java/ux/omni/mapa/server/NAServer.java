package ux.omni.mapa.server;

import ux.omni.mapa.core.MPPaths;
import ux.omni.mapa.core.util.LogUtil;
import ux.omni.mapa.server.web.WebServer;

public class NAServer {

    private static NAServer instance;

    public static synchronized NAServer getInstance(ServerPlatform platform) {
        if (instance == null) {
            instance = new NAServer(platform);
        }
        return instance;
    }

    private boolean started;
    private final ServerPlatform platform;
    private final RegionFileWatcher overworldWatcher;


    private NAServer(ServerPlatform platform) {
        MPPaths.setWorldPaths(platform.getLevelName(), true);
        this.platform = platform;
        this.overworldWatcher = new RegionFileWatcher(platform);
    }

    public synchronized void startServer() {
        if (!started) {
            started = true;
            Thread t = new Thread(this::start, "NAServer-Main");
            t.setDaemon(true);
            t.start();
        }
    }

    private void start() {
        ServerConfig.loadConfig(MPPaths.getDataPath().resolve("config.txt").toFile());
        LogUtil.setLoggingLevel(ServerConfig.logLevel);
        startWebServer();
        startRegionFileWatcher();
    }

    private void startWebServer() {
        WebServer webServer = new WebServer();
        Thread t = new Thread(() -> webServer.start(platform), "NAServer-Web");
        t.setDaemon(true);
        t.start();
    }


    private void startRegionFileWatcher() {
        overworldWatcher.start(0);
    }
}
