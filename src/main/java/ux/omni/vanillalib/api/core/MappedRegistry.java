package ux.omni.vanillalib.api.core;

import ux.omni.vanillalib.api.resources.Identifier;
import ux.omni.vanillalib.api.resources.ResourceKey;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public class MappedRegistry<T> implements Registry<T> {
    private final Map<Identifier, T> storage = new HashMap<>();
    private final Map<T, Identifier> inverseStorage = new HashMap<>();
    private final Identifier registryId;

    public MappedRegistry(Identifier registryId) {
        this.registryId = registryId;
    }

    @Override
    public Identifier getKey(T value) {
        return inverseStorage.get(value);
    }

    @Override
    public Optional<T> get(Identifier id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public Optional<T> get(ResourceKey<T> key) {
        return get(key.location());
    }

    @Override
    public T register(Identifier id, T value) {
        storage.put(id, value);
        inverseStorage.put(value, id);
        return value;
    }

    @Override
    public Set<Identifier> keySet() {
        return storage.keySet();
    }
}
