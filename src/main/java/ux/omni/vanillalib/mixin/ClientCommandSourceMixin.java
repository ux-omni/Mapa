package ux.omni.vanillalib.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.net.command.ClientCommandSource;
import net.minecraft.core.net.command.CommandSource;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.net.command.TextFormatting;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.text.MessageFormat;

@Mixin(value = ClientCommandSource.class, remap = false)
public abstract class ClientCommandSourceMixin implements CommandSource {

    @Shadow private Minecraft mc;

    @Inject(method = "sendMessage(Ljava/lang/String;)V", at = @At("HEAD"), cancellable = true)
    public void vanillalib$sendMessage(String message, CallbackInfo ci) {
        if (this.mc.hudIngame != null) {
            this.mc.hudIngame.addChatMessage(message);
        }
        ci.cancel(); // Cancel the original method to prevent its execution
    }

    @Inject(method = "sendMessage(Lnet/minecraft/core/entity/player/Player;Ljava/lang/String;)V", at = @At("HEAD"), cancellable = true)
    public void vanillalib$sendMessage(Player player, String message, CallbackInfo ci) {
        if (this.mc.hudIngame != null) {
            // You might want to format this message differently, e.g., "<PlayerName> message"
            this.mc.hudIngame.addChatMessage("<" + player.username + "> " + message);
        }
        ci.cancel(); // Cancel the original method to prevent its execution
    }

    @Override
    public void sendTranslatableMessage(String message, Object... args) {
        if (this.mc.hudIngame != null) {
            // Format the message with the provided arguments
            String formattedMessage = MessageFormat.format(message, args);
            // Add the formatted message to the chat, potentially with some default color
            this.mc.hudIngame.addChatMessage(TextFormatting.Base.GRAY + formattedMessage);
        }
    }
}
