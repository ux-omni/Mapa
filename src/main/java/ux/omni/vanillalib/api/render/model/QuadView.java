package ux.omni.vanillalib.api.render.model;

import org.joml.Vector3f;

/**
 * Interface for reading quad data.
 * Inspired by Fabric Rendering API and Sodium.
 */
public interface QuadView {
    float x(int vertexIndex);
    float y(int vertexIndex);
    float z(int vertexIndex);

    int color(int vertexIndex);
    float u(int vertexIndex);
    float v(int vertexIndex);

    int lightmap(int vertexIndex);

    default Vector3f copyPos(int vertexIndex, Vector3f target) {
        if (target == null) target = new Vector3f();
        target.set(x(vertexIndex), y(vertexIndex), z(vertexIndex));
        return target;
    }
}
