package ux.omni.vanillalib.api.core;

import ux.omni.vanillalib.api.resources.Identifier;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.item.Item;

import java.util.function.BiConsumer;

public class VanillaRegistries {

    public static void init() {
        // Run all registered modern registry callbacks
        RegistryRegistrationCallback.runAll();
    }

    public static void forEachBlock(BiConsumer<Identifier, Block<?>> action) {
        for (Block<?> block : Blocks.blocksList) {
            if (block != null) {
                action.accept(Identifier.of(block.namespaceId().toString()), block);
            }
        }
    }

    public static void forEachItem(BiConsumer<Identifier, Item> action) {
        for (Item item : Item.itemsList) {
            if (item != null) {
                action.accept(Identifier.of("minecraft", item.getKey()), item);
            }
        }
    }
}
