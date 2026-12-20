package ux.omni.vanillalib.api.core;

import ux.omni.vanillalib.api.resources.Identifier;
import ux.omni.vanillalib.api.resources.ResourceKey;

import java.util.Optional;
import java.util.Set;

public interface Registry<T> {
    Identifier getKey(T value);
    Optional<T> get(Identifier id);
    Optional<T> get(ResourceKey<T> key);
    T register(Identifier id, T value);
    Set<Identifier> keySet();

    static <T> T register(Registry<T> registry, Identifier id, T value) {
        return registry.register(id, value);
    }
}
