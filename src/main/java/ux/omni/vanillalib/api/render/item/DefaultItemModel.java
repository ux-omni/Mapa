package ux.omni.vanillalib.api.render.item;

import net.minecraft.core.item.ItemStack;
import ux.omni.vanillalib.api.resources.Identifier;

public class DefaultItemModel implements ItemModel {
    @Override
    public void update(ItemStackRenderState state, ItemStack stack) {
        // In BTA, item textures are often hardcoded or based on item ID.
        // We use getKey() to derive a probable texture path for a placeholder.
        String itemName = stack.getItem().getKey().replace("item.", "");
        Identifier texture = Identifier.of("minecraft", "textures/item/" + itemName.toLowerCase() + ".png");
        state.layers.add(new ItemStackRenderState.Layer(texture, 0xFFFFFFFF, false));
    }
}
