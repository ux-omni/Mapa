package ux.omni.vanillalib.api.render.item;

import ux.omni.vanillalib.api.resources.Identifier;
import java.util.ArrayList;
import java.util.List;

public class ItemStackRenderState {
    public final List<Layer> layers = new ArrayList<>();
    public boolean isGui3d;

    public void clear() {
        layers.clear();
        isGui3d = false;
    }

    public static record Layer(Identifier texture, int color, boolean hasGlint) {}
}
