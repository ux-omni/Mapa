package ux.omni.vanillalib.api.render.item;

import net.minecraft.core.item.ItemStack;

public interface ItemModel {
    /**
     * Updates the render state based on item stack data.
     */
    void update(ItemStackRenderState state, ItemStack stack);
}
