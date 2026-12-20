package ux.omni.vanillalib.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Screen;
import net.minecraft.client.gui.chat.ScreenChat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import ux.omni.vanillalib.api.gui.chat.VanillaChatScreen;

@Mixin(Minecraft.class) // Removed remap = false
public abstract class MinecraftDisplayScreenMixin {

    @ModifyVariable(method = "displayScreen", at = @At("HEAD"), argsOnly = true)
    private Screen vanillalib$replaceScreenChat(Screen screen) {
        if (screen instanceof ScreenChat) {
            // If it's a ScreenChat, replace it with VanillaChatScreen
            // We need to pass the initial message if any
            String initialMessage = "";
            if (screen instanceof ScreenChat) { // Check again to be safe, though already confirmed by instanceof
                initialMessage = ((ScreenChat) screen).message;
            }
            return new VanillaChatScreen(initialMessage);
        }
        return screen;
    }
}
