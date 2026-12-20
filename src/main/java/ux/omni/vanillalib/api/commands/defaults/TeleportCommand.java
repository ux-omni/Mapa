package ux.omni.vanillalib.api.commands.defaults;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.ArgumentTypeDouble;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.player.PlayerLocalMultiplayer; // Импортируем PlayerLocalMultiplayer
import net.minecraft.core.net.command.CommandSource;
import net.minecraft.core.net.command.TextFormatting;
import net.minecraft.core.net.packet.PacketCustomPayload;
import ux.omni.vanillalib.api.commands.VanillaCommands;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;

public class TeleportCommand {
    public static void register(CommandDispatcher<CommandSource> dispatcher) {
        dispatcher.register(
            VanillaCommands.literal("tpс")
                .then(VanillaCommands.argument("x", ArgumentTypeDouble.doubleArg())
                    .then(VanillaCommands.argument("y", ArgumentTypeDouble.doubleArg())
                        .then(VanillaCommands.argument("z", ArgumentTypeDouble.doubleArg())
                            .executes(context -> {
                                double x = ArgumentTypeDouble.getDouble(context, "x");
                                double y = ArgumentTypeDouble.getDouble(context, "y");
                                double z = ArgumentTypeDouble.getDouble(context, "z");

                                Minecraft mc = Minecraft.getMinecraft();
                                if (mc.thePlayer != null && mc.isMultiplayerWorld()) {
                                    // Проверяем, что игрок является PlayerLocalMultiplayer
                                    if (mc.thePlayer instanceof PlayerLocalMultiplayer multiplayerPlayer) {
                                        try {
                                            ByteArrayOutputStream bos = new ByteArrayOutputStream();
                                            DataOutputStream dos = new DataOutputStream(bos);
                                            dos.writeDouble(x);
                                            dos.writeDouble(y);
                                            dos.writeDouble(z);
                                            dos.close();

                                            PacketCustomPayload packet = new PacketCustomPayload("VanillaLib:Teleport", bos.toByteArray());
                                            // ИСПРАВЛЕНО: Доступ к sendQueue через multiplayerPlayer
                                            multiplayerPlayer.sendQueue.addToSendQueue(packet);
                                            context.getSource().sendMessage("§a[VanillaLib]§r Teleport request sent to server: " + x + ", " + y + ", " + z);
                                            return 1;
                                        } catch (IOException e) {
                                            context.getSource().sendMessage(TextFormatting.RED + "[VanillaLib] Error sending teleport request.");
                                            e.printStackTrace();
                                            return 0;
                                        }
                                    } else {
                                        context.getSource().sendMessage(TextFormatting.RED + "[VanillaLib] Teleport command only works for multiplayer players.");
                                        return 0;
                                    }
                                } else {
                                    context.getSource().sendMessage(TextFormatting.RED + "[VanillaLib] Teleport command only works in multiplayer.");
                                    return 0;
                                }
                            })
                        )
                    )
                )
        );
    }
}
