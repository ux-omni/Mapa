package ux.omni.vanillalib.api.render;

import ux.omni.vanillalib.api.resources.Identifier;

import java.util.function.Function;
import java.util.HashMap;
import java.util.Map;

public class RenderTypes {
    private static final Map<Identifier, RenderType> TEXT_CACHE = new HashMap<>();

    public static final RenderType GUI_COLOR = RenderType.create("gui_color", RenderPipeline.GUI, null);

    public static RenderType text(Identifier texture) {
        return TEXT_CACHE.computeIfAbsent(texture, id ->
            RenderType.create("text", RenderPipeline.GUI, id)
        );
    }

    public static RenderType guiTextured(Identifier texture) {
        return RenderType.create("gui_textured", RenderPipeline.GUI, texture);
    }
}
