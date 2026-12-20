package ux.omni.vanillalib.api.commands.defaults;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.client.Minecraft;
import net.minecraft.core.net.command.CommandSource;
import ux.omni.vanillalib.api.commands.VanillaCommands;

public class DebugCommands {
    public static void register(CommandDispatcher<CommandSource> dispatcher) {
        dispatcher.register(
            VanillaCommands.literal("vlib")
                .then(VanillaCommands.literal("status")
                    .executes(context -> {
                        context.getSource().sendMessage("§b[VanillaLib]§r Status: ACTIVE");
                        context.getSource().sendMessage("§b[VanillaLib]§r Remote Server: " + (Minecraft.getMinecraft().isMultiplayerWorld() ? "YES" : "NO"));
                        return 1;
                    })
                )
                .then(VanillaCommands.literal("check_reach")
                    .executes(context -> {
                        // Here we could add more debug info
                        context.getSource().sendMessage("§b[VanillaLib]§r Checking reach...");
                        return 1;
                    })
                )
        );
    }
}
