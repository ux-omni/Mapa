package ux.omni.vanillalib.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Screen;
import net.minecraft.client.gui.chat.ScreenChat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import ux.omni.vanillalib.api.gui.chat.VanillaChatScreen;

@Mixin(value = Minecraft.class, remap = false)
public abstract class MinecraftChatMixin {

    @ModifyVariable(method = "displayScreen", at = @At("HEAD"), argsOnly = true)
    private Screen vanillalib$overrideChatScreen(Screen screen) {
        if (screen instanceof ScreenChat && !(screen instanceof VanillaChatScreen)) {
            // В BTA ScreenChat реализует ITextField, где есть метод getText()
            String initialMessage = ((net.minecraft.client.gui.text.ITextField) screen).getText();
            return new VanillaChatScreen(initialMessage);
        }
        return screen;
    }
}
