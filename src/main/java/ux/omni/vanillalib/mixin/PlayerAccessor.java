package ux.omni.vanillalib.mixin;

import net.minecraft.core.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.List;

@Mixin(Player.class)
public interface PlayerAccessor {
    @Accessor("messageHistory")
    List<String> getMessageHistory();
}
