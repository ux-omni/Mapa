package ux.omni.vanillalib.api.commands.defaults;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.ArgumentTypeDouble;
import net.minecraft.client.Minecraft;
import net.minecraft.core.net.command.CommandSource;
import net.minecraft.core.net.command.TextFormatting;
import ux.omni.vanillalib.api.commands.VanillaCommands;

public class TeleportSelfCommand {
    public static void register(CommandDispatcher<CommandSource> dispatcher) {
        dispatcher.register(
            VanillaCommands.literal("tpself")
                .then(VanillaCommands.argument("x", ArgumentTypeDouble.doubleArg())
                    .then(VanillaCommands.argument("y", ArgumentTypeDouble.doubleArg())
                        .then(VanillaCommands.argument("z", ArgumentTypeDouble.doubleArg())
                            .executes(context -> {
                                double x = ArgumentTypeDouble.getDouble(context, "x");
                                double y = ArgumentTypeDouble.getDouble(context, "y");
                                double z = ArgumentTypeDouble.getDouble(context, "z");

                                Minecraft mc = Minecraft.getMinecraft();
                                if (mc.thePlayer != null) {
                                    mc.thePlayer.absMoveTo(x, y, z, mc.thePlayer.yRot, mc.thePlayer.xRot);
                                    context.getSource().sendMessage("§a[VanillaLib]§r Client-side teleported to: " + x + ", " + y + ", " + z);
                                    if (mc.isMultiplayerWorld()) {
                                        context.getSource().sendMessage(TextFormatting.YELLOW + "[VanillaLib] Warning: This is a client-side teleport. The server will likely correct your position.");
                                    }
                                    return 1;
                                } else {
                                    context.getSource().sendMessage(TextFormatting.RED + "[VanillaLib] Teleport command only works for local player.");
                                    return 0;
                                }
                            })
                        )
                    )
                )
        );
    }
}
