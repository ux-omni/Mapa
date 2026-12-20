package ux.omni.mapa.core;

import ux.omni.mapa.client.MPClient;
import ux.omni.mapa.client.platform.ClientPlatform;
import ux.omni.mapa.core.util.LogUtil;
import ux.omni.mapa.server.ServerPlatform;

import java.nio.file.Path;

public final class MPCore {


    private static boolean initialized;
    private static MPClientSession clientSession;

    private MPCore() {
    }

    @SuppressWarnings("BooleanMethodIsAlwaysInverted")
    public static boolean isInitialized() {
        return initialized;
    }

    public static MPClientSession getClientSession() {
        return clientSession;
    }

    public static void init(Path mcPath) {
        if (initialized) return;
        initialized = true;
        MPPaths.setBasePaths(mcPath);
    }

    public static void startClient(ClientPlatform platform) {
        if (!initialized) {
            throw new IllegalStateException("Tried to start Natos Atlas client before NACore was initialized");
        }
        clientSession = new MPClient(platform);
    }

    public static void startServer(ServerPlatform platform) {
        if (!initialized) {
            throw new IllegalStateException("Tried to start Natos Atlas server before NACore was initialized");
        }
        LogUtil.error("mapa Serverside is currently disabled and or unimplemented");
    }


    public static void tick() {
        if (!initialized) return;
        if (clientSession == null) return;
        clientSession.tick();
    }
}
