package ux.omni.vanillalib.mixin;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.player.PlayerLocalMultiplayer;
import net.minecraft.client.net.command.ClientCommandSource;
import net.minecraft.client.net.handler.PacketHandlerClient;
import net.minecraft.core.net.command.TextFormatting;
import net.minecraft.core.util.helper.AES;
import net.minecraft.core.net.packet.PacketMessage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import ux.omni.vanillalib.VanillaLib;
import ux.omni.vanillalib.api.commands.VanillaCommands;

@Mixin(PlayerLocalMultiplayer.class)
public abstract class PlayerLocalMultiplayerMixin implements PlayerAccessor, PlayerLocalAccessor {

    @Shadow public PacketHandlerClient sendQueue; // Shadow for sendQueue
    // Removed @Shadow public abstract void addToSendHistory(String msg);

    /**
     * @author Omni - VanillaLib
     * @reason To handle client-side commands and ensure proper chat history management.
     */
    @Overwrite
    public void sendChatMessage(String s) {
        // Add to history first, as in PlayerLocal
        ((PlayerLocalAccessor)this).callAddToSendHistory(s); // Use accessor for addToSendHistory

        if (s.startsWith("/")) {
            String command = s.substring(1);
            String name = command.split(" ")[0];

            if (VanillaCommands.isClientCommand(name)) {
                ClientCommandSource clientCommandSource = new ClientCommandSource(((PlayerLocalAccessor)this).getMinecraftInstance());
                try {
                    VanillaLib.CLIENT_COMMAND_DISPATCHER.execute(command, clientCommandSource);
                    VanillaLib.LOGGER.info("Executed VanillaLib client command from PlayerLocalMultiplayer: {}", s);
                } catch (CommandSyntaxException e) {
                    clientCommandSource.sendTranslatableMessage("commands.generic.syntax", e.getMessage());
                    VanillaLib.LOGGER.warn("VanillaLib client command syntax error from PlayerLocalMultiplayer: {}", e.getMessage());
                } catch (Exception e) {
                    clientCommandSource.sendTranslatableMessage("commands.generic.internal", e.getMessage());
                    VanillaLib.LOGGER.error("VanillaLib client command internal error from PlayerLocalMultiplayer: {}", e.getMessage(), e);
                }
                return; // Do not send client commands to the server
            }
        }
        // If not a client command, send to server
        this.sendQueue.addToSendQueue(new PacketMessage(s, AES.clientKeyChain));
    }
}
