package ux.omni.vanillalib.api.render.light;

import net.minecraft.core.world.World;
import ux.omni.vanillalib.api.render.model.QuadView;
import ux.omni.vanillalib.api.world.BlockPos;
import net.minecraft.core.util.helper.Side;

public class FlatLightPipeline implements LightPipeline {
    private final World world;

    public FlatLightPipeline(World world) {
        this.world = world;
    }

    @Override
    public void calculate(QuadView quad, BlockPos pos, QuadLightData out, Side side) {
        // Get light at block position
        float brightness = world.getLightBrightness(pos.getX(), pos.getY(), pos.getZ());

        for (int i = 0; i < 4; i++) {
            out.br[i] = brightness;
            out.lm[i] = 15 << 4 | 15; // Max light for now
        }
    }
}
