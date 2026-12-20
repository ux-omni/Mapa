package ux.omni.vanillalib.api.render;

import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionfc;
import org.joml.Vector3f;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

public class PoseStack {
    private final List<Pose> poses = new ArrayList<>();
    private int lastIndex;

    public PoseStack() {
        this.poses.add(new Pose());
    }

    public void translate(float x, float y, float z) {
        this.last().pose.translate(x, y, z);
    }

    public void scale(float x, float y, float z) {
        this.last().pose.scale(x, y, z);
        // Simplified normal matrix scaling logic
        if (x != y || y != z) {
            this.last().normal.scale(1.0F / x, 1.0F / y, 1.0F / z);
        }
    }

    public void rotate(Quaternionfc quaternion) {
        this.last().pose.rotate(quaternion);
        this.last().normal.rotate(quaternion);
    }

    public void pushPose() {
        Pose lastPose = this.last();
        this.lastIndex++;
        if (this.lastIndex >= this.poses.size()) {
            this.poses.add(new Pose(new Matrix4f(lastPose.pose), new Matrix3f(lastPose.normal)));
        } else {
            this.poses.get(this.lastIndex).set(lastPose);
        }
    }

    public void popPose() {
        if (this.lastIndex == 0) throw new NoSuchElementException();
        this.lastIndex--;
    }

    public Pose last() {
        return this.poses.get(this.lastIndex);
    }

    public static final class Pose {
        public final Matrix4f pose;
        public final Matrix3f normal;

        public Pose() {
            this.pose = new Matrix4f();
            this.normal = new Matrix3f();
        }

        public Pose(Matrix4f pose, Matrix3f normal) {
            this.pose = pose;
            this.normal = normal;
        }

        public void set(Pose other) {
            this.pose.set(other.pose);
            this.normal.set(other.normal);
        }

        public Vector3f transformNormal(float x, float y, float z, Vector3f dest) {
            return this.normal.transform(x, y, z, dest).normalize();
        }
    }
}
