package ux.omni.dynamiclights.mixin;

import net.minecraft.client.render.renderer.GLRenderer;
import net.minecraft.client.render.shader.Shader;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ux.omni.dynamiclights.DynamicLightsManager;

@Mixin(value = GLRenderer.class, remap = false)
public class MixinGLRenderer {
   @Inject(method = "globalSetUniforms", at = @At("TAIL"))
   private static void onGlobalSetUniforms(Shader shader, CallbackInfo ci) {
      DynamicLightsManager.bindUniforms(shader);
   }
}
