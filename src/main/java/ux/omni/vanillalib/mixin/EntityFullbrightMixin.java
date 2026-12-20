package ux.omni.vanillalib.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.core.Global;
import net.minecraft.core.MinecraftAccessor;
import net.minecraft.core.entity.Entity;
import net.minecraft.client.entity.player.PlayerLocal;
import net.minecraft.core.util.helper.LightIndexHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ux.omni.vanillalib.api.entity.attributes.Attributes;
import ux.omni.vanillalib.api.entity.attributes.VanillaAttributesAPI;

@Mixin(value = Entity.class, remap = false) // Цель миксина - Entity
public abstract class EntityFullbrightMixin {

    // Перехватываем вызов Global.accessor.isFullbrightEnabled() в calcBrightness
    @Redirect(method = "calcBrightness", at = @At(value = "INVOKE", target = "Lnet/minecraft/core/MinecraftAccessor;isFullbrightEnabled()Z"))
    private boolean vanillalib$isFullbrightEnabled_calcBrightness(MinecraftAccessor instance) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc != null && mc.thePlayer != null) {
            PlayerLocal playerLocal = mc.thePlayer;
            if (VanillaAttributesAPI.getValue(playerLocal, Attributes.FULLBRIGHT) > 0.0) {
                return true; // Если fullbright включен нашим атрибутом, возвращаем true
            }
        }
        return instance.isFullbrightEnabled(); // В противном случае, вызываем оригинальный метод
    }

    // Перехватываем вызов Global.accessor.isFullbrightEnabled() в calcLightIndex
    @Redirect(method = "calcLightIndex", at = @At(value = "INVOKE", target = "Lnet/minecraft/core/MinecraftAccessor;isFullbrightEnabled()Z"))
    private boolean vanillalib$isFullbrightEnabled_calcLightIndex(MinecraftAccessor instance) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc != null && mc.thePlayer != null) {
            PlayerLocal playerLocal = mc.thePlayer;
            if (VanillaAttributesAPI.getValue(playerLocal, Attributes.FULLBRIGHT) > 0.0) {
                return true; // Если fullbright включен нашим атрибутом, возвращаем true
            }
        }
        return instance.isFullbrightEnabled(); // В противном случае, вызываем оригинальный метод
    }
}
