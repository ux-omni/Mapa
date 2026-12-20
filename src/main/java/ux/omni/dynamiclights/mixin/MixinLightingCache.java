package ux.omni.dynamiclights.mixin;

import net.minecraft.client.render.LightingCache;
import net.minecraft.core.util.helper.LightIndexHelper;
import net.minecraft.core.world.pos.TilePos;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ux.omni.dynamiclights.DynamicLightsManager;

@Mixin(value = LightingCache.class, remap = false)
public class MixinLightingCache {
   @Shadow
   @Final
   private TilePos offset;
   @Shadow
   @Final
   private TilePos queryPos;

   @Inject(method = "getLightIndex", at = @At("RETURN"), cancellable = true)
   private void onGetLightIndex(int relX, int relY, int relZ, CallbackInfoReturnable<Byte> cir) {
      int x = this.offset.x + relX;
      int y = this.offset.y + relY;
      int z = this.offset.z + relZ;
      int dynamicLight = DynamicLightsManager.getLightAt(x, y, z);
      if (dynamicLight > 0) {
         byte currentLightIndex = (Byte)cir.getReturnValue();
         int currentBlockLight = LightIndexHelper.blockLightFromIndex(currentLightIndex);
         if (dynamicLight > currentBlockLight) {
            cir.setReturnValue(LightIndexHelper.setBlockLight(currentLightIndex, dynamicLight));
         }
      }
   }
}
