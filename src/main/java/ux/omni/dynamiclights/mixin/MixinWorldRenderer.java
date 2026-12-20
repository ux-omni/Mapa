package ux.omni.dynamiclights.mixin;

import net.minecraft.client.render.WorldRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ux.omni.dynamiclights.DynamicLightsManager;

@Mixin(value = WorldRenderer.class, remap = false)
public class MixinWorldRenderer {
   @Inject(method = "updateRenderer", at = @At("HEAD"))
   private void onUpdateRenderer(CallbackInfo ci) {
      DynamicLightsManager.update();
   }
}
