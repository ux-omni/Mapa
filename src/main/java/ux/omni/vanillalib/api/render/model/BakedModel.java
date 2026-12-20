package ux.omni.vanillalib.api.render.model;

import net.minecraft.core.block.Block;
import net.minecraft.core.util.helper.Side;
import java.util.List;
import java.util.Random;

public interface BakedModel {
    /**
     * Returns quads for a specific side or for the general model (side = null).
     */
    List<BakedQuad> getQuads(Block<?> block, Side side, Random random);

    /**
     * Whether this model uses ambient occlusion.
     */
    boolean useAmbientOcclusion();

    /**
     * Whether this model is GUI-centric.
     */
    boolean isGui3d();

    // Additional methods like getParticleIcon() can be added here
}
