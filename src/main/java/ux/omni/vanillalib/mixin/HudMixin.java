package ux.omni.vanillalib.mixin;

import net.minecraft.client.gui.hud.HudIngame;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
// Удалены импорты для GuiGraphics, Font, PoseStack, MultiBufferSource, ToastManager, TestHeadsHud

@Mixin(value = HudIngame.class, remap = false)
public abstract class HudMixin {
    // Удалены TOAST_MANAGER и вся логика рендеринга современной системы отрисовки
    // @Unique
    // private static final ToastManager TOAST_MANAGER = new ToastManager();

    @Inject(method = "renderGameOverlay", at = @At("RETURN"))
    private void vanillalib$renderOverlay(float partialTicks, boolean flag, int mouseX, int mouseY, CallbackInfo ci) {
        // Вся логика, связанная с современной системой отрисовки, удалена.
        // Если необходимо рендерить элементы, это должно быть сделано с использованием API рендеринга BTA b1.7.3.
        // PoseStack poseStack = new PoseStack();
        // MultiBufferSource bufferSource = new MultiBufferSource();
        // GuiGraphics graphics = new GuiGraphics(poseStack, bufferSource, Font.get());
        // TestHeadsHud.render(graphics, partialTicks);
        // TOAST_MANAGER.render(graphics);
        // bufferSource.endBatch();
    }
}
