package ux.omni.vanillalib.mixin;

import net.minecraft.core.entity.player.Player;
import net.minecraft.core.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ux.omni.vanillalib.api.entity.attributes.Attributes;
import ux.omni.vanillalib.api.entity.attributes.VanillaAttributesAPI;

@Mixin(value = Player.class, remap = false)
public abstract class PlayerMixin {

    @Inject(method = "tick", at = @At("HEAD"))
    private void vanillalib$applyMovementSpeed(CallbackInfo ci) {
        Player player = (Player)(Object)this;
        double speedMult = VanillaAttributesAPI.getValue(player, Attributes.MOVEMENT_SPEED);

        // In BTA, speed is a field in Mob class (parent of Player)
        if ((Object)this instanceof Mob mob) {
            // Base movement speed in BTA is roughly 0.1f
            mob.speed = (float) (0.1f * speedMult);
        }
    }
}
