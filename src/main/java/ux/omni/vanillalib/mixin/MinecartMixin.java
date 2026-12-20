package ux.omni.vanillalib.mixin;

import net.minecraft.core.entity.vehicle.EntityMinecart;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ux.omni.vanillalib.api.entity.attributes.Attributes;
import ux.omni.vanillalib.api.entity.attributes.VanillaAttributesAPI;

@Mixin(value = EntityMinecart.class, remap = false)
public class MinecartMixin {

    @Inject(method = "tick", at = @At("HEAD"))
    private void vanillalib$modifyMinecartSpeed(CallbackInfo ci) {
        EntityMinecart cart = (EntityMinecart)(Object)this;
        double speedMult = VanillaAttributesAPI.getValue(cart, Attributes.MINECART_SPEED);

        // В BTA скорость вагонетки ограничена 0.4.
        // Мы можем ускорить её, если атрибут выше 0.4.
        if (speedMult > 0.4) {
            cart.xd *= (speedMult / 0.4);
            cart.zd *= (speedMult / 0.4);
        }
    }
}
