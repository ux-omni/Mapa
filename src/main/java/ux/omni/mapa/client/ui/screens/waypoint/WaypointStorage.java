package ux.omni.mapa.client.ui.screens.waypoint;

import ux.omni.mapa.core.util.FileUtil;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public final class WaypointStorage {

    private final List<Waypoint> waypoints = new ArrayList<>();

    public List<Waypoint> getAll() {
        return waypoints;
    }

    public void clear() {
        waypoints.clear();
    }

    public void load(File file) {
        waypoints.clear();

        if (file == null || !file.exists()) {
            return;
        }

        List<String> lines = FileUtil.readLines(file);

        for (String line : lines) {
            if (line.trim().isEmpty()) continue;

            String[] p = line.split(":");
            if (p.length < 6) continue;

            String name = p[0];
            int x = parse(p[1]);
            int y = parse(p[2]);
            int z = parse(p[3]);
            boolean visible = Boolean.parseBoolean(p[4]);
            int color = parseColor(p[5]);

            boolean temp = false;
            if (p.length >= 7) {
                temp = Boolean.parseBoolean(p[6]);
            }

            int iconIndex = 0;
            if (p.length >= 8) {
                iconIndex = parse(p[7]);
            }

            Waypoint wp = new Waypoint(name, x, y, z, color, temp);
            wp.visible = visible;
            wp.iconIndex = iconIndex;

            waypoints.add(wp);
        }

    }

    public void save(File file) {
        if (file == null) return;
        List<String> lines = new ArrayList<>();

        for (Waypoint wp : waypoints) {
            int c = wp.color == 0 ? 0xFFFFFF : wp.color;
            String hex = String.format("%06X", c & 0xFFFFFF);

            lines.add(
                    wp.name + ":" +
                            wp.x + ":" +
                            wp.y + ":" +
                            wp.z + ":" +
                            wp.visible + ":" +
                            hex + ":" +
                            wp.temp + ":" +
                            wp.iconIndex
            );
        }
        FileUtil.writeLines(file, lines);
    }

    private int parse(String s) {
        try {
            return Integer.parseInt(s);
        } catch (Exception e) {
            return 0;
        }
    }

    private int parseColor(String s) {
        if (s == null || s.isEmpty()) return 0xFFFFFF;
        try {
            return Integer.parseInt(s, 16) & 0xFFFFFF;
        } catch (Exception e) {
            return 0xFFFFFF;
        }
    }
}
