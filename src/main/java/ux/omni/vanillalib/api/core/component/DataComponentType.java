package ux.omni.vanillalib.api.core.component;

import java.util.function.Supplier;

/**
 * Modern DataComponentType inspired by Minecraft 1.20.5+
 */
public interface DataComponentType<T> {
    /**
     * @return The default value for this component if not present.
     */
    T defaultValue();

    static <T> Builder<T> builder() {
        return new Builder<>();
    }

    class Builder<T> {
        private Supplier<T> defaultValue;

        public Builder<T> defaultValue(T value) {
            this.defaultValue = () -> value;
            return this;
        }

        public DataComponentType<T> build() {
            return new DataComponentType<T>() {
                @Override
                public T defaultValue() {
                    return defaultValue != null ? defaultValue.get() : null;
                }
            };
        }
    }
}
