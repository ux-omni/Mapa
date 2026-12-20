package ux.omni.vanillalib.mixin;

import net.minecraft.client.render.ParticleEngine;
import net.minecraft.client.render.particle.Particle;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ux.omni.vanillalib.api.client.GraphicsAPI;

@Mixin(value = ParticleEngine.class, remap = false)
public class ParticleEngineMixin {

    @Inject(method = "add", at = @At("HEAD"), cancellable = true)
    private void vanillalib$onAddParticle(Particle particle, CallbackInfo ci) {
        if (!GraphicsAPI.areParticlesEnabled()) {
            ci.cancel();
        }
    }
}
