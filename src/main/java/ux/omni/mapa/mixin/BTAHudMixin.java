package ux.omni.mapa.mixin;

import net.minecraft.client.option.GameSettings;
import ux.omni.mapa.client.MPClient;
import ux.omni.mapa.client.ui.elements.UIScaleInfo;
import ux.omni.mapa.core.MPCore;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.hud.HudIngame;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HudIngame.class)
public class BTAHudMixin {

    @Inject(method = "renderGameOverlay", at = @At("TAIL"))
    private void drawmapaMinimap(float partialTicks, boolean flag, int mouseX, int mouseY, CallbackInfo ci) {

        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || mc.resolution == null) return;
        if(!MPCore.isInitialized()) return;

        if(GameSettings.SHOW_DEBUG_SCREEN.isTrue()) return;
        if(!GameSettings.IMMERSIVE_MODE.drawOverlays()) return;

        int scale = mc.resolution.getScale();
        int screenW = mc.resolution.getScaledWidthScreenCoords();
        int screenH = mc.resolution.getScaledHeightScreenCoords();

        UIScaleInfo scaleInfo = new UIScaleInfo(scale, screenW, screenH);
        MPClient client = MPClient.get();

        if (client != null) {
            client.renderGui(scaleInfo);
        }
    }
}
