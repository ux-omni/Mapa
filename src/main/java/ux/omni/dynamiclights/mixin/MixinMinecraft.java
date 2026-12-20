package ux.omni.dynamiclights.mixin;

import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ux.omni.dynamiclights.DynamicLightsManager;

@Mixin(value = Minecraft.class, remap = false)
public class MixinMinecraft {
   @Inject(method = "runTick", at = @At("HEAD"))
   private void onTick(CallbackInfo ci) {
      DynamicLightsManager.update();
   }
}
