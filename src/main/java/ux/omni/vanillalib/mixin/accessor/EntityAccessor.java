package ux.omni.vanillalib.mixin.accessor;

import net.minecraft.core.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value = Entity.class, remap = false)
public interface EntityAccessor {
    @Accessor("noPhysics")
    void setNoPhysics(boolean value);
}
