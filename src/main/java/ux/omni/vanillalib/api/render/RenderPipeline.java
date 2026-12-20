package ux.omni.vanillalib.api.render;

import net.minecraft.client.render.renderer.GLRenderer;
import net.minecraft.client.render.renderer.State;
import net.minecraft.client.render.renderer.BlendFactor;

public class RenderPipeline {
    private final String name;
    private final boolean blend;
    private final boolean depthTest;
    private final boolean lighting;

    public RenderPipeline(String name, boolean blend, boolean depthTest, boolean lighting) {
        this.name = name;
        this.blend = blend;
        this.depthTest = depthTest;
        this.lighting = lighting;
    }

    public void setupState() {
        if (blend) {
            GLRenderer.enableState(State.BLEND);
            GLRenderer.setBlendFunc(BlendFactor.SRC_ALPHA, BlendFactor.ONE_MINUS_SRC_ALPHA);
        } else {
            GLRenderer.disableState(State.BLEND);
        }

        if (depthTest) {
            GLRenderer.enableState(State.DEPTH_TEST);
        } else {
            GLRenderer.disableState(State.DEPTH_TEST);
        }

        GLRenderer.globalSetLightEnabled(lighting);
        GLRenderer.disableState(State.CULL_FACE);
    }

    public void clearState() {
        GLRenderer.disableState(State.BLEND);
        GLRenderer.enableState(State.DEPTH_TEST);
        GLRenderer.globalSetLightEnabled(true);
    }

    public static final RenderPipeline GUI = new RenderPipeline("gui", true, false, false);
    public static final RenderPipeline WORLD = new RenderPipeline("world", false, true, true);
}
