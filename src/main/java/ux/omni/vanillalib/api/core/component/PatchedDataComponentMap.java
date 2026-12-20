package ux.omni.vanillalib.api.core.component;

import java.util.*;

public class PatchedDataComponentMap implements DataComponentMap {
    private final Map<DataComponentType<?>, Object> components;

    private PatchedDataComponentMap(Map<DataComponentType<?>, Object> components) {
        this.components = Collections.unmodifiableMap(new HashMap<>(components));
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> Optional<T> get(DataComponentType<? extends T> type) {
        return Optional.ofNullable((T) components.get(type));
    }

    @Override
    public boolean has(DataComponentType<?> type) {
        return components.containsKey(type);
    }

    @Override
    public Set<DataComponentType<?>> keySet() {
        return components.keySet();
    }

    public static class Builder implements DataComponentMap.Builder {
        private final Map<DataComponentType<?>, Object> components = new HashMap<>();

        @Override
        public <T> Builder set(DataComponentType<? super T> type, T value) {
            components.put(type, value);
            return this;
        }

        @Override
        public DataComponentMap build() {
            return new PatchedDataComponentMap(components);
        }
    }
}
