package ux.omni.vanillalib.mixin;

import net.minecraft.client.render.LightmapHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ux.omni.vanillalib.api.client.GraphicsAPI;

@Mixin(value = LightmapHelper.class, remap = false)
public class LightmapHelperMixin {

    @Inject(method = "setLightmapTextureData", at = @At("HEAD"))
    private void vanillalib$applyModernBrightness(int[] data, CallbackInfo ci) {
        float boost = GraphicsAPI.getBrightnessBoost();
        if (boost <= 0) return;

        for (int i = 0; i < data.length; i++) {
            int color = data[i];
            int a = color & 0xFF000000;
            float r = ((color >> 16) & 0xFF) / 255.0f;
            float g = ((color >> 8) & 0xFF) / 255.0f;
            float b = (color & 0xFF) / 255.0f;

            // Применяем нелинейное усиление (гамма-коррекция)
            // Это делает темные участки ярче, сохраняя сочность
            float power = 1.0f / (1.0f + boost);
            r = (float) Math.pow(r, power);
            g = (float) Math.pow(g, power);
            b = (float) Math.pow(b, power);

            int ir = (int)(r * 255.0f);
            int ig = (int)(g * 255.0f);
            int ib = (int)(b * 255.0f);

            data[i] = a | (ir << 16) | (ig << 8) | ib;
        }
    }
}
