package ux.omni.vanillalib.api.item;

import ux.omni.vanillalib.api.core.component.DataComponentMap;
import ux.omni.vanillalib.api.core.component.DataComponentType;
import java.util.Optional;

/**
 * Modern ItemStack wrapper that provides Data Component access.
 * Internally synchronizes with BTA's Item Components.
 */
public class ItemStack {
    private final net.minecraft.core.item.ItemStack internal;
    private DataComponentMap components; // Cached modern components

    public ItemStack(net.minecraft.core.item.ItemStack internal) {
        this.internal = internal;
    }

    /**
     * Gets a component value, or its default if not present.
     */
    @SuppressWarnings("unchecked")
    public <T> T get(DataComponentType<? extends T> type) {
        Optional<? extends T> optional = components.get(type);
        return optional.isPresent() ? (T) optional.get() : (T) type.defaultValue();
    }

    /**
     * Sets a component value.
     */
    public <T> void set(DataComponentType<? super T> type, T value) {
        // Implementation for sync with internal BTA components will go here
    }

    public net.minecraft.core.item.ItemStack getInternal() {
        return internal;
    }
}
