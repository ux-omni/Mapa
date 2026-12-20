package ux.omni.vanillalib.api.render.light;

import ux.omni.vanillalib.api.render.model.QuadView;
import ux.omni.vanillalib.api.world.BlockPos;
import net.minecraft.core.util.helper.Side;

public interface LightPipeline {
    /**
     * Calculates lighting for a given quad.
     */
    void calculate(QuadView quad, BlockPos pos, QuadLightData out, Side side);
}
