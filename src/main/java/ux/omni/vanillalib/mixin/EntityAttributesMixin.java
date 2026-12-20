package ux.omni.vanillalib.mixin;

import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.player.Player.PlayerConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ux.omni.vanillalib.api.entity.attributes.Attributes;
import ux.omni.vanillalib.api.entity.attributes.VanillaAttributesAPI;

@Mixin(value = Entity.class, remap = false)
public abstract class EntityAttributesMixin {
    @Shadow public boolean noPhysics;

    @Inject(method = "tick", at = @At("HEAD"))
    private void vanillalib$syncAttributes(CallbackInfo ci) {
        Entity entity = (Entity)(Object)this;

        // Sync NoClip (noPhysics)
        double noClipVal = VanillaAttributesAPI.getValue(entity, Attributes.NOCLIP);
        this.noPhysics = (noClipVal > 0.5);
    }
}
