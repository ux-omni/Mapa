package ux.omni.vanillalib.api.resources;

import java.util.Objects;
import java.util.function.UnaryOperator;

/**
 * Modern-style Identifier (ResourceLocation) for BTA.
 */
public final class Identifier implements Comparable<Identifier> {
    public static final char NAMESPACE_SEPARATOR = ':';
    public static final String DEFAULT_NAMESPACE = "minecraft";

    private final String namespace;
    private final String path;

    private Identifier(String namespace, String path) {
        this.namespace = namespace;
        this.path = path;
    }

    public static Identifier of(String namespace, String path) {
        return new Identifier(namespace, path);
    }

    public static Identifier of(String identifier) {
        int i = identifier.indexOf(NAMESPACE_SEPARATOR);
        if (i >= 0) {
            String namespace = identifier.substring(0, i);
            String path = identifier.substring(i + 1);
            return new Identifier(namespace, path);
        } else {
            return new Identifier(DEFAULT_NAMESPACE, identifier);
        }
    }

    public String namespace() { return namespace; }
    public String path() { return path; }

    @Override
    public String toString() {
        return namespace + NAMESPACE_SEPARATOR + path;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Identifier that)) return false;
        return Objects.equals(namespace, that.namespace) && Objects.equals(path, that.path);
    }

    @Override
    public int hashCode() {
        return Objects.hash(namespace, path);
    }

    @Override
    public int compareTo(Identifier o) {
        int i = this.path.compareTo(o.path);
        if (i == 0) {
            i = this.namespace.compareTo(o.namespace);
        }
        return i;
    }

    public Identifier withPath(String path) {
        return new Identifier(this.namespace, path);
    }

    public Identifier withPath(UnaryOperator<String> pathModifier) {
        return this.withPath(pathModifier.apply(this.path));
    }

    public Identifier withPrefix(String prefix) {
        return this.withPath(prefix + this.path);
    }

    public Identifier withSuffix(String suffix) {
        return this.withPath(this.path + suffix);
    }
}
