package ux.omni.vanillalib.mixin;

import net.minecraft.client.render.FogManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ux.omni.vanillalib.api.client.GraphicsAPI;

@Mixin(value = FogManager.class, remap = false)
public class FogManagerMixin {

    @Inject(method = "setupFog", at = @At("HEAD"), cancellable = true)
    private void vanillalib$onSetupFog(int fogMode, float farPlaneDistance, float partialTick, FogManager.FogState dest, CallbackInfoReturnable<FogManager.FogState> cir) {
        if (!GraphicsAPI.isFogEnabled()) {
            cir.setReturnValue(dest.disable());
        }
    }
}
