package ux.omni.vanillalib.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.player.PlayerLocal;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker; // Import Invoker

@Mixin(PlayerLocal.class)
public interface PlayerLocalAccessor {
    @Accessor("mc")
    Minecraft getMinecraftInstance();

    @Invoker("addToSendHistory") // Add Invoker for addToSendHistory
    void callAddToSendHistory(String msg);
}
