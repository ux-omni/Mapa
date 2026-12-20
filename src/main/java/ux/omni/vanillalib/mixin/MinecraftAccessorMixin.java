package ux.omni.vanillalib.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.core.MinecraftAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ux.omni.vanillalib.api.entity.attributes.Attributes;
import ux.omni.vanillalib.api.entity.attributes.VanillaAttributesAPI;

@Mixin(value = MinecraftAccessor.class, remap = false)
public abstract class MinecraftAccessorMixin {

    @Inject(method = "isFullbrightEnabled", at = @At("HEAD"), cancellable = true)
    private void vanillalib$isFullbrightEnabled(CallbackInfoReturnable<Boolean> cir) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc != null && mc.thePlayer != null) {
            // Если атрибут FULLBRIGHT включен для локального игрока, возвращаем true
            if (VanillaAttributesAPI.getValue(mc.thePlayer, Attributes.FULLBRIGHT) > 0.0) {
                cir.setReturnValue(true);
            }
        }
    }
}
