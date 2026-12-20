package ux.omni.vanillalib.api.resources;

import java.util.Objects;

/**
 * Modern-style ResourceKey for Vanilla Lib.
 */
public final class ResourceKey<T> {
    private final Identifier registry;
    private final Identifier location;

    private ResourceKey(Identifier registry, Identifier location) {
        this.registry = registry;
        this.location = location;
    }

    public static <T> ResourceKey<T> create(Identifier registry, Identifier location) {
        return new ResourceKey<>(registry, location);
    }

    public Identifier location() { return location; }
    public Identifier registry() { return registry; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ResourceKey<?> that)) return false;
        return Objects.equals(registry, that.registry) && Objects.equals(location, that.location);
    }

    @Override
    public int hashCode() {
        return Objects.hash(registry, location);
    }

    @Override
    public String toString() {
        return "ResourceKey[" + registry + " / " + location + "]";
    }
}
