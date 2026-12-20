package ux.omni.vanillalib.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.controller.PlayerController;
import net.minecraft.core.block.Block;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.net.command.CommandSource;
import net.minecraft.core.util.helper.Side;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePosc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ux.omni.vanillalib.api.entity.attributes.Attributes;
import ux.omni.vanillalib.api.entity.attributes.VanillaAttributesAPI;

import java.util.Objects;

@Mixin(value = PlayerController.class, remap = false)
public abstract class PlayerControllerMixin {

    @Shadow protected Minecraft mc;

    // Перехватываем значение mineStrength в continueDestroyBlock
    @ModifyVariable(method = "continueDestroyBlock", at = @At(value = "STORE", ordinal = 0), name = "mineStrength")
    private float vanillalib$modifyMineStrength(float mineStrength) {
        if (this.mc.thePlayer != null) {
            double breakSpeedMultiplier = VanillaAttributesAPI.getValue(this.mc.thePlayer, Attributes.BLOCK_BREAK_SPEED);
            return (float) (mineStrength * breakSpeedMultiplier);
        }
        return mineStrength;
    }
}
