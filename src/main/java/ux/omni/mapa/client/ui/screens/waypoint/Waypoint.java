package ux.omni.mapa.client.ui.screens.waypoint;

import java.util.Objects;

public class Waypoint {

    public final String name;
    public final int x;
    public final int y;
    public final int z;
    public int color;
    public int iconIndex = 0;

    public boolean visible;
    public boolean temp;

    public Waypoint(String name, int x, int y, int z) {
        this.name = name;
        this.x = x;
        this.y = y;
        this.z = z;
        this.visible = true;
        this.color = 0xFFFFFF;
        this.temp = false;
    }

    public Waypoint(String name, int x, int y, int z, int argb) {
        this.name = name;
        this.x = x;
        this.y = y;
        this.z = z;
        this.visible = true;
        this.color = argb;
        this.temp = false;
    }

    public Waypoint(String name, int x, int y, int z, int argb, boolean temp) {
        this.name = name;
        this.x = x;
        this.y = y;
        this.z = z;
        this.visible = true;
        this.color = argb;
        this.temp = temp;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Waypoint waypoint = (Waypoint) o;
        return x == waypoint.x &&
                y == waypoint.y &&
                z == waypoint.z &&
                temp == waypoint.temp &&
                Objects.equals(name, waypoint.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, x, y, z, temp);
    }

    @Override
    public String toString() {
        return "Waypoint{" +
                "name='" + name + '\'' +
                ", x=" + x +
                ", y=" + y +
                ", z=" + z +
                ", color=" + color +
                ", visible=" + visible +
                ", temp=" + temp +
                '}';
    }
}
