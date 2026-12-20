package ux.omni.mapa.client.ui.screens.waypoint;

import ux.omni.mapa.client.platform.ClientWorldAccess;
import ux.omni.mapa.core.MPPaths;
import ux.omni.mapa.core.util.LogUtil;

import java.io.File;
import java.util.List;

public final class Waypoints {


    private static final WaypointStorage STORAGE = new WaypointStorage();

    private Waypoints() {
    }

    private static File getFile() {
        if (ClientWorldAccess.get() == null || ClientWorldAccess.get().getWorldInfo() == null || MPPaths.getWorldDataPath() == null || MPPaths.getWorldSaveName() == null) {
            return null;
        }
        String fileName = String.format("%s.DIM%d.points", MPPaths.getWorldSaveName(), ClientWorldAccess.get().getWorldInfo().getDimensionId());
        return new File(MPPaths.getWorldDataPath().toFile(), fileName);
    }

    public static void clear() {
        STORAGE.clear();
    }

    public static void load() {
        File file = getFile();
        if (file == null) {
            STORAGE.clear();
            return;
        }
        STORAGE.load(file);
        LogUtil.debug("Loaded {} waypoints", STORAGE.getAll().size());
    }

    public static void save() {
        File file = getFile();
        if (file == null) return;
        STORAGE.save(file);
        LogUtil.debug("Saved {} waypoints", STORAGE.getAll().size());
    }

    public static List<Waypoint> getAll() {
        return STORAGE.getAll();
    }

    public static void add(Waypoint wp) {

        List<Waypoint> existing = STORAGE.getAll();

        boolean alreadyExists = existing.stream().anyMatch(w ->
                w.name.equals(wp.name) &&
                        w.x == wp.x &&
                        w.y == wp.y &&
                        w.z == wp.z &&
                        w.color == wp.color
        );

        if (alreadyExists) {
            LogUtil.warn(
                    "Skipped adding waypoint '{}' because a waypoint with identical details already exists",
                    wp.name
            );
            return;
        }

        existing.add(wp);
        LogUtil.debug("Added waypoint {}", wp.name);
        save();
    }


    public static void remove(Waypoint wp) {
        STORAGE.getAll().remove(wp);
        LogUtil.debug("Removed waypoint {}", wp.name);
        save();
    }

    public static void update(Waypoint oldWp, Waypoint newWp) {
        List<Waypoint> list = STORAGE.getAll();
        int index = list.indexOf(oldWp);

        if (index >= 0) {
            list.set(index, newWp);
            LogUtil.debug("Updated waypoint {} -> {}", oldWp.name, newWp.name);
            save();
        }
    }
}
