package ux.omni.vanillalib.api.gizmos;

import net.minecraft.client.render.EntityRendererDispatcher;
import net.minecraft.client.render.renderer.DrawMode;
import net.minecraft.core.util.phys.AABB;
import org.lwjgl.opengl.GL11;
import ux.omni.vanillalib.api.render.BufferBuilder;
import ux.omni.vanillalib.api.render.PoseStack;
import ux.omni.vanillalib.api.render.TessellatorVertexConsumer;
import ux.omni.vanillalib.api.render.VertexConsumer;

public class GizmoRenderer {

    public static void renderAll(float partialTicks) {
        DrawableGizmoPrimitives collector = Gizmos.getCollector();
        if (collector.isEmpty()) return;

        double renderPosX = EntityRendererDispatcher.instance.viewLerpPosX;
        double renderPosY = EntityRendererDispatcher.instance.viewLerpPosY;
        double renderPosZ = EntityRendererDispatcher.instance.viewLerpPosZ;

        PoseStack poseStack = new PoseStack();
        poseStack.translate((float)-renderPosX, (float)-renderPosY, (float)-renderPosZ);

        // В BTA v8.0 мы должны получать Tessellator через GLRenderer или другие механизмы.
        // Пока используем обертку BufferBuilder над актуальным TessellatorGeneral.
        // Для Гизмо нам нужен общий тесселлятор.
        // net.minecraft.client.render.GLRenderer.getTessellator() или аналоги.
    }

    private static void renderGroup(PoseStack poseStack, BufferBuilder buffer, DrawableGizmoPrimitives.Group group) {
        for (DrawableGizmoPrimitives.Line line : group.lines) {
            GL11.glLineWidth(line.width());
            buffer.begin(DrawMode.LINES);
            buffer.setColor(line.color());
            buffer.addVertex(poseStack.last().pose, (float)line.x1(), (float)line.y1(), (float)line.z1());
            buffer.addVertex(poseStack.last().pose, (float)line.x2(), (float)line.y2(), (float)line.z2());
            buffer.end();
        }

        for (DrawableGizmoPrimitives.Box box : group.boxes) {
            renderBox(poseStack, buffer, box.box(), box.color());
        }
    }

    private static void renderBox(PoseStack poseStack, BufferBuilder buffer, AABB box, int color) {
        float x1 = (float)box.minX, y1 = (float)box.minY, z1 = (float)box.minZ;
        float x2 = (float)box.maxX, y2 = (float)box.maxY, z2 = (float)box.maxZ;

        buffer.begin(DrawMode.LINES);
        buffer.setColor(color);

        // Bottom
        vertex(buffer, poseStack, x1, y1, z1); vertex(buffer, poseStack, x2, y1, z1);
        vertex(buffer, poseStack, x2, y1, z1); vertex(buffer, poseStack, x2, y1, z2);
        vertex(buffer, poseStack, x2, y1, z2); vertex(buffer, poseStack, x1, y1, z2);
        vertex(buffer, poseStack, x1, y1, z2); vertex(buffer, poseStack, x1, y1, z1);

        // Top
        vertex(buffer, poseStack, x1, y2, z1); vertex(buffer, poseStack, x2, y2, z1);
        vertex(buffer, poseStack, x2, y2, z1); vertex(buffer, poseStack, x2, y2, z2);
        vertex(buffer, poseStack, x2, y2, z2); vertex(buffer, poseStack, x1, y2, z2);
        vertex(buffer, poseStack, x1, y2, z2); vertex(buffer, poseStack, x1, y2, z1);

        // Columns
        vertex(buffer, poseStack, x1, y1, z1); vertex(buffer, poseStack, x1, y2, z1);
        vertex(buffer, poseStack, x2, y1, z1); vertex(buffer, poseStack, x2, y2, z1);
        vertex(buffer, poseStack, x2, y1, z2); vertex(buffer, poseStack, x2, y2, z2);
        vertex(buffer, poseStack, x1, y1, z2); vertex(buffer, poseStack, x1, y2, z2);

        buffer.end();
    }

    private static void vertex(BufferBuilder buffer, PoseStack poseStack, float x, float y, float z) {
        buffer.addVertex(poseStack.last().pose, x, y, z);
    }
}
