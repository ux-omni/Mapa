package ux.omni.vanillalib.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.render.Lighting;
import net.minecraft.client.render.WorldRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(WorldRenderer.class)
public abstract class WorldRendererFullbrightMixin {

    @Shadow public Minecraft mc;

    @Redirect(method = "renderWorld", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/Lighting;enableLight()V"))
    private void vanillalib$redirectEnableLight() { // Removed instance parameter
        if (!this.mc.isFullbrightEnabled()) {
            Lighting.enableLight();
        }
    }

    @Redirect(method = "renderWorld", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/Lighting;disable()V"))
    private void vanillalib$redirectDisableLight() { // Removed instance parameter
        if (!this.mc.isFullbrightEnabled()) {
            Lighting.disable();
        }
    }
}
