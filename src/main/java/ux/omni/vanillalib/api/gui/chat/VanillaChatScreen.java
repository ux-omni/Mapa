package ux.omni.vanillalib.api.gui.chat;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.player.PlayerLocal;
import net.minecraft.client.entity.player.PlayerLocalMultiplayer;
import net.minecraft.client.net.command.ClientCommandSource;
import net.minecraft.client.gui.chat.ScreenChat;
import net.minecraft.core.net.packet.PacketMessage;
import org.lwjgl.input.Keyboard;
import ux.omni.vanillalib.api.commands.VanillaCommands;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ux.omni.vanillalib.VanillaLib; // Import VanillaLib

public class VanillaChatScreen extends ScreenChat {
    private static final Logger LOGGER = LoggerFactory.getLogger("VanillaChatScreen");

    public VanillaChatScreen() {
        super("");
    }

    public VanillaChatScreen(String message) {
        super(message);
    }

    @Override
    public void keyPressed(char eventCharacter, int eventKey, int mx, int my) {
        // Логика отправки сообщения при нажатии Enter
        if (eventKey == Keyboard.KEY_RETURN || eventKey == Keyboard.KEY_NUMPADENTER) {
            this.sendMessage(); // Вызываем sendMessage для обработки введенного текста
            this.mc.displayScreen(null);
            return; // Возвращаемся, чтобы не обрабатывать дальше в оригинальном ScreenChat.keyPressed
        }

        // Если это не Enter, вызываем оригинальный метод keyPressed для обработки других клавиш (ESC, история чата и т.д.)
        super.keyPressed(eventCharacter, eventKey, mx, my);
    }

    @Override
    public void sendMessage() {
        String s = this.getText().trim();
        if (!s.isEmpty()) {
            if (s.startsWith("/")) {
                String command = s.substring(1);
                String name = command.split(" ")[0];

                if (VanillaCommands.isClientCommand(name)) { // Используем VanillaCommands.isClientCommand
                    // Это клиентская команда VanillaLib, выполняем локально
                    Minecraft mc = Minecraft.getMinecraft();
                    if (mc.currentWorld != null) {
                        ClientCommandSource clientCommandSource = new ClientCommandSource(mc);
                        try {
                            // Используем VanillaLib.CLIENT_COMMAND_DISPATCHER для выполнения клиентских команд
                            VanillaLib.CLIENT_COMMAND_DISPATCHER.execute(command, clientCommandSource);
                            LOGGER.info("Executed VanillaLib client command: {}", s);
                            // Добавляем команду в историю чата
                            mc.thePlayer.addToSendHistory(s);
                        } catch (CommandSyntaxException e) {
                            clientCommandSource.sendTranslatableMessage("commands.generic.syntax", e.getMessage());
                            LOGGER.warn("VanillaLib client command syntax error: {}", e.getMessage());
                        } catch (Exception e) {
                            clientCommandSource.sendTranslatableMessage("commands.generic.internal", e.getMessage());
                            LOGGER.error("VanillaLib client command internal error: {}", e.getMessage(), e);
                        }
                    }
                } else {
                    // Это не клиентская команда VanillaLib, отправляем на сервер, если в мультиплеере
                    if (this.mc.thePlayer instanceof PlayerLocalMultiplayer multiplayerPlayer) {
                        // Явно отправляем PacketMessage на сервер (незашифрованный)
                        multiplayerPlayer.sendQueue.addToSendQueue(new PacketMessage(s));
                        LOGGER.info("Sent unencrypted server command: {}", s);
                        // Добавляем команду в историю чата
                        this.mc.thePlayer.addToSendHistory(s);
                    } else if (this.mc.thePlayer != null) {
                        PlayerLocal localPlayer = this.mc.thePlayer;
                        // В одиночной игре, позволяем ванильной логике обработать команду локально
                        localPlayer.sendChatMessage(s);
                        LOGGER.info("Executed local command (single player): {}", s);
                        // addToSendHistory уже вызывается в localPlayer.sendChatMessage(s)
                    }
                }
            } else {
                // Это обычное сообщение чата, отправляем через ванильный метод
                this.mc.thePlayer.sendChatMessage(s);
                LOGGER.info("Sent chat message: {}", s);
                // addToSendHistory уже вызывается в this.mc.thePlayer.sendChatMessage(s)
            }
        }
    }
}
