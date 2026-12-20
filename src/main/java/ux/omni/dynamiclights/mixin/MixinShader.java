package ux.omni.dynamiclights.mixin;

import net.minecraft.client.render.shader.Shader;
import net.minecraft.client.render.shader.ShaderProvider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ux.omni.dynamiclights.DynamicLightsManager;

@Mixin(value = Shader.class, remap = false)
public class MixinShader {
   @Inject(method = "bind", at = @At("TAIL"))
   private void onBind(CallbackInfo ci) {
      DynamicLightsManager.bindUniforms((Shader)(Object)this);
   }

   @Redirect(
      method = "compile",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/shader/ShaderProvider;getShaderSource(Ljava/lang/String;)Ljava/lang/String;")
   )
   private String onGetShaderSource(ShaderProvider provider, String name) {
      String source = provider.getShaderSource(name);
      if (source == null) {
         return null;
      } else if (name.equals("terrain.vsh") || name.equals("world.vsh") || name.equals("entity.vsh") || name.equals("particle.vsh")) {
         return this.injectVertexLogic(source, name);
      } else {
         return !name.equals("terrain.fsh") && !name.equals("world.fsh") && !name.equals("entity.fsh") && !name.equals("particle.fsh")
            ? source
            : this.injectFragmentLogic(source, name);
      }
   }

   private String injectVertexLogic(String source, String name) {
      if (source.contains("v_WorldPosDL")) {
         return source;
      }

      String uniforms = "out vec3 v_WorldPosDL;\n";
      source = source.replaceFirst("#version [^\\n]*", "$0\n" + uniforms);
      String worldPosCalc = name.equals("entity.vsh")
         ? "v_WorldPosDL = (model * bones.transforms[int(abone)] * vec4(aPos, 1.0)).xyz;"
         : "v_WorldPosDL = (model * vec4(aPos, 1.0)).xyz;";
      if (source.contains("void main() {")) {
         source = source.replace("void main() {", "void main() {\n    " + worldPosCalc);
      }

      return source;
   }

   private String injectFragmentLogic(String source, String name) {
      if (source.contains("u_DynamicLightCount")) {
         return source;
      }

      String uniforms = "uniform vec3 u_DynamicLightPositions[16];\nuniform float u_DynamicLightLevels[16];\nuniform int u_DynamicLightCount;\nin vec3 v_WorldPosDL;\n";
      source = source.replaceFirst("#version [^\\n]*", "$0\n" + uniforms);
      // Use length() to avoid shader compile errors, but keep the rest of the old working logic.
      String calcLogic = "    float dynBoost = 0.0;\n    for (int i = 0; i < u_DynamicLightCount; i++) {\n        float d = length(v_WorldPosDL - u_DynamicLightPositions[i]);\n        float level = u_DynamicLightLevels[i];\n        if (d < level) {\n            float atten = 1.0 - (d / level);\n            dynBoost = max(dynBoost, atten * (level / 15.0));\n        }\n    }\n";
      if (source.contains("void main() {")) {
         int mainStart = source.indexOf("void main() {") + "void main() {".length();
         String beforeMain = source.substring(0, mainStart);
         String mainContent = source.substring(mainStart);
         mainContent = calcLogic + mainContent;
         if (name.equals("terrain.fsh") || name.equals("world.fsh")) {
            mainContent = mainContent.replace("LightMapCoord.x", "max(LightMapCoord.x, dynBoost)");
         } else if (name.equals("entity.fsh")) {
            mainContent = mainContent.replace("texture(lighttex, uLightmap)", "texture(lighttex, vec2(max(uLightmap.x, dynBoost), uLightmap.y))");
         }

         source = beforeMain + mainContent;
      }

      return source;
   }
}
