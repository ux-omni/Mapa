package ux.omni.vanillalib.api.entity;

import net.minecraft.core.entity.Entity;
import net.minecraft.core.world.World;
import ux.omni.vanillalib.api.resources.Identifier;

import java.util.function.Function;

/**
 * Modern-style EntityType for BTA.
 */
public class EntityType<T extends Entity> {
    private final Function<World, T> factory;
    private final Identifier id;

    public EntityType(Identifier id, Function<World, T> factory) {
        this.id = id;
        this.factory = factory;
    }

    public T create(World world) {
        return factory.apply(world);
    }

    public Identifier getId() {
        return id;
    }

    public static <T extends Entity> EntityType<T> builder(Identifier id, Function<World, T> factory) {
        return new EntityType<>(id, factory);
    }
}
