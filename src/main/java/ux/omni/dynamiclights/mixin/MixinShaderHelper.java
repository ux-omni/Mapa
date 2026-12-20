package ux.omni.dynamiclights.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.render.shader.Shader;
import net.minecraft.client.render.shader.ShaderHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ux.omni.dynamiclights.DynamicLightsManager;

@Mixin(value = ShaderHelper.class, remap = false)
public class MixinShaderHelper {
   @Inject(method = "setUniforms", at = @At("TAIL"))
   private static void onSetUniforms(Minecraft minecraft, Shader shader, float partialTicks, CallbackInfo ci) {
      DynamicLightsManager.bindUniforms(shader);
   }
}
