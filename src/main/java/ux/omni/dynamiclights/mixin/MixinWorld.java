package ux.omni.dynamiclights.mixin;

import net.minecraft.core.util.helper.LightIndexHelper;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePosc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ux.omni.dynamiclights.DynamicLightsManager;

@Mixin(value = World.class, remap = false)
public abstract class MixinWorld {
   @Inject(method = "getLightIndex", at = @At("RETURN"), cancellable = true)
   private void onGetLightIndex(TilePosc tilePos, int lightEmission, CallbackInfoReturnable<Byte> cir) {
      int dynamicLight = DynamicLightsManager.getLightAt(tilePos.x(), tilePos.y(), tilePos.z());
      if (dynamicLight > 0) {
         byte currentLightIndex = (Byte)cir.getReturnValue();
         int currentBlockLight = LightIndexHelper.blockLightFromIndex(currentLightIndex);
         if (dynamicLight > currentBlockLight) {
            cir.setReturnValue(LightIndexHelper.setBlockLight(currentLightIndex, dynamicLight));
         }
      }
   }
}
