package ux.omni.vanillalib.mixin;

import net.minecraft.client.entity.player.PlayerLocal;
import net.minecraft.core.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ux.omni.vanillalib.api.entity.attributes.Attributes;
import ux.omni.vanillalib.api.entity.attributes.VanillaAttributesAPI;
import ux.omni.vanillalib.api.entity.player.IPlayerNoclip;
import ux.omni.vanillalib.mixin.accessor.EntityAccessor; // Импортируем Accessor

@Mixin(value = PlayerLocal.class, remap = false)
public abstract class PlayerNoclipMixin extends Player implements IPlayerNoclip {

    public PlayerNoclipMixin() {
        super(null); // World is null here, as it's a mixin constructor
    }

    @Override
    public boolean vanillalib$isNoclipEnabled() {
        return VanillaAttributesAPI.getValue(this, Attributes.NOCLIP) > 0.0;
    }

    @Override
    public void vanillalib$setNoclipEnabled(boolean enabled) {
        VanillaAttributesAPI.setValue(this, Attributes.NOCLIP, enabled ? 1.0 : 0.0);
        ((EntityAccessor) this).setNoPhysics(enabled); // Используем Accessor для установки noPhysics
        this.onGround = false; // Игрок не на земле, когда в noclip
        if (enabled) {
            this.fallDistance = 0.0F; // Сбрасываем урон от падения
        }
    }

}
