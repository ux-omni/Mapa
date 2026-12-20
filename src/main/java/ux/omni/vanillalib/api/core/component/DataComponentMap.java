package ux.omni.vanillalib.api.core.component;

import java.util.Optional;
import java.util.Set;

public interface DataComponentMap {
    /**
     * Returns an Optional containing the value of the component, or empty if not present.
     */
    <T> Optional<? extends T> get(DataComponentType<? extends T> type);

    /**
     * Returns the value of the component, or the provided default value if not present.
     */
    @SuppressWarnings("unchecked")
    default <T> T getOrDefault(DataComponentType<? extends T> type, T defaultValue) {
        Optional<? extends T> optional = get(type);
        return optional.isPresent() ? (T) optional.get() : defaultValue;
    }

    boolean has(DataComponentType<?> type);

    Set<DataComponentType<?>> keySet();

    static Builder builder() {
        return new PatchedDataComponentMap.Builder();
    }

    interface Builder {
        <T> Builder set(DataComponentType<? super T> type, T value);
        DataComponentMap build();
    }
}
