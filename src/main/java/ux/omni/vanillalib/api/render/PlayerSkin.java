package ux.omni.vanillalib.api.render;

import ux.omni.vanillalib.api.resources.Identifier;

public record PlayerSkin(Identifier texture, ModelType modelType) {
    public enum ModelType {
        WIDE, SLIM
    }
}
