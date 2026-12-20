package ux.omni.vanillalib.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.core.player.gamemode.Gamemode;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ux.omni.vanillalib.api.gizmos.GizmoRenderer;
import ux.omni.vanillalib.api.entity.attributes.Attributes;
import ux.omni.vanillalib.api.entity.attributes.VanillaAttributesAPI;

@Mixin(value = WorldRenderer.class, remap = false)
public abstract class WorldRendererMixin {
    @Shadow private Minecraft mc;

    @Inject(method = "updateCameraAndRender", at = @At("RETURN"))
    private void vanillalib$renderGizmos(float partialTick, CallbackInfo ci) {
        GizmoRenderer.renderAll(partialTick);
    }

    @Redirect(method = "getMouseOver", at = @At(value = "INVOKE", target = "Lnet/minecraft/core/player/gamemode/Gamemode;getBlockReachDistance()F"))
    private float vanillalib$overrideBlockReach(Gamemode instance) {
        if (this.mc.thePlayer != null) {
            return (float) VanillaAttributesAPI.getValue(this.mc.thePlayer, Attributes.REACH_DISTANCE);
        }
        return instance.getBlockReachDistance();
    }
}
