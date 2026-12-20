package ux.omni.vanillalib.api.commands.defaults;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.client.Minecraft;
import net.minecraft.core.block.Block;
import net.minecraft.core.net.command.CommandSource;
import net.minecraft.core.net.command.TextFormatting;
import net.minecraft.core.world.World;
import ux.omni.vanillalib.api.commands.VanillaCommands;

public class TopCommand {
    public static void register(CommandDispatcher<CommandSource> dispatcher) {
        dispatcher.register(
            VanillaCommands.literal("top")
                .executes(context -> {
                    Minecraft mc = Minecraft.getMinecraft();
                    if (mc.thePlayer == null || mc.currentWorld == null) {
                        context.getSource().sendMessage(TextFormatting.RED + "[VanillaLib] Command only works in-game.");
                        return 0;
                    }

                    World world = mc.currentWorld;
                    double playerX = mc.thePlayer.x;
                    double playerZ = mc.thePlayer.z;
                    int startY = (int) Math.floor(mc.thePlayer.y);

                    // ИСПРАВЛЕНО: world.getHeight() на world.getHeightBlocks()
                    for (int y = startY + 1; y < world.getHeightBlocks(); y++) {
                        int blockX = (int) Math.floor(playerX);
                        int blockZ = (int) Math.floor(playerZ);

                        Block blockBelow = world.getBlock(blockX, y - 1, blockZ);
                        Block blockAt = world.getBlock(blockX, y, blockZ);
                        Block blockAbove = world.getBlock(blockX, y + 1, blockZ);

                        // Проверяем, что блок под ногами твердый, а два блока над ним - воздух (или не твердые)
                        // ИСПРАВЛЕНО: block.isSolid() на block.solid()
                        if (blockBelow != null && blockBelow.solid() &&
                            (blockAt == null || !blockAt.solid()) &&
                            (blockAbove == null || !blockAbove.solid())) {

                            mc.thePlayer.absMoveTo(playerX, y, playerZ, mc.thePlayer.yRot, mc.thePlayer.xRot);
                            context.getSource().sendMessage("§a[VanillaLib]§r Client-side teleported to top at Y: " + y);
                            if (mc.isMultiplayerWorld()) {
                                context.getSource().sendMessage(TextFormatting.YELLOW + "[VanillaLib] Warning: This is a client-side teleport. The server will likely correct your position.");
                            }
                            return 1;
                        }
                    }

                    context.getSource().sendMessage(TextFormatting.RED + "[VanillaLib] Could not find a suitable spot above.");
                    return 0;
                })
        );
    }
}
