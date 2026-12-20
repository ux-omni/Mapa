package ux.omni.vanillalib.mixin;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.player.PlayerLocal;
import net.minecraft.client.net.command.ClientCommandSource;
import net.minecraft.core.net.command.TextFormatting;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ux.omni.vanillalib.VanillaLib;
import ux.omni.vanillalib.api.commands.VanillaCommands;

@Mixin(PlayerLocal.class)
public abstract class PlayerLocalMixin implements PlayerAccessor, PlayerLocalAccessor {

    // Removed @Shadow public abstract void addToSendHistory(String msg);

    @Inject(method = "sendChatMessage", at = @At("HEAD"), cancellable = true)
    public void vanillalib$sendChatMessage(String s, CallbackInfo ci) {
        if (s.startsWith("/")) {
            String command = s.substring(1);
            String name = command.split(" ")[0];

            if (VanillaCommands.isClientCommand(name)) {
                ClientCommandSource clientCommandSource = new ClientCommandSource(((PlayerLocalAccessor)this).getMinecraftInstance());
                try {
                    VanillaLib.CLIENT_COMMAND_DISPATCHER.execute(command, clientCommandSource);
                    VanillaLib.LOGGER.info("Executed VanillaLib client command from PlayerLocal: {}", s);
                } catch (CommandSyntaxException e) {
                    clientCommandSource.sendTranslatableMessage("commands.generic.syntax", e.getMessage());
                    VanillaLib.LOGGER.warn("VanillaLib client command syntax error from PlayerLocal: {}", e.getMessage());
                } catch (Exception e) {
                    clientCommandSource.sendTranslatableMessage("commands.generic.internal", e.getMessage());
                    VanillaLib.LOGGER.error("VanillaLib client command internal error from PlayerLocal: {}", e.getMessage(), e);
                }
                ((PlayerLocalAccessor)this).callAddToSendHistory(s); // Use accessor for addToSendHistory
                ci.cancel(); // Cancel original method if client command is handled
            }
        }
        // If not a client command, the original method will proceed and call addToSendHistory
    }

    // Removed @Redirect for addToSendHistory
}
