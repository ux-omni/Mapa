package ux.omni.vanillalib.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.render.FogManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FogManager.class)
public abstract class FogManagerFullbrightMixin {

    @Shadow public Minecraft mc;

    @Inject(method = "setupFog", at = @At("RETURN"), cancellable = true)
    private void vanillalib$setupFogFullbright(int fogMode, float farPlaneDistance, float partialTick, FogManager.FogState dest, CallbackInfoReturnable<FogManager.FogState> cir) {
        if (this.mc.isFullbrightEnabled()) {
            dest.fogColor.set(1.0F, 1.0F, 1.0F); // Set fog color to white
            dest.fogDensity = 0.0F; // Disable fog density
            dest.fogStart = 0.0F; // Ensure fog starts immediately
            dest.fogEnd = farPlaneDistance * 2.0F; // Ensure fog ends far away
            cir.setReturnValue(dest);
        }
    }
}
