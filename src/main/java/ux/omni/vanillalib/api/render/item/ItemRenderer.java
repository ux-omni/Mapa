package ux.omni.vanillalib.api.render.item;

import net.minecraft.core.item.ItemStack;
import ux.omni.vanillalib.api.gui.GuiGraphics;
import ux.omni.vanillalib.api.render.PoseStack;

public class ItemRenderer {
    private static final ItemModel DEFAULT_MODEL = new DefaultItemModel();

    public void renderGuiItem(PoseStack poseStack, ItemStack stack, int x, int y) {
        if (stack == null) return;

        ItemStackRenderState state = new ItemStackRenderState();
        DEFAULT_MODEL.update(state, stack);

        poseStack.pushPose();
        poseStack.translate(x, y, 100);

        // Final blitting logic via MultiBufferSource
        for (ItemStackRenderState.Layer layer : state.layers) {
            // graphics.blit(layer.texture(), 0, 0, ...)
        }

        poseStack.popPose();
    }
}
