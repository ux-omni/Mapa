package ux.omni.vanillalib.api.core;

import net.minecraft.core.item.Item;
import net.minecraft.core.block.Block;
import ux.omni.vanillalib.api.entity.attributes.Attribute;
import ux.omni.vanillalib.api.resources.Identifier;

/**
 * Central storage for all modern-style registries in BTA.
 */
public class BuiltInRegistries {

    public static final Registry<Attribute> ATTRIBUTE = new MappedRegistry<>(Identifier.of("minecraft", "attribute"));

    public static final Registry<Item> ITEM = new MappedRegistry<>(Identifier.of("minecraft", "item"));

    public static final Registry<Block> BLOCK = new MappedRegistry<>(Identifier.of("minecraft", "block"));

    // Modern-style registries for other systems
    public static final Registry<Identifier> CUSTOM_STAT = new MappedRegistry<>(Identifier.of("minecraft", "custom_stat"));
}
